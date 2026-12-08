package me.north30.erp.base.warehouse.vo;

/**
 * 库位列表项 VO（含所属仓库 ID）。
 * <p>库位容量为 6 位小数字符串（接口文档 1.7 口径）。</p>
 *
 * @param id           库位 ID
 * @param locationCode 库位编码
 * @param locationName 库位名称
 * @param warehouseId  所属仓库 ID（base_warehouse.id）
 * @param area         库区
 * @param capacity     库位容量标记（6 位小数字符串）
 * @param isDefault    是否仓库默认库位 0-否 1-是
 * @param status       状态 0-停用 1-启用
 */
public record LocationVO(
    Long id,
    String locationCode,
    String locationName,
    Long warehouseId,
    String area,
    String capacity,
    Integer isDefault,
    Integer status
) {
}
