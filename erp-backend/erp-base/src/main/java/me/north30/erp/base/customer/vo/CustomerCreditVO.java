package me.north30.erp.base.customer.vo;

/**
 * 客户信用信息 VO（授信口径，CS-03 与销售信用管控用）。
 *
 * @param id           客户 ID
 * @param customerCode 客户编码
 * @param customerName 客户名称
 * @param creditLimit  信用额度（6 位小数字符串）
 * @param creditDays   信用期限（天）
 */
public record CustomerCreditVO(
    Long id,
    String customerCode,
    String customerName,
    String creditLimit,
    Integer creditDays
) {
}
