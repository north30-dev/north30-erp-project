package me.north30.erp.base.bom.vo;

/**
 * BOM 反查（该子件被哪些父件使用）结果 VO。
 * <p>子件物料 ID 为入参，不再回传；数量为 6 位小数字符串口径。</p>
 *
 * @param parentBomId        父 BOM 头 ID
 * @param bomCode            BOM 编号
 * @param bomVersion         BOM 版本号
 * @param parentMaterialId   父件物料 ID
 * @param parentMaterialCode 父件物料编码
 * @param parentMaterialName 父件物料名称
 * @param childQty           该父件下本子件的标准用量（6 位小数字符串）
 */
public record BomWhereUsedVO(
    Long parentBomId,
    String bomCode,
    String bomVersion,
    Long parentMaterialId,
    String parentMaterialCode,
    String parentMaterialName,
    String childQty
) {
}
