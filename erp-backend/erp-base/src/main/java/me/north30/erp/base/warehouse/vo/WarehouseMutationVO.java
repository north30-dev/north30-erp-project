package me.north30.erp.base.warehouse.vo;

/**
 * 新增/修改仓库响应 VO。
 *
 * @param id            仓库 ID
 * @param warehouseCode 仓库编码
 * @param version       乐观锁版本号（修改时回传最新值）
 */
public record WarehouseMutationVO(
    Long id,
    String warehouseCode,
    Integer version
) {
}
