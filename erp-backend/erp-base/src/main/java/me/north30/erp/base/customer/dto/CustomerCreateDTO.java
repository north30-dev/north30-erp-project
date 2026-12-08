package me.north30.erp.base.customer.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 新增客户请求 DTO。
 * <p>客户编码全库唯一由服务端守卫（11201 号段占位）；信用额度以字符串传输
 * （6 位小数口径，接口文档 1.7），服务端解析为 DECIMAL(20,6)；
 * 信用额度缺省 0、信用期限缺省 60、初始状态 1-启用，由服务端兜底。</p>
 *
 * @param customerCode            客户编码（必填，≤50，CUS + 4 位流水口径，全库唯一）
 * @param customerName            客户名称（必填，≤200，工商全称）
 * @param unifiedSocialCreditCode 统一社会信用代码（≤18，GB 32100 口径）
 * @param contact                 主联系人（≤50）
 * @param phone                   联系电话（≤30）
 * @param deliveryAddress         默认收货地址（≤300，多地址记入备注）
 * @param settlementMethod        结算方式（≤50，款到发货/月结30天/月结60天/月结90天）
 * @param creditLimit             信用额度（≥0，6 位小数字符串，缺省 0）
 * @param creditDays              信用期限（天，≥0，缺省 60）
 * @param region                  地区维度（≤50，华东/华南/华北）
 * @param industry                行业维度（≤50）
 * @param scale                   规模维度（≤50）
 * @param customerLevel           客户等级（≤50，战略/重点/普通）
 * @param tags                    多维分类标签集合（≤500，逗号分隔）
 * @param deptId                  归属销售分公司 ID（sys_dept.id，数据权限）
 * @param ownerId                 客户负责人/业务员 ID（sys_user.id，数据权限）
 * @param bankName                开户行（≤100，脱敏展示）
 * @param bankAccount             银行账号（≤50，非财务角色掩码展示）
 * @param remark                  备注（≤500）
 */
public record CustomerCreateDTO(

    @NotBlank(message = "客户编码不能为空")
    @Size(max = 50, message = "客户编码长度不能超过 50")
    String customerCode,

    @NotBlank(message = "客户名称不能为空")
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
    String remark
) {
}
