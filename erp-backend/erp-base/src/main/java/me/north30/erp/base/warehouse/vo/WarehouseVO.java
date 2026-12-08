package me.north30.erp.base.warehouse.vo;

/**
 * 仓库列表项 VO。
 *
 * @param id            仓库 ID
 * @param warehouseCode 仓库编码
 * @param warehouseName 仓库名称
 * @param warehouseType 仓库类型 1-原材料仓 2-半成品仓 3-成品仓 4-退货/隔离仓
 * @param deptId        所属组织 ID（sys_dept.id）
 * @param address       仓库地址
 * @param keeper        仓管员
 * @param isDefault     是否默认仓 0-否 1-是
 * @param status        状态 0-停用 1-启用
 */
public record WarehouseVO(
    Long id,
    String warehouseCode,
    String warehouseName,
    Integer warehouseType,
    Long deptId,
    String address,
    String keeper,
    Integer isDefault,
    Integer status
) {
}
