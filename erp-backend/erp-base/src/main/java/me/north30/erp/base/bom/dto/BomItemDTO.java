package me.north30.erp.base.bom.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * BOM 明细行 DTO（BomCreateDTO/BomUpdateDTO/BomCycleCheckDTO 复用；数量/比率以字符串传输）。
 *
 * @param childMaterialId     子件物料 ID（必填，须为启用状态物料；同 BOM 内不可重复）
 * @param childQty            子件标准用量（必填，按 1 个父件折算，>0，6 位小数字符串）
 * @param lossRate            损耗率（%，0~100，最多 2 位小数，缺省 0）
 * @param scrapRate           报废率（%，0~100，最多 2 位小数，缺省 0）
 * @param seqNo               工序/行序号（缺省 1）
 * @param isAlternative       是否替代料（缺省 false）
 * @param alternativePriority 替代优先级（1 最高，isAlternative=true 时有效）
 * @param replaceRule         替代规则 1-完全替代(1:1) 2-部分替代(按比例)（缺省 1）
 * @param replaceRatio        替代比例（部分替代时有效，6 位小数字符串）
 * @param effectiveDate       替代关系生效日期（yyyy-MM-dd，可空）
 */
public record BomItemDTO(
    @NotNull(message = "子件物料不能为空")
    Long childMaterialId,

    @NotNull(message = "子件标准用量不能为空")
    @Pattern(regexp = "^\\d{1,14}(\\.\\d{1,6})?$", message = "子件标准用量须为非负数字（最多 6 位小数）")
    String childQty,

    @Pattern(regexp = "^\\d{1,3}(\\.\\d{1,2})?$", message = "损耗率须为 0~100 的数字（最多 2 位小数）")
    String lossRate,

    @Pattern(regexp = "^\\d{1,3}(\\.\\d{1,2})?$", message = "报废率须为 0~100 的数字（最多 2 位小数）")
    String scrapRate,

    @Min(value = 1, message = "工序/行序号不能小于 1")
    Integer seqNo,

    Boolean isAlternative,

    @Min(value = 1, message = "替代优先级不能小于 1")
    Integer alternativePriority,

    @Min(value = 1, message = "替代规则取值仅支持 1-完全替代 2-部分替代")
    @Max(value = 2, message = "替代规则取值仅支持 1-完全替代 2-部分替代")
    Integer replaceRule,

    @Pattern(regexp = "^\\d{1,14}(\\.\\d{1,6})?$", message = "替代比例须为非负数字（最多 6 位小数）")
    String replaceRatio,

    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "生效日期格式须为 yyyy-MM-dd")
    String effectiveDate
) {
}
