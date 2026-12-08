package me.north30.erp.base.bom.vo;

/**
 * BOM 导出行 VO（CSV 导出用：BOM 头信息与明细行合成的扁平行，一行一个子件）。
 * <p>数量/比率为 6 位小数字符串口径；日期为字符串口径；导出装配逻辑 D3 W5 落实现。</p>
 *
 * @param bomCode            BOM 编号
 * @param parentMaterialCode 父件物料编码
 * @param parentMaterialName 父件物料名称
 * @param bomVersion         BOM 版本号
 * @param quantity           父件基准数量（6 位小数字符串）
 * @param bomLevel           BOM 层级
 * @param status             状态 0-草稿 1-审核 2-生效 3-历史
 * @param effectiveDate      生效日期（yyyy-MM-dd）
 * @param expiryDate         失效日期（yyyy-MM-dd）
 * @param childMaterialCode  子件物料编码
 * @param childMaterialName  子件物料名称
 * @param childQty           子件标准用量（6 位小数字符串）
 * @param lossRate           损耗率（%，6 位小数字符串口径）
 * @param scrapRate          报废率（%，6 位小数字符串口径）
 * @param seqNo              工序/行序号
 */
public record BomExportVO(
    String bomCode,
    String parentMaterialCode,
    String parentMaterialName,
    String bomVersion,
    String quantity,
    Integer bomLevel,
    Integer status,
    String effectiveDate,
    String expiryDate,
    String childMaterialCode,
    String childMaterialName,
    String childQty,
    String lossRate,
    String scrapRate,
    Integer seqNo
) {
}
