package me.north30.erp.base.customer.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 修改客户请求 DTO（部分更新语义 + 乐观锁）。
 * <p>客户编码不可修改（无对应入参字段）；选填字段 null 表示不修改；
 * 乐观锁 version 不一致返回 409/10601。</p>
 *
 * @param customerName            客户名称（≤200，null 表示不修改）
 * @param unifiedSocialCreditCode 统一社会信用代码（≤18，null 表示不修改）
 * @param contact                 主联系人（≤50，null 表示不修改）
 * @param phone                   联系电话（≤30，null 表示不修改）
 * @param deliveryAddress         默认收货地址（≤300，null 表示不修改）
 * @param settlementMethod        结算方式（≤50，null 表示不修改）
 * @param creditLimit             信用额度（≥0，6 位小数字符串，null 表示不修改）
 * @param creditDays              信用期限（天，≥0，null 表示不修改）
 * @param region                  地区维度（≤50，null 表示不修改）
 * @param industry                行业维度（≤50，null 表示不修改）
 * @param scale                   规模维度（≤50，null 表示不修改）
 * @param customerLevel           客户等级（≤50，null 表示不修改）
 * @param tags                    多维分类标签集合（≤500，逗号分隔，null 表示不修改）
 * @param deptId                  归属销售分公司 ID（null 表示不修改）
 * @param ownerId                 客户负责人/业务员 ID（null 表示不修改）
 * @param bankName                开户行（≤100，null 表示不修改）
 * @param bankAccount             银行账号（≤50，null 表示不修改）
 * @param remark                  备注（≤500，null 表示不修改）
 * @param version                 乐观锁版本号（必填，与 base_customer.version 一致）
 */
public record CustomerUpdateDTO(

    @Size(max = 200, message = "客户名称长度不能超过 200")
    String customerName,

    @Size(max = 18, message = "统一社会信用代码长度不能超过 18")
    String unifiedSocialCreditCode,

    @Size(max = 50, message = "主联系人长度不能超过 50")
    String contact,

    @Size(max = 30, message = "联系电话长度不能超过 30")
    String phone,

    @Size(max = 300, message = "默认收货地址长度不能超过 300")
    String deliveryAddress,

    @Size(max = 50, message = "结算方式长度不能超过 50")
    String settlementMethod,

    @Pattern(regexp = "^\\d{1,14}(\\.\\d{1,6})?$", message = "信用额度须为非负数字（最多 6 位小数）")
    String creditLimit,

    @Min(value = 0, message = "信用期限不能小于 0")
    Integer creditDays,

    @Size(max = 50, message = "地区长度不能超过 50")
    String region,

    @Size(max = 50, message = "行业长度不能超过 50")
    String industry,

    @Size(max = 50, message = "规模长度不能超过 50")
    String scale,

    @Size(max = 50, message = "客户等级长度不能超过 50")
    String customerLevel,

    @Size(max = 500, message = "标签集合长度不能超过 500")
    String tags,

    Long deptId,

    Long ownerId,

    @Size(max = 100, message = "开户行长度不能超过 100")
    String bankName,

    @Size(max = 50, message = "银行账号长度不能超过 50")
    String bankAccount,

    @Size(max = 500, message = "备注长度不能超过 500")
    String remark,

    @NotNull(message = "乐观锁版本号不能为空")
    Integer version
) {
}
