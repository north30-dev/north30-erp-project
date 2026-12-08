package me.north30.erp.base.bom.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * BOM 生效请求 DTO。
 * <p>生效后同父件原生效版本自动置 3-历史（同一父件仅一个生效版本），
 * 仅生效版本参与 MRP 运算与工单锁版。</p>
 *
 * @param version       乐观锁版本号（必填，与 base_bom.version 一致）
 * @param effectiveDate 生效日期（yyyy-MM-dd，必填）
 * @param expiryDate    失效日期（yyyy-MM-dd，可空，须晚于生效日期）
 */
public record BomEffectiveDTO(
    @NotNull(message = "乐观锁版本号不能为空")
    Integer version,

    @NotBlank(message = "生效日期不能为空")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "生效日期格式须为 yyyy-MM-dd")
    String effectiveDate,

    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "失效日期格式须为 yyyy-MM-dd")
    String expiryDate
) {
}
