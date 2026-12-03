# base 模块 Wrapper 收口与存在性判断统一方案（含 record 重建味道）

> **状态：全部完成（2026-12-02 更新）。b1-b8 Wrapper 收口、e1-e4 存在性守卫迁移、n1-n2 命名修复、r1-r3 record 分流（r1 wither / r2-r3 MapStruct converter）全部落地，编译通过，全 reactor 单测与 API 集成测试 BUILD SUCCESS。本方案归档。**
> 执行备注：r2/r3 引入 wither 后，MapStruct 属性探测将其列入 target property 候选，`unmappedTargetPolicy = ERROR` 编译报错——已在 MenuConverter（2 处）/ DeptConverter（1 处）补 `@Mapping(target = "withChildren", ignore = true)` 显式表态，此坑与解法供后续 record+wither 场景复用。

---

## 一、Wrapper 收口（b1-b8，全在 material 域）

| # | 位置 | 现状 | 收口为 |
|---|------|------|--------|
| b1 | `MaterialDuplicateCheckStrategy` L37-40 | 编码唯一性 selectCount（含 excludeId 条件） | `BaseMaterialMapper.existsByMaterialCodeExcludingId(code, excludeId)` |
| b2 | `MaterialDuplicateCheckStrategy` L57-66 | 四要素查重 selectOne（eq/isNull 动态组合 + LIMIT 1） | `selectOneByFourElementsExcludingId(name, spec, brand, unit, excludeId)` |
| b3 | `MaterialDuplicateCheckStrategy` L79-81 | 导入预载四要素投影 selectList | `listFourElementProjection()` |
| b4 | `MaterialQueryStrategy` L36-46 | 物料列表/分页 wrapper 构建（8 个动态条件） | C 类收口：`BaseMaterialMapper.selectPageByQuery / listByQuery`，入参传 `MaterialQueryDTO`（排序 orderByDesc createTime 移入 Mapper） |
| b5 | `MaterialQueryStrategy` L77-85 | 旧码映射 wrapper 构建（5 个动态条件） | `BaseMaterialCodeMapMapper.selectPageByQuery`（入参 `MaterialCodeMapQueryDTO`） |
| b6 | `MaterialDomainServiceImpl` L55 | requireMaterialByCode 内联 wrapper（含 LIMIT 1） | `selectOneByMaterialCode(code)` |
| b7 | `MaterialDomainServiceImpl` L82-84 | countByCategoryId 内联 wrapper（方法名已符合模板，仅位置不对） | 原样搬进 `BaseMaterialMapper.countByCategoryId(categoryId)` |
| b8 | `MaterialCodeMapStrategy` L34-38 | 旧码映射唯一性 selectCount | `existsByOldCodeAndSourceDeptExcludingId(oldCode, dept, excludeId)` |

**不动（正当用法）**：
- `MaterialDuplicateCheckStrategy.requireFourElementsAvailable` 的 selectOne 返回实体（错误消息需带查到的物料编码），收口后仍返回实体形态——b2 收的是 wrapper 构造位置，返回值保持实体。
- `MaterialQueryStrategy.resolvePageNum/resolvePageSize` 分页归一——非 DB 逻辑，保留。

---

## 二、存在性判断统一（e1-e4）

system 的"一加三改"工具（`requireAbsent(boolean,...)` / `requireExists`）已就绪，base 直接套用：

| # | 位置 | 问题 | 改为 |
|---|------|------|------|
| e1 | `MaterialDuplicateCheckStrategy` L40 | count + 裸 if>0 | `requireAbsent(existsByMaterialCodeExcludingId(...), MATERIAL_CODE_EXISTS, ...)` |
| e2 | `MaterialCodeMapStrategy` L38 | 同上 | `requireAbsent(existsByOldCodeAndSourceDeptExcludingId(...), CODE_MAP_EXISTS, ...)` |
| e3 | `MaterialCodeMapStrategy` L52-54 | selectById + 手搓 null if | `QueryGuardUtil.requirePresent(...)` |
| e4 | `MaterialCategoryDomainServiceImpl` L64-67 | `countByCategoryCode` + 裸 if（system N8 同款，当时改名清单只扫了 system） | `SysDeptMapper` 同款：`existsByCategoryCode` + `requireAbsent` |

**不动（正当用法）**：
- `MaterialStatusStrategy` L69 `if (referenceCount > 0)`——计数是跨域传参且错误消息带数字。
- `requireFourElementsAvailable`——错误消息需带物料编码，需实体，与口诀"要用到数字/实体 → 非纯 boolean"一致。

---

## 三、Mapper default 方法命名违规（n1-n2，materialcategory 域）

| # | 现名 | 位置 | 改为 | 理由 |
|---|------|------|------|------|
| n1 | `listSortedByParentId` | BaseMaterialCategoryMapper L26 | `listByParentId` | 限定词 "Sorted" 违反模板（限定词仅限状态类）；排序是实现细节不进名字；正好与 `SysDeptMapper.listByParentId`（同带排序）对齐 |
| n2 | `listSortedEnabled(categoryName, categoryCode, status)` | BaseMaterialCategoryMapper L33 | `listByQuery(MaterialCategoryQueryDTO)`（或与实际查询 DTO 对齐） | 同上 + 本身就是动态查询，按 b5 同款 C 类收口，改名顺带解决 |

改名后同步 `MaterialCategoryDomainServiceImpl.listSiblings/listCategories` 调用点与对应测试 stub。

---

## 四、record 全字段手抄重建（r1-r3，新味道，用户提出）

### 4.1 问题描述

树构造时 record 不可变，加 children 必须重建节点。现状写法是**在消费方逐字段手抄**：

```java
// CategoryTreeStrategy.attachChildren L112-114 —— 加一个字段要改 N 处
return new CategoryTreeVO(vo.id(), vo.categoryCode(), vo.categoryName(), vo.parentId(),
    vo.categoryLevel(), vo.isLeaf(), vo.categorySort(), vo.status(), vo.remark(), vo.version(),
    vo.materialCount(), attached);
```

同类问题：
| # | 位置 | 说明 |
|---|------|------|
| r1 | base `CategoryTreeStrategy.attachChildren` L112-114 | 本味源头 |
| r2 | system `MenuTreeUtil` L70 | Entity→VO 首层转换手抄全字段 |
| r3 | system `DeptTreeUtil` L70 | 同上 |

### 4.2 味道分析

1. **字段清单重复 N 份**：record 字段顺序/个数是单点事实，手抄把这份事实复制到每个重建点。VO 加一个字段（如软删除标记展示）→ 所有手抄点编译报错——报错是好事（能发现），但**一处改动 N 处修**，且这些点散在策略/工具类里容易漏。
2. **位置传错无类型保护**：11 个参数全同类型区段时（如相邻两个 String），参数顺序传反编译不报错、运行时才显示错。
3. **转换知识外泄**："这个 VO 有哪些字段、怎么从旧值派生新值"是 VO 自己的事，写在树策略里属于职责错位。

### 4.3 处置方案：按"转换 vs 修改"分流——r2/r3 用 MapStruct，r1 用 wither

**判断标准**：`source` 与 `target` **类型不同**（Entity→VO、DTO→Entity）→ MapStruct（这是"转换"，MapStruct 的领域）；**类型相同、派生一两个字段** → record 自带 with-方法（这是"不可变对象的修改"）。

#### r2/r3：Entity → VO 首层转换 → MapStruct（并修正铁律违规）

`MenuTreeUtil` / `DeptTreeUtil` 手抄全字段做 Entity→VO **本身就违反 AGENTS.md"MapStruct 全项目唯一转换方案"**，改为：

1. 新建 `MenuTreeConverter` / `DeptTreeConverter`（system 模块 `<domain>` 相关 converter 包或 menu/dept 域内）：
```java
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MenuTreeConverter {
    /** Entity → 树节点 VO（同名字段自动映射） */
    MenuTreeVO toTreeVO(SysMenu menu);
}
```
2. `MenuTreeVO` / `DeptTreeVO` 自带 `withChildren`（record 实例方法，挂 children 用）：
```java
/**
 * 派生带子节点的树节点（其余字段沿用当前值）。
 *
 * @param children 子节点列表（无子节点时为 null）
 * @return 新树节点实例
 */
public MenuTreeVO withChildren(List<MenuTreeVO> children) {
    return new MenuTreeVO(menuId(), menuName(), menuType(), parentId(), ..., children);
}
```
3. MenuTreeUtil / DeptTreeUtil 由静态工具类改为 @Component（注入 converter），首层转换一行 `menuTreeConverter.toTreeVO(menu)`，挂 children 一行 `vo.withChildren(attached)`。它们只被 Service/Strategy 调用，改 bean 无阻碍。
4. 收益：字段清单回归单点（Entity 一份 + VO 一份，无第三份手抄）；VO 加字段时 `unmappedTargetPolicy = ERROR` **编译期报错、零处修**（优于手抄的"报错后逐处修"）。

#### r1：同类型 record 换一个字段 → with-方法（不用 MapStruct）

`withChildren` 是"同类型、其余字段全部沿用、只换 children"。MapStruct 能表达（`@Mapping(target="children", source="children")`）但代价收益比差：为改一个字段引入 mapper 注入与接口方法；同类型拷贝需显式 @Mapping 防歧义（source 两个候选）；调用点没变简单只变更绕。wither 方法长在 record 体内，字段清单天然单点（方法体内的构造调用是唯一处），类型检查同样编译期齐全。所以 r1 保持 wither：

```java
// CategoryTreeVO 内部新增（record 可以有实例方法）
/**
 * 派生带子节点的树节点（其余字段沿用当前值）。
 *
 * @param children 子节点列表（无子节点时为 null）
 * @return 新树节点实例
 */
public CategoryTreeVO withChildren(List<CategoryTreeVO> children) {
    return new CategoryTreeVO(id, categoryCode, categoryName, parentId,
        categoryLevel, isLeaf, categorySort, status, remark, version,
        materialCount, children);
}
```
消费方收缩为一行：`return vo.withChildren(attached);`

**不选的方案**：@Builder（项目铁律 DTO/VO 一律 record，且 Builder 不能约束"哪些字段必须沿用旧值"）；BeanUtils.copyProperties（运行期反射，字段改名静默丢值，比手抄更糟）；r1 用 MapStruct（见上，同类型修改不划算）。

---

## 五、执行顺序

1. **materialcategory 域收尾**（e4 + n1/n2 改名，量最小）。
2. **material 域 B 类**（b1-b3、b6-b8 固定条件 + e1-e3 存在性迁移，同批做）。
3. **material 域 C 类**（b4/b5 动态分页 + n2 收口）。
4. **record with-方法 + MapStruct 分流**（r1 → r2 → r3，每处独立可提交；r2/r3 在 system 模块，动它时跑 system 测试；r2/r3 顺带消除对"MapStruct 唯一转换方案"铁律的违反）。
5. 每步 `mvn test -pl erp-base -am`（**必须带 -am**）；全部完成后 `mvn test`（全 reactor）+ `mvn test -Pit -pl erp-bootstrap -am`（API 集成）。
6. 完成后本文档逐条打勾归档，AGENTS.md 无需再增补（第 4 节第 7 条已覆盖 b/e 类；r 类按 4.3 分流规则执行，若团队认可可考虑在 2.13 补一句"Entity→VO 转换走 MapStruct converter；record 同类型派生用 with-方法，禁止消费方手抄全字段"）。

## 六、验收标准

- [x] base 模块 Service/Strategy 文件中裸 wrapper grep 为 **0**。
- [x] b1-b8 / e1-e4 / n1-n2 / r1-r3 全部完成（2026-12-02；r2/r3 为 MapStruct converter + wither 组合，附 3 处 @Mapping ignore）。
- [x] 单测 stub 已对齐 Mapper default 方法（参照 MaterialCategoryDomainServiceImplTest 的修复模式）。
- [x] 全 reactor 单测 + API 集成测试全绿（用户复跑确认 BUILD SUCCESS）。
