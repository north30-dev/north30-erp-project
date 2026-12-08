package me.north30.erp.base.bom.vo;

/**
 * BOM 明细项 VO。
 * <p>数量/比率为 6 位小数字符串口径；日期为字符串口径。</p>
 *
 * @param id                  明细行 ID
 * @param bomId               所属 BOM 头 ID
 * @param childMaterialId     子件物料 ID
 * @param childQty            子件标准用量（6 位小数字符串）
 * @param lossRate            损耗率（%，6 位小数字符串口径）
 * @param scrapRate           报废率（%，6 位小数字符串口径）
 * @param seqNo               工序/行序号
 * @param isAlternative       是否替代料
 * @param alternativePriority 替代优先级（1 最高）
 * @param replaceRule         替代规则 1-完全替代(1:1) 2-部分替代(按比例)
 * @param replaceRatio        替代比例（6 位小数字符串）
 * @param effectiveDate       替代关系生效日期（yyyy-MM-dd）
 * @param remark              备注
 */
public record BomItemVO(
    Long id,
    Long bomId,
    Long childMaterialId,
    String childQty,
    String lossRate,
    String scrapRate,
    Integer seqNo,
    Boolean isAlternative,
    Integer alternativePriority,
    Integer replaceRule,
    String replaceRatio,
    String effectiveDate,
    String remark
) {
}
