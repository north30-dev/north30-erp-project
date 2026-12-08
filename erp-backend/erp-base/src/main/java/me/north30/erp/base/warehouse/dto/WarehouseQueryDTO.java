package me.north30.erp.base.warehouse.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * 仓库列表查询请求 DTO（GET 查询参数绑定，列表查询不翻页）。
 *
 * @param warehouseCode 仓库编码（模糊）
 * @param warehouseName 仓库名称（模糊）
 * @param warehouseType 仓库类型 1-原材料仓 2-半成品仓 3-成品仓 4-退货/隔离仓（精确）
 * @param status        状态 0-停用 1-启用（精确）
 */
public record WarehouseQueryDTO(

    @Size(max = 50, message = "仓库编码长度不能超过 50")
    String warehouseCode,

    @Size(max = 100, message = "仓库名称长度不能超过 100")
    String warehouseName,

    @Min(value = 1, message = "仓库类型取值仅支持 1-原材料仓 2-半成品仓 3-成品仓 4-退货/隔离仓")
    @Max(value = 4, message = "仓库类型取值仅支持 1-原材料仓 2-半成品仓 3-成品仓 4-退货/隔离仓")
    Integer warehouseType,

    @Min(value = 0, message = "状态取值仅支持 0-停用 1-启用")
    @Max(value = 1, message = "状态取值仅支持 0-停用 1-启用")
    Integer status
) {
}
