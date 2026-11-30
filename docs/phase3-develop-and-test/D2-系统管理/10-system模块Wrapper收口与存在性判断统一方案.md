# system 模块 Wrapper 收口与存在性判断统一方案

> **状态：全部完成（2026-11-30 更新）。二-一加、1.3 命名规则与 N1-N11 改名、AGENTS.md 增补、A/B/C 三类 Wrapper 收口全部落地，存在性判断三种守卫统一，全 reactor 单测 701 用例 + API 集成测试 188 用例全绿，已随 commit f507020 推送。本方案归档。**
> 背景：D2 收敛方案（02 号文档）执行后仍有两类**地基级**不一致残留——①带 Wrapper 的取数逻辑散落在 Service/Strategy 中未收进对应 Mapper；②存在性判断存在 selectCount / exists / 裸 if 三种写法并存，common 守卫工具（QueryGuardUtil）未被全量采用。
> 定位：本文档是**优先于 Port/Guard/关联表等结构重构的前置工程**——先把"查询写在哪、存在性怎么判"这两类地基统一，再谈跨域 Port、DeleteGuard、事件等上层结构。
> 范围：仅 `erp-system` 模块。全模块 Wrapper 构造共 57 处，其中约 25 处已在 Mapper 内（合规），裸露 32 处为本文档处置对象。

---

## 一、Wrapper 收口

### 1.1 收口原则

1. **固定条件的单表查询/删除/更新** → 收进 Mapper `default` 方法，条件无任何可选分支，Service 只剩一行调用。
2. **动态条件的分页/列表查询** → 整体搬进 Mapper `default` 方法，**入参直接传查询 DTO（record）**，wrapper 构造全部移入 Mapper；Service 方法只剩"调 Mapper + 转 VO"。
3. **QueryStrategy 模式统一废弃**（本节第 3 条即决策）：查询条件几乎从不复用，"可命名复用"价值不成立，动态查询一律走 Mapper default 方法一层。`RoleQueryStrategy` / `UserQueryStrategy` 中的 wrapper 构建方法迁移后策略类删除（或仅保留非查询职责）。
4. **跨域/跨实体 wrapper 双重违规优先处理**：不只是风格问题——违反"跨域禁止直插他域 Mapper/实体"与"Lambda 类型安全"两条既有铁律。

### 1.2 逐条清单

#### A 类：跨域 / 跨实体（最高优先级，双重违规）

| # | 位置 | 现状问题 | 处置 |
|---|------|---------|------|
| A1 | `SysDictTypeServiceImpl` L147-158 | **dictType 服务对 `SysDictItem` 表**用字符串列名（`"dict_type"`）+ `selectMaps` + `groupBy` 做 item 计数，跨实体 + 绕过 Lambda 类型安全 + 手工解包 Map | 新增 `SysDictItemMapper.countByTypes(List<String> dictTypes)`，返回 `DictItemCountVO(dictType, count)` record；`DictTypeServiceImpl` 改调并删除手工解 Map 代码 |
| A2 | `UserQueryStrategy` L82 | **user 域直接对 `SysDept` 表**构造 wrapper 查 id+ancestors（跨域穿透 dept 域） | 新增 `SysDeptMapper.listIdAndAncestorsByIds(List<Long> deptIds)`，user 侧改调；后续做 Port 化时挂到 dept 域对外接口同一层 |

#### B 类：固定条件单表操作（机械收口，一次做完）

| # | 位置 | 现状 | 收口为 |
|---|------|------|--------|
| B1 | `SysRoleMenuServiceImpl` L48-50 | `selectCount(eq menuId)` 手工转 boolean | `SysRoleMenuMapper.existsByMenuId(Long)` 用 `exists()` 实现（与 2.x 存在性统一联动） |
| B2 | `SysUserRoleServiceImpl` L83 | `delete(eq userId)` | `SysUserRoleMapper.deleteByUserId(Long)` |
| B3 | `RoleGrantStrategy` L34、L63 | `sysRoleMenuMapper.delete(eq roleId)` ×2 | `SysRoleMenuMapper.deleteByRoleId(Long)` |
| B4 | `RoleGrantStrategy` L45 | `selectList(eq roleId)` | `SysRoleMenuMapper.listByRoleId(Long)` |
| B5 | `RoleGrantStrategy` L55、L65 | `sysRoleDataScopeMapper.delete(eq roleId)` ×2 | `SysRoleDataScopeMapper.deleteByRoleId(Long)` |
| B6 | `SysAttachmentServiceImpl` L65 | `selectList(eq bizType, eq bizId, orderByDesc id)` | `SysAttachmentMapper.listByBiz(String bizType, Long bizId)` |
| B7 | `FileValidStrategy` L88 | `selectCount(...)` | `SysAttachmentMapper.countByBiz(...)` |
| B8 | `SysUserApplicationServiceImpl` L240-244 | `LambdaUpdateWrapper` set 密码 + 清 passwordUpdateTime | `SysUserMapper.updatePassword(Long id, String encodedPassword)` |
| B9 | `SysMenuDomainServiceImpl` L164 | `LambdaUpdateWrapper` 批量更新 | 按实际语义命名收进 `SysMenuMapper`（如 `updateStatusByIds` 等） |
| B10 | `SysMenuDomainServiceImpl` L187 | `selectCount(...)` | 按实际语义收进 `SysMenuMapper` |
| B11 | `SysCodeSequenceGenerator` L67 | `selectOne(eq bizType, eq period)` | `SysCodeSequenceMapper.selectOneByBizTypeAndPeriod(String, String)` |

#### C 类：动态条件查询（整体搬入 Mapper default，入参传查询 DTO）

| # | 位置 | 查询内容 |
|---|------|---------|
| C1 | `SysDictItemServiceImpl` L71-77 | 字典项分页（dictType + lang + 可选 status） |
| C2 | `SysDictItemServiceImpl` L118-122 | 排序兄弟查询（dictType + lang，按 itemSort 排序） |
| C3 | `SysDictItemServiceImpl` L182-187 | 启用项列表（dictType + lang + status=1） |
| C4 | `SysDictTypeServiceImpl` L59-64 | 字典类型分页（like×2 + 可选 status） |
| C5 | `SysConfigApplicationServiceImpl` L53-59 | 配置分页（like×2 + 可选 group/status） |
| C6 | `SysLogQueryServiceImpl` L52-59 | 审计日志分页（多条件 + 时间范围；注意保留显式 `select` 列清单） |
| C7 | `SysLogQueryServiceImpl` L90-97 | 登录日志分页（多条件 + 时间范围） |
| C8 | `SysDeptApplicationServiceImpl` L53 | 部门树查询 |
| C9 | `SysCodeSequenceServiceImpl` L45-49、L58 | 编码序列分页 ×2 |
| C10 | `RoleQueryStrategy` L65 | 角色分页 wrapper 构建 → 迁入 `SysRoleMapper`，策略类该方法删除 |
| C11 | `UserQueryStrategy` L35 | 用户分页 wrapper 构建 → 迁入 `SysUserMapper`，策略类该方法删除（A2 处理后策略类可能整体可删） |

#### D 类：不动

- 各 Mapper 文件内已有 default 方法（约 25 处）——合规形态。
- `MenuTreeUtil` / `DeptTreeUtil` —— 内存树组装，不涉及 DB。
- `SysMenuDomainServiceImpl` L145-147 `containsSystem`（内存 map 取值判空）——非 DB wrapper。

### 1.3 Mapper default 方法命名规则（含存量审计）

> **执行登记（2026-11-25 更新）**：
> - N1-N11 共 11 个改名**已完成**（含调用侧同步）；`QueryGuardUtil` 新增 `requireAbsent(boolean, ...)` 与 `requireExists(boolean, ...)` 重载；N4-N8 调用点已迁移至 boolean 守卫；AGENTS.md 第 4 节第 7 条已增补命名模板。
> - 单测修复**已完成**：system（13+30 处）与 base（MaterialCategoryDomainServiceImplTest 11 处）测试的 stub 已从 BaseMapper 原生方法对齐到 Mapper default 方法；全 reactor `mvn test` 699 个用例全绿。
> - 跑测注意：**必须带 `-am`**（`mvn test -pl erp-system -am`），否则 erp-common 用本地仓库旧 jar 会出 `NoSuchMethodError` 假象。

#### 命名模板

```
<动词>[限定词]By<条件1>[And<条件2>...]
```

- **动词只允许五个**，与返回类型一一绑定：

| 动词 | 返回类型 | 语义 |
|------|---------|------|
| `exists` | `boolean` | 存在性判断（内部用 `exists()`，LIMIT 1 语义） |
| `count` | `Long` | 引用计数 / 数字被消费时使用 |
| `list` | `List<实体>` | 多行查询 |
| `selectOne` | `实体` | 单行查询（可为 null，由调用方守卫） |
| `deleteBy` / `updateXxx` | int/void | 写操作 |

- **限定词**插在动词与 By 之间，仅限状态类限定（`Enabled` / `Enabled` 等），如 `listEnabledByKeys`、`selectOneEnabledByConfigKey`。
- **多条件用 And 连接**，首字母大写：`existsByDictTypeAndItemValueAndLang`。
- **例外变体（仅一条）**：当**计数对象 ≠ 行对象**时，动词后可带宾语，如 `countUsersByRoleId`（表是 sys_user_role，数的是用户）。
- 禁止：裸 `count(...)` 无 By 条件、裸 `select(...)` 不区分单复数、用 count 冒充存在性判断。

#### 存量审计（全部 28 个 default 方法逐一核对）

**合规（保留不动）**：

| 方法 | 判定 |
|------|------|
| `SysMenuMapper.listAllEnabled / listAll / listByParentId / listEnabledByIds / listByIds` | ✅ |
| `SysRoleMenuMapper.listByRoleIds` | ✅ |
| `SysUserRoleMapper.listByUserId / listByRoleIds / listByUserIds` | ✅ |
| `SysDeptMapper.countByParentId / listByParentId` | ✅（countByParentId 是引用计数，正当） |
| `SysUserRoleMapper.countUsersByRoleId` | ✅ 例外变体（数的是用户） |
| `SysDictTypeMapper.selectOneByDictType` | ✅ |
| `SysConfigMapper.listEnabledByKeys / selectOneEnabledByConfigKey` | ✅ |
| `SysDictItemMapper.countByDictType / listByDictType` | ✅（countByDictType 是删除守卫引用计数） |
| `SysRoleDataScopeMapper.listByRoleId` | ✅ |

**需改名（9 个）**：

| # | 现名 | 位置 | 改为 | 理由 |
|---|------|------|------|------|
| N1 | `selectByMenuName` | SysMenuMapper | `selectOneByMenuName` | 裸 select 不区分单复数 |
| N2 | `selectByUsername` | SysUserMapper | `selectOneByUsername` | 同上 |
| N3 | `selectByRoleCode` | SysRoleMapper | `selectOneByRoleCode` | 同上 |
| N4 | `count(dictType, itemValue, lang)` | SysDictItemMapper | `existsByDictTypeAndItemValueAndLang` | 裸 count 无 By 条件；且是唯一性校验用法，按判定口诀应 exists |
| N5 | `countEnabled(dictType, itemValue, lang)` | SysDictItemMapper | `existsEnabledByDictTypeAndItemValueAndLang` | 同 N4 |
| N6 | `countByConfigKey` | SysConfigMapper | `existsByConfigKey` | 唯一性校验用法（与二-2.2 三改-2 联动） |
| N7 | `countByDictType` | SysDictTypeMapper | `existsByDictType` | 唯一性校验用法（同上联动） |
| N8 | `countByDeptCode` | SysDeptMapper | `existsByDeptCode` | 唯一性校验用法（同上联动） |
| N9 | `countChildren` | SysMenuMapper | `countByParentId` | 无 By 条件；对齐 SysDeptMapper.countByParentId |

**建议连带改名（例外变体补全宾语，2 个）**：

| # | 现名 | 位置 | 改为 | 理由 |
|---|------|------|------|------|
| N10 | `countByUserId` | SysUserRoleMapper | `countRolesByUserId` | 数的是角色数，按例外变体规则补宾语 |
| N11 | `countByDeptId` | SysUserMapper | `countUsersByDeptId` | 数的是用户数，同上 |

> N4-N8 改名后，调用侧同步换成 `requireAbsent(existsByXxx(...), ...)`（见二-2.2 三改-2），一次提交内完成改名+守卫迁移，不留中间态。

### 1.4 迁移验收标准

- [x] Service / Strategy / DomainServiceImpl 文件中 `new LambdaQueryWrapper|QueryWrapper|LambdaUpdateWrapper|UpdateWrapper` 出现次数为 **0**（用 grep 验证）。→ ✅ 2026-11-30 完成（grep 仅余 A 类豁免 2 处：UserQueryStrategy 的 dept 直插、SysDictTypeServiceImpl 的 groupBy 计数，均待 Port 化阶段处理）
- [x] Mapper default 方法命名符合 1.3 模板，N1-N11 共 11 个改名全部完成。→ ✅ 2026-11-25 完成
- [x] AGENTS.md 增补 1.3 命名模板（动词五选一 + 例外变体一条）。→ ✅ 2026-11-25 完成（第 4 节第 7 条）
- [x] C 类迁移后 Service 方法体内无任何 wrapper 构造与链式条件拼接。→ ✅ 2026-11-30 完成（B1-B11 / C1-C11 全部收口，新增 24 个 Mapper default 方法，C 类入参直接传查询 DTO；时间区间由 Service 解析后传 LocalDateTime，保住"非法时间不查库"单测语义）
- [x] A1 处 `selectMaps` 与字符串列名清零；A2 处 user 包 import dept mapper/entity 清零。→ ✅ 2026-11-30 完成（A1：`SysDictItemMapper.countByTypes` @Select 聚合 → `DictItemCountVO` record，`countItemsByTypes` 收缩为一行 toMap；A2：`SysDeptMapper.listIdAndAncestors` + `SysDeptDomainService.listSelfAndDescendantIds`，containsAncestor 祖先链解析逻辑迁入 dept 域，UserQueryStrategy 删除 SysDeptMapper 注入。全项目裸 wrapper grep 清零，commit f507020）

---

## 二、存在性判断统一

### 2.1 问题诊断

存在性判断有三种真实需求，但 `QueryGuardUtil` 只覆盖了两种半，导致各域自谋生路、三种写法并存：

| 需求 | 该用的取数原语 | 该配的守卫 | 工具箱现状 |
|------|--------------|-----------|-----------|
| 要回**实体本身** | `selectOne` / `selectById` | `requirePresent(entity, ...)` | ✅ 已有 |
| 要回**数量**（错误消息带 N，或业务消费数字） | `countByXxx` | `requireCountZero(count, ...)` | ✅ 已有 |
| 只要**是/否**（唯一性校验、引用判断） | `existsByXxx`（`exists()`，LIMIT 1 语义） | `requireAbsent(boolean, ...)` | ❌ **缺 boolean 重载** |

缺口的直接后果——唯一性校验三种姿势并存：

| 姿势 | 位置 | 毛病 |
|------|------|------|
| A：count + requireCountZero | config L69-71、dictType L121-123、dictItem L165-167 | `selectCount` 全表计数（性能浪费，只需 LIMIT 1）；`requireCountZero` 语义被挪用（本为引用计数守卫）；变量名 `exists` 装的是 count |
| B：裸 if + throw | `SysUserDomainServiceImpl` L99-102、L112-115 | 违反"守卫型 if 下沉成 requireXxx"铁律 |
| C：boolean + exists()（取数正确但无守卫配套） | `SysUserMapper` L22-30 `existsByUsername` / `existsByUserCode` | 唯一正确的取数方式，但调用方仍裸 if |

### 2.2 统一方案：一加 + 三改

#### 一加：QueryGuardUtil 补 boolean 重载

```java
/**
 * 唯一性守卫：已存在即抛指定错误码（配合 Mapper existsByXxx 使用）。
 *
 * @param exists    是否已存在
 * @param errorCode 错误码
 * @param message   错误消息
 */
public static void requireAbsent(boolean exists, ErrorCode errorCode, String message) {
    if (exists) {
        throw new BusinessException(errorCode, message);
    }
}
```

与现有 `requireAbsent(Object)` 形成成对重载；primitive boolean 精确匹配，不会误装箱走 Object 版本。

#### 三改

| # | 改动 | 明细 |
|---|------|------|
| 1 | **Mapper 命名规范定死**（写入 AGENTS.md 第 5 节） | `existsByXxx` → boolean，内部用 `exists()`；`countByXxx` → Long，仅当数字被消费（错误消息带 N / 派生展示）时用；`selectOneByXxx` → 实体。**判定口诀：错误消息或业务逻辑要用到数字 → count；只要是非 → exists** |
| 2 | **唯一性校验全量迁移姿势 D** | `requireAbsent(mapper.existsByXxx(key), XXX_EXISTS, "…")`。涉及：config L69（count 版迁移）、dictType L121（count 版迁移）、dictItem L165（count 版迁移）、user L99 / L112（裸 if 版迁移） |
| 3 | **menu 域 4 处手搓 null 检查换 requirePresent** | `SysMenuDomainServiceImpl`：requireMenu L174、requireValidParent L205、updatePerms L106、updateIcon L117，与其余域对齐 |

#### 顺手修（与 B1 联动）

`SysRoleMenuServiceImpl.existsByMenuId`（L47-50）`selectCount` + 手工转 boolean → 改为 `SysRoleMenuMapper.existsByMenuId` 用 `exists()` 实现。该方法即后续 Port 方案中 `MenuRoleReferencePort.isMenuReferenced` 的实现主体，现在修好可直接衔接。

#### 反例排除（保持不动，防止误改）

| 位置 | 为什么不动 |
|------|-----------|
| `SysRoleApplicationServiceImpl` L139 删角色 `countUsersByRoleId` + `requireCountZero` | count 正当用法：错误消息要显示"已分配给 N 个用户" |
| `SysMenuApplicationServiceImpl` L146 `countChildren` | 消息虽不带数字，但 changeStatus（L89）复用同一查询，保留 count 合理 |
| `FileValidStrategy` L113 `Files.exists(...)` | 文件系统判断，非 DB 存在性 |

### 2.2 验收标准

- [x] 全模块唯一性校验只存在一种形态：`QueryGuardUtil.requireAbsent(mapper.existsByXxx(...), CODE, msg)`。→ ✅ 2026-11-30 完成（user L99/L112 裸 if 随 B8/C11 批次一并迁移）
- [x] `SysUserDomainServiceImpl` 裸 if + throw 清零。→ ✅ 2026-11-30 完成
- [x] config / dictType / dictItem 中 `Long exists = countByXxx(...)` 命名误导清零。→ ✅ 2026-11-25 完成（随 N4-N8 改名一并迁移）
- [x] menu 域 `if (xxx == null) throw` 的守卫模式清零（统一 `requirePresent`）。→ ✅ 2026-11-30 完成（containsSystem 内存判空豁免）
- [x] AGENTS.md 补入 2.2 三改-1 的命名规范行。→ ✅ 2026-11-25 完成（随 1.4 同一批）

> 补充：`QueryGuardUtil` 实际新增了**两个**重载——`requireAbsent(boolean, ...)`（唯一性守卫）与 `requireExists(boolean, ...)`（存在性守卫，dict 的 requireEnabledItem"必须存在"场景需要），比方案设计多一个，已落地。

---

## 三、执行顺序建议

1. **二-一加**：`QueryGuardUtil.requireAbsent(boolean, ...)` 重载。→ ✅ **已完成**（2026-11-25，含 requireExists）
2. **A 类 2 处**（双重违规优先）。→ ✅ **已完成**（2026-11-30，commit f507020：A1 dict 聚合计数改 @Select 手写 SQL + record 接收——Lambda wrapper 无法表达 count/groupBy 聚合；A2 user 组织树展开交还 dept 域最小接口，即 Port 的直调版雏形，未来 user↔dept 拆分时直接升级为 `DeptUserReferencePort`）
3. **B 类 11 处**。→ ✅ **已完成**（2026-11-30；B1 `existsByMenuId` 改 exists() 实现，可直接衔接未来 MenuRoleReferencePort）
4. **C 类 11 处**。→ ✅ **已完成**（2026-11-30；C10/C11 wrapper 构建方法迁入 SysRoleMapper/SysUserMapper，RoleQueryStrategy 保留 buildPage、UserQueryStrategy 保留组织展开故类未删；C11 的 deptIds 由策略解析后作附加入参传 Mapper，是 A2 不动的折中，Port 化时收敛）
5. **AGENTS.md 增补**。→ ✅ **已完成**（2026-11-25）
6. **测试验证**。→ ✅ **已完成**（2026-11-30）：单测全 reactor 699 用例全绿（common 48 + system 514 + base 137）；API 集成测试 `mvn test -Pit -pl erp-bootstrap -am` 188 用例全绿（PostgreSQL 5432 + Redis 6379 真实环境）。

## 四、与后续重构的关系

本方案完成后，Port（依赖倒置破环）、DeleteGuard（删除守卫收拢）、关联表归属（write-ownership + exists/count/list 三问法）等结构重构才有干净的地基：

- B1 的 `existsByMenuId` 直接成为 `MenuRoleReferencePort` 实现主体；
- A2 的 dept 查询方法直接成为 dept 域对外 Port 的候选方法；
- C10/C11 策略类清理后，role/user 域对"查询策略"概念的依赖解除，`<domain>/strategy` 包只保留 Assemble/Grant/IO 类职责。
