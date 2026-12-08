package me.north30.erp.base.supplier.vo;

/**
 * 供应商新增/修改响应 VO（写操作出参）。
 *
 * @param id           供应商 ID
 * @param supplierCode 供应商编码
 * @param version      写库后的最新乐观锁版本号
 */
public record SupplierMutationVO(
    Long id,
    String supplierCode,
    Integer version
) {
}
