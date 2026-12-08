package me.north30.erp.base.bom.dto;

import jakarta.validation.constraints.NotNull;

/**
 * BOM 提交审核请求 DTO。
 *
 * @param version 乐观锁版本号（必填，与 base_bom.version 一致）
 */
public record BomSubmitDTO(
    @NotNull(message = "乐观锁版本号不能为空")
    Integer version
) {
}
