package me.north30.erp.base.warehouse.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 修改仓库请求 DTO（部分更新语义 + 乐观锁）。
 * <p>仓库编码不可修改（无对应入参字段）；选填字段 null 表示不修改；
 * version 与库内不一致返回 409/10601。</p>
 *
 * @param warehouseName 仓库名称（≤100，null 表示不修改）
 * @param warehouseType 仓库类型 1-原材料仓 2-半成品仓 3-成品仓 4-退货/隔离仓（null 表示不修改）
 * @param deptId        所属组织 ID（null 表示不修改）
 * @param address       仓库地址（≤200，null 表示不修改）
 * @param keeper        仓管员（≤50，null 表示不修改）
 * @param isDefault     是否默认仓 0-否 1-是（null 表示不修改）
 * @param remark        备注（≤500，null 表示不修改）
 * @param version       乐观锁版本号（必填，与 base_warehouse.version 一致）
 */
public record WarehouseUpdateDTO(

    @Size(max = 100, message = "仓库名称长度不能超过 100")
    String warehouseName,

    @Min(value = 1, message = "仓库类型取值仅支持 1-原材料仓 2-半成品仓 3-成品仓 4-退货/隔离仓")
    @Max(value = 4, message = "仓库类型取值仅支持 1-原材料仓 2-半成品仓 3-成品仓 4-退货/隔离仓")
    Integer warehouseType,

    Long deptId,

    @Size(max = 200, message = "仓库地址长度不能超过 200")
    String address,

    @Size(max = 50, message = "仓管员长度不能超过 50")
    String keeper,

    @Min(value = 0, message = "默认仓标记取值仅支持 0-否 1-是")
    @Max(value = 1, message = "默认仓标记取值仅支持 0-否 1-是")
    Integer isDefault,

    @Size(max = 500, message = "备注长度不能超过 500")
    String remark,

    @NotNull(message = "乐观锁版本号不能为空")
    Integer version
) {
}
