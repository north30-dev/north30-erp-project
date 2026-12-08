package me.north30.erp.base.supplier.vo;

/**
 * 供应商启用/停用响应 VO（状态流转出参）。
 *
 * @param id      供应商 ID
 * @param status  变更后状态 0-停用 1-启用
 * @param version 写库后的最新乐观锁版本号
 */
public record SupplierStatusVO(
    Long id,
    Integer status,
    Integer version
) {
}
