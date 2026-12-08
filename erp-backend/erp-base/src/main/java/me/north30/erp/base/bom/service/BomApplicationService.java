package me.north30.erp.base.bom.service;

import java.util.List;

import me.north30.erp.base.bom.dto.BomApproveDTO;
import me.north30.erp.base.bom.dto.BomCreateDTO;
import me.north30.erp.base.bom.dto.BomCycleCheckDTO;
import me.north30.erp.base.bom.dto.BomEffectiveDTO;
import me.north30.erp.base.bom.dto.BomQueryDTO;
import me.north30.erp.base.bom.dto.BomSubmitDTO;
import me.north30.erp.base.bom.dto.BomUpdateDTO;
import me.north30.erp.base.bom.vo.BomCycleCheckVO;
import me.north30.erp.base.bom.vo.BomDetailVO;
import me.north30.erp.base.bom.vo.BomMutationVO;
import me.north30.erp.base.bom.vo.BomTreeVO;
import me.north30.erp.base.bom.vo.BomVO;
import me.north30.erp.base.bom.vo.BomWhereUsedVO;
import me.north30.erp.common.result.PageResult;

/**
 * BOM 应用服务接口：事务编排层（写操作事务边界 + 跨层/跨域调用编排），
 * 不写业务规则、不注入 Mapper。方法与 Controller 接口一一对应。
 * <p>事务约定：查询方法 @Transactional(readOnly = true)，写方法 @Transactional(rollbackFor = Exception.class)。</p>
 * <p>错误码约定：本域业务错误码占用 11101-11199 号段（11001-11999 物料/BOM 区间内 BOM 域占位，
 * 当前骨架不定义具体语义，D3 W5 落实现时逐项收敛到 BaseErrorCode 枚举）。</p>
 */
public interface BomApplicationService {

    /**
     * BOM 分页查询（BOM 编号模糊，父件/版本/状态/父件类型精确，创建时间倒序；
     * 父件编码/名称等展示字段经物料域批量名称接口回填，一次 IN 查询禁 N+1）。
     *
     * @param query 查询参数
     * @return BOM 分页结果
     */
    PageResult<BomVO> page(BomQueryDTO query);

    /**
     * BOM 详情（头信息 + 明细集合 + 乐观锁版本；不存在抛业务异常）。
     *
     * @param id BOM 头 ID
     * @return BOM 详情 VO
     */
    BomDetailVO getDetail(Long id);

    /**
     * BOM 多级展开树（按明细递归展开，深度上限 10 层；子件编码/名称经物料域批量回填；
     * 环路由保存前环路检测与层级上限双重防护）。
     *
     * @param id BOM 头 ID
     * @return BOM 树根节点
     */
    BomTreeVO getTree(Long id);

    /**
     * 新增 BOM：编号服务端生成（BM+父件编码去连字符+2 位版本序号），初始 0-草稿；
     * 父件须为半成品/成品，同父件下版本号唯一，明细子件须为启用状态物料，保存前须过环路检测。
     *
     * @param dto 创建参数
     * @return 新 BOM ID、编号与乐观锁版本
     */
    BomMutationVO create(BomCreateDTO dto);

    /**
     * 修改 BOM（仅 0-草稿可修改，部分更新 + 乐观锁；
     * quantity/remark null 表示不修改，items 非 null 时全量替换明细行）。
     *
     * @param id  BOM 头 ID
     * @param dto 修改参数
     * @return BOM ID、编号与更新后乐观锁版本
     */
    BomMutationVO update(Long id, BomUpdateDTO dto);

    /**
     * 删除 BOM（仅 0-草稿可删除，头与明细一并逻辑删除）。
     *
     * @param id BOM 头 ID
     */
    void delete(Long id);

    /**
     * 提交审核（状态机守卫：仅 0-草稿可提交，置 1-审核）。
     *
     * @param id  BOM 头 ID
     * @param dto 提交参数（乐观锁版本）
     * @return BOM ID、编号与更新后乐观锁版本
     */
    BomMutationVO submit(Long id, BomSubmitDTO dto);

    /**
     * 审核（状态机守卫：仅 1-审核可审核；通过进入待生效、驳回回 0-草稿；审核人/审核时间落库）。
     *
     * @param id  BOM 头 ID
     * @param dto 审核参数（乐观锁版本 + 通过/驳回结论）
     * @return BOM ID、编号与更新后乐观锁版本
     */
    BomMutationVO approve(Long id, BomApproveDTO dto);

    /**
     * 生效（状态机守卫：审核通过后方可生效，置 2-生效并回填生效/失效日期；
     * 同父件原生效版本自动置 3-历史——同一父件仅一个生效版本）。
     *
     * @param id  BOM 头 ID
     * @param dto 生效参数（乐观锁版本 + 生效/失效日期）
     * @return BOM ID、编号与更新后乐观锁版本
     */
    BomMutationVO effective(Long id, BomEffectiveDTO dto);

    /**
     * 新版本（基于指定版本复制头与明细生成新草稿，bomVersion 递增；原版本不受影响）。
     *
     * @param id 源 BOM 头 ID
     * @return 新 BOM ID、编号与乐观锁版本
     */
    BomMutationVO newVersion(Long id);

    /**
     * 环路检测（以 parentMaterialId 为根沿 items 展开检测，骨架期口径：
     * parentMaterialId + items 现场校验；valid=false 时返回环路物料编码链）。
     *
     * @param dto 检测参数
     * @return 检测结果
     */
    BomCycleCheckVO cycleCheck(BomCycleCheckDTO dto);

    /**
     * BOM 反查（按子件物料 ID 反查引用它的 BOM 头集合，含父件编码/名称与用量）。
     *
     * @param childMaterialId 子件物料 ID
     * @return 反查结果列表
     */
    List<BomWhereUsedVO> whereUsed(Long childMaterialId);
}
