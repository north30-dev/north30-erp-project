package me.north30.erp.base.bom.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * BOM 环路检测请求 DTO（骨架期口径：parentMaterialId + items 现场校验，保存前预检）。
 * <p>以 parentMaterialId 为根，沿 items 的 childMaterialId 向下展开：若任意子件可回到
 * 父件（或子件链自身成环）则判定存在环路，valid=false 并返回环路物料链。</p>
 *
 * @param parentMaterialId 父件物料 ID（必填）
 * @param items            BOM 明细行集合（必填非空，检测 childMaterialId 链路）
 */
public record BomCycleCheckDTO(
    @NotNull(message = "父件物料不能为空")
    Long parentMaterialId,

    @NotEmpty(message = "BOM 明细不能为空")
    @Valid
    List<BomItemDTO> items
) {
}
