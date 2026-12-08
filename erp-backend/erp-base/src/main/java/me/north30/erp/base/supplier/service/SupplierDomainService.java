package me.north30.erp.base.supplier.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import me.north30.erp.base.supplier.dto.SupplierQueryDTO;
import me.north30.erp.base.supplier.entity.BaseSupplier;

/**
 * 供应商领域服务接口：承载本域业务规则（编码唯一、状态流转、删除守卫）
 * 与本域 Mapper 网关（base_supplier）。
 * <p>领域服务只依赖本域 Mapper，不注入任何跨域服务；
 * 跨域数据（采购单据引用计数等）由应用服务层编排后作参数传入。</p>
 * <p>业务约定：供应商编码全局唯一，唯一性冲突/不存在暂用 11250 号段占位
 * （正式错误码以 ErrorCode 枚举落地为准）；评级口径 A/B/C（PUR-08）；
 * 更新 0 行视为乐观锁冲突（10601，HTTP 409）。</p>
 */
public interface SupplierDomainService {

    /**
     * 校验供应商存在，不存在抛 11250 号段占位错误（@TableLogic 自动过滤已删除行）。
     *
     * @param id 供应商 ID
     * @return 供应商实体
     */
    BaseSupplier requireSupplier(Long id);

    /**
     * 编码唯一性守卫（11250 号段占位）。
     *
     * @param supplierCode 供应商编码
     * @param excludeId    排除的供应商 ID（修改传自身 ID，新增传 null）
     */
    void requireCodeAvailable(String supplierCode, Long excludeId);

    /**
     * 新增供应商落库（主键由 MyBatis-Plus 雪花算法回填）。
     *
     * @param supplier 供应商实体
     * @return 供应商实体（回填主键）
     */
    BaseSupplier insert(BaseSupplier supplier);

    /**
     * 更新供应商行，更新 0 行视为乐观锁冲突（10601，HTTP 409）。
     *
     * @param supplier 供应商实体（version 须携带客户端版本号）
     */
    void updateRow(BaseSupplier supplier);

    /**
     * 按 ID 逻辑删除供应商。
     *
     * @param id 供应商 ID
     */
    void deleteById(Long id);

    /**
     * 供应商分页查询（创建时间倒序）。
     *
     * @param query 查询参数
     * @return 供应商分页结果
     */
    Page<BaseSupplier> pageSuppliers(SupplierQueryDTO query);
}
