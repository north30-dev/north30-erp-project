package me.north30.erp.base.warehouse.vo;

/**
 * 新增/修改库位响应 VO。
 *
 * @param id           库位 ID
 * @param locationCode 库位编码
 * @param warehouseId  所属仓库 ID
 * @param version      乐观锁版本号（修改时回传最新值）
 */
public record LocationMutationVO(
    Long id,
    String locationCode,
    Long warehouseId,
    Integer version
) {
}
