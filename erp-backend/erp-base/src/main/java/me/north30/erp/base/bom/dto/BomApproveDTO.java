package me.north30.erp.base.bom.dto;

import jakarta.validation.constraints.NotNull;

/**
 * BOM 审核请求 DTO（通过或驳回）。
 *
 * @param version  乐观锁版本号（必填，与 base_bom.version 一致）
 * @param approved 审核结论（必填，true-审核通过 / false-审核驳回）
 */
public record BomApproveDTO(
    @NotNull(message = "乐观锁版本号不能为空")
    Integer version,

    @NotNull(message = "审核结论不能为空")
    Boolean approved
) {
}
