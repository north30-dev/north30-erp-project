package me.north30.erp.base.supplier.vo;

/**
 * 供应商详情 VO（全字段出参）。
 * <p>银行账号对非财务角色掩码展示（掩码口径待 D3 W5 落地）；
 * 绩效总分为 6 位小数字符串，审计时间为 "yyyy-MM-dd HH:mm:ss" 字符串。</p>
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
 * @param bankName                开户行
 * @param bankAccount             银行账号（非财务角色掩码）
 * @param rating                  评级 A/B/C
 * @param leadTime                供应商交货提前期（天）
 * @param latestScore             最近月度绩效总分（6 位小数字符串）
 * @param status                  状态 0-停用 1-启用
 * @param version                 乐观锁版本号
 * @param createBy                创建人
 * @param createTime              创建时间（yyyy-MM-dd HH:mm:ss）
 * @param updateBy                最后修改人
 * @param updateTime              最后修改时间（yyyy-MM-dd HH:mm:ss）
 * @param remark                  备注
 */
public record SupplierDetailVO(
    Long id,
    String supplierCode,
    String supplierName,
    String unifiedSocialCreditCode,
    String contact,
    String phone,
    String supplyCategory,
    String settlementMethod,
    String paymentTerms,
    String bankName,
    String bankAccount,
    String rating,
    Integer leadTime,
    String latestScore,
    Integer status,
    Integer version,
    String createBy,
    String createTime,
    String updateBy,
    String updateTime,
    String remark
) {
}
