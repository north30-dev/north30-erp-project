package me.north30.erp.base.warehouse.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 新增仓库请求 DTO。
 * <p>仓库编码全局唯一；isDefault 缺省 0，置 1 时须做默认仓互斥校验（待 D3 W5 落地）。</p>
 *
 * @param warehouseCode 仓库编码（必填，≤50，全局唯一）
 * @param warehouseName 仓库名称（必填，≤100）
 * @param warehouseType 仓库类型（必填 1-原材料仓 2-半成品仓 3-成品仓 4-退货/隔离仓）
 * @param deptId        所属组织 ID（sys_dept.id）
 * @param address       仓库地址（≤200）
 * @param keeper        仓管员（≤50）
 * @param isDefault     是否默认仓 0-否 1-是（缺省 0）
 * @param remark        备注（≤500）
 */
public record WarehouseCreateDTO(

    @NotBlank(message = "仓库编码不能为空")
    @Size(max = 50, message = "仓库编码长度不能超过 50")
    String warehouseCode,

    @NotBlank(message = "仓库名称不能为空")
    @Size(max = 100, message = "仓库名称长度不能超过 100")
    String warehouseName,

    @NotNull(message = "仓库类型不能为空")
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
    String remark
) {
}
