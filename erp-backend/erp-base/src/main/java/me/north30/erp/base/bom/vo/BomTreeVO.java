package me.north30.erp.base.bom.vo;

import java.util.List;

/**
 * BOM 多级展开树节点 VO（children 自底向上递归构造，深度上限 10 层）。
 * <p>子件编码/名称由物料域批量接口回填（一次 IN 查询，禁 N+1）。</p>
 *
 * @param childMaterialId   子件物料 ID
 * @param childMaterialCode 子件物料编码
 * @param childMaterialName 子件物料名称
 * @param childQty          子件标准用量（6 位小数字符串）
 * @param children          下级节点集合（叶子节点为空列表）
 */
public record BomTreeVO(
    Long childMaterialId,
    String childMaterialCode,
    String childMaterialName,
    String childQty,
    List<BomTreeVO> children
) {
}
