package me.north30.erp.base.supplier.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 供应商启用/停用请求 DTO（乐观锁）。
 *
 * @param status  目标状态 0-停用 1-启用（必填）
 * @param version 乐观锁版本号（必填，与 base_supplier.version 一致，不一致返回 409/10601）
 */
public record SupplierStatusDTO(

    @NotNull(message = "状态不能为空")
    @Min(value = 0, message = "状态取值仅支持 0-停用 1-启用")
    @Max(value = 1, message = "状态取值仅支持 0-停用 1-启用")
    Integer status,

    @NotNull(message = "乐观锁版本号不能为空")
    Integer version
) {
}
