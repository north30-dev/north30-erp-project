package me.north30.erp.base.bom.vo;

/**
 * BOM 变更结果 VO（新增/修改/删除/提交/审核/生效/新版本等写操作统一出参）。
 *
 * @param id      BOM 头 ID
 * @param bomCode BOM 编号
 * @param version 乐观锁版本号（变更后最新值，后续写请求回传）
 */
public record BomMutationVO(
    Long id,
    String bomCode,
    Integer version
) {
}
