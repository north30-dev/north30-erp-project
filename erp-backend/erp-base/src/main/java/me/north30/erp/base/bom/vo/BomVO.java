package me.north30.erp.base.bom.vo;

/**
 * BOM 列表项 VO（列表页出参）。
 * <p>数量为 6 位小数字符串口径；日期/时间为字符串口径。</p>
 *
 * @param id               BOM 头 ID
 * @param bomCode          BOM 编号
 * @param parentMaterialId 父件物料 ID
 * @param bomVersion       BOM 版本号
 * @param quantity         父件基准数量（6 位小数字符串）
 * @param bomLevel         BOM 层级
 * @param status           状态 0-草稿 1-审核 2-生效 3-历史
 * @param effectiveDate    生效日期（yyyy-MM-dd）
 * @param expiryDate       失效日期（yyyy-MM-dd）
 * @param approveBy        审核人
 * @param approveTime      审核时间（yyyy-MM-dd HH:mm:ss）
 * @param remark           备注
 */
public record BomVO(
    Long id,
    String bomCode,
    Long parentMaterialId,
    String bomVersion,
    String quantity,
    Integer bomLevel,
    Integer status,
    String effectiveDate,
    String expiryDate,
    String approveBy,
    String approveTime,
    String remark
) {
}
