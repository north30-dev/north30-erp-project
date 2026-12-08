package me.north30.erp.base.customer.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 客户启用/停用请求 DTO。
 *
 * @param status  目标状态（必填：0-停用 1-启用，同值流转幂等）
 * @param version 乐观锁版本号（必填，与 base_customer.version 一致）
 */
public record CustomerStatusDTO(

    @NotNull(message = "目标状态不能为空")
    @Min(value = 0, message = "状态取值仅支持 0-停用 1-启用")
    @Max(value = 1, message = "状态取值仅支持 0-停用 1-启用")
    Integer status,

    @NotNull(message = "乐观锁版本号不能为空")
    Integer version
) {
}
