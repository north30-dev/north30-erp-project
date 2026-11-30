package me.north30.erp.system.dict.vo;

/**
 * 字典类型项数统计行：类型分页列表派生 itemCounts 用，单次 groupBy 聚合查询的返回行。
 *
 * @param dictType 类型编码
 * @param cnt 字典项数量
 */
public record DictItemCountVO(
    String dictType,
    Long cnt) {
}
