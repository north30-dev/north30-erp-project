package me.north30.erp.base.supplier.service;

import me.north30.erp.base.supplier.dto.SupplierCreateDTO;
import me.north30.erp.base.supplier.dto.SupplierQueryDTO;
import me.north30.erp.base.supplier.dto.SupplierStatusDTO;
import me.north30.erp.base.supplier.dto.SupplierUpdateDTO;
import me.north30.erp.base.supplier.vo.SupplierDetailVO;
import me.north30.erp.base.supplier.vo.SupplierMutationVO;
import me.north30.erp.base.supplier.vo.SupplierPerformanceVO;
import me.north30.erp.base.supplier.vo.SupplierStatusVO;
import me.north30.erp.base.supplier.vo.SupplierVO;
import me.north30.erp.common.result.PageResult;

/**
 * 供应商应用服务接口：事务编排层（写操作事务边界 + 跨层/跨域调用编排），
 * 不写业务规则、不注入 Mapper。方法与 Controller 接口一一对应。
 * <p>业务约定：供应商编码全局唯一，唯一性冲突/不存在暂用 11250 号段占位
 * （正式错误码以 ErrorCode 枚举落地为准）；评级口径 A/B/C（PUR-08，缺省 C）；
 * 交货提前期单位为天（缺省 15）；最近月度绩效总分 DECIMAL(5,2)（采购下单展示排序）；
 * 修改/状态流转携带乐观锁 version，不一致返回 HTTP 409/10601；
 * 绩效查询接口为 D5 采购域（PUR-08）预留的数据出口。</p>
 */
public interface SupplierApplicationService {

    /**
     * 供应商分页查询（编码/名称模糊，状态/评级/供货品类精确）。
     *
     * @param query 查询参数
     * @return 供应商分页结果
     */
    PageResult<SupplierVO> page(SupplierQueryDTO query);

    /**
     * 供应商详情（不存在返回 422/11250 号段占位；银行账号按角色掩码）。
     *
     * @param id 供应商 ID
     * @return 供应商详情 VO
     */
    SupplierDetailVO getDetail(Long id);

    /**
     * 新增供应商：编码唯一守卫（11250 号段占位），
     * 缺省评级 C/提前期 15/绩效总分 0/状态 1-启用。
     *
     * @param dto 创建参数
     * @return 新供应商 ID、编码与最新乐观锁版本
     */
    SupplierMutationVO create(SupplierCreateDTO dto);

    /**
     * 修改供应商（部分更新语义，null 表示不修改；编码不可修改；乐观锁 409/10601）。
     *
     * @param id  供应商 ID
     * @param dto 修改参数
     * @return 供应商 ID、编码与最新乐观锁版本
     */
    SupplierMutationVO update(Long id, SupplierUpdateDTO dto);

    /**
     * 删除供应商（逻辑删除；被采购单据引用的删除守卫待 D5 采购域落地后接入）。
     *
     * @param id 供应商 ID
     */
    void delete(Long id);

    /**
     * 供应商启用/停用（0-停用 1-启用，乐观锁 409/10601）。
     *
     * @param id  供应商 ID
     * @param dto 状态变更参数
     * @return 变更后状态与最新乐观锁版本
     */
    SupplierStatusVO updateStatus(Long id, SupplierStatusDTO dto);

    /**
     * 供应商绩效查询（评级/交货提前期/最近月度绩效总分；D5 采购域 PUR-08 预留）。
     *
     * @param id 供应商 ID
     * @return 绩效视图 VO
     */
    SupplierPerformanceVO getPerformance(Long id);
}
