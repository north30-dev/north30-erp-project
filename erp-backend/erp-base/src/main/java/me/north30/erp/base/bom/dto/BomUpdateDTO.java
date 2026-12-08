package me.north30.erp.base.bom.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 修改 BOM 请求 DTO（部分更新语义 + 乐观锁）。
 * <p>仅 0-草稿状态可修改；quantity/remark 为部分更新语义（null 表示不修改），
 * items 传 null 表示不修改明细，非 null 时全量替换明细行。</p>
 *
 * @param quantity 父件基准数量（6 位小数字符串，null 表示不修改）
 * @param remark   备注（≤500，null 表示不修改）
 * @param items    BOM 明细行集合（null 表示不修改；非 null 时全量覆盖，须含全部生效行）
 * @param version  乐观锁版本号（必填，与 base_bom.version 一致）
 */
public record BomUpdateDTO(
    @Pattern(regexp = "^\\d{1,14}(\\.\\d{1,6})?$", message = "父件基准数量须为非负数字（最多 6 位小数）")
    String quantity,

    @Size(max = 500, message = "备注长度不能超过 500")
    String remark,

    @Valid
    List<BomItemDTO> items,

    @NotNull(message = "乐观锁版本号不能为空")
    Integer version
) {
}
