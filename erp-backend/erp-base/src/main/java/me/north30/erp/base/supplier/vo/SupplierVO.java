package me.north30.erp.base.supplier.vo;

/**
 * 供应商列表项 VO（分页查询出参）。
 * <p>不含开户行/银行账号等财务敏感字段（仅详情接口按角色掩码展示）；
 * 绩效总分为 6 位小数字符串（接口文档 1.7 口径）。</p>
 *
 * @param id                      供应商 ID
 * @param supplierCode            供应商编码
 * @param supplierName            供应商名称（工商全称）
 * @param unifiedSocialCreditCode 统一社会信用代码（18 位）
 * @param contact                 主联系人
 * @param phone                   联系电话
 * @param supplyCategory          供货品类（物料分类编码集合，逗号分隔）
 * @param settlementMethod        结算方式
 * @param paymentTerms            付款条件
 * @param rating                  评级 A/B/C
 * @param leadTime                供应商交货提前期（天）
 * @param latestScore             最近月度绩效总分（6 位小数字符串）
 * @param status                  状态 0-停用 1-启用
 */
public record SupplierVO(
    Long id,
    String supplierCode,
    String supplierName,
    String unifiedSocialCreditCode,
    String contact,
    String phone,
    String supplyCategory,
    String settlementMethod,
    String paymentTerms,
    String rating,
    Integer leadTime,
    String latestScore,
    Integer status
) {
}
