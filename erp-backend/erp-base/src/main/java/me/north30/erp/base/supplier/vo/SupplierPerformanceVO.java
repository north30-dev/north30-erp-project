package me.north30.erp.base.supplier.vo;

/**
 * 供应商绩效视图 VO（绩效查询出参，D5 采购域 PUR-08 预留）。
 * <p>用于采购下单时的供应商评级/提前期/最近月度绩效总分展示与排序。</p>
 *
 * @param id           供应商 ID
 * @param supplierCode 供应商编码
 * @param supplierName 供应商名称（工商全称）
 * @param rating       评级 A/B/C
 * @param leadTime     供应商交货提前期（天）
 * @param latestScore  最近月度绩效总分（6 位小数字符串）
 */
public record SupplierPerformanceVO(
    Long id,
    String supplierCode,
    String supplierName,
    String rating,
    Integer leadTime,
    String latestScore
) {
}
