package me.north30.erp.base.customer.vo;

/**
 * 客户列表项 VO。
 * <p>金额为 6 位小数字符串（接口文档 1.7 口径）；开户行/银行账号脱敏展示口径由详情域落地。</p>
 *
 * @param id                      客户 ID
 * @param customerCode            客户编码
 * @param customerName            客户名称
 * @param unifiedSocialCreditCode 统一社会信用代码
 * @param contact                 主联系人
 * @param phone                   联系电话
 * @param deliveryAddress         默认收货地址
 * @param settlementMethod        结算方式
 * @param creditLimit             信用额度（6 位小数字符串）
 * @param creditDays              信用期限（天）
 * @param region                  地区维度
 * @param industry                行业维度
 * @param scale                   规模维度
 * @param customerLevel           客户等级
 * @param tags                    多维分类标签集合（逗号分隔）
 * @param deptId                  归属销售分公司 ID
 * @param ownerId                 客户负责人/业务员 ID
 * @param bankName                开户行
 * @param bankAccount             银行账号
 * @param status                  状态 0-停用 1-启用
 */
public record CustomerVO(
    Long id,
    String customerCode,
    String customerName,
    String unifiedSocialCreditCode,
    String contact,
    String phone,
    String deliveryAddress,
    String settlementMethod,
    String creditLimit,
    Integer creditDays,
    String region,
    String industry,
    String scale,
    String customerLevel,
    String tags,
    Long deptId,
    Long ownerId,
    String bankName,
    String bankAccount,
    Integer status
) {
}
