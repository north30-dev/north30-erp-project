package me.north30.erp.base.supplier.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 修改供应商请求 DTO（部分更新语义 + 乐观锁）。
 * <p>供应商编码不可修改（无对应入参字段）；选填字段 null 表示不修改；
 * version 不一致返回 HTTP 409/10601。</p>
 *
 * @param supplierName            供应商名称（≤200，null 表示不修改）
 * @param unifiedSocialCreditCode 统一社会信用代码（≤18 位，null 表示不修改）
 * @param contact                 主联系人（≤50，null 表示不修改）
 * @param phone                   联系电话（≤30，null 表示不修改）
 * @param supplyCategory          供货品类（≤500，null 表示不修改）
 * @param settlementMethod        结算方式（≤50，null 表示不修改）
 * @param paymentTerms            付款条件（≤100，null 表示不修改）
 * @param bankName                开户行（≤100，null 表示不修改）
 * @param bankAccount             银行账号（≤50，null 表示不修改）
 * @param rating                  评级 A/B/C（null 表示不修改）
 * @param leadTime                供应商交货提前期（天，≥0，null 表示不修改）
 * @param latestScore             最近月度绩效总分（非负数字字符串，null 表示不修改）
 * @param remark                  备注（≤500，null 表示不修改）
 * @param version                 乐观锁版本号（必填，与 base_supplier.version 一致）
 */
public record SupplierUpdateDTO(

    @Size(max = 200, message = "供应商名称长度不能超过 200")
    String supplierName,

    @Size(max = 18, message = "统一社会信用代码长度不能超过 18")
    String unifiedSocialCreditCode,

    @Size(max = 50, message = "主联系人长度不能超过 50")
    String contact,

    @Size(max = 30, message = "联系电话长度不能超过 30")
    String phone,

    @Size(max = 500, message = "供货品类长度不能超过 500")
    String supplyCategory,

    @Size(max = 50, message = "结算方式长度不能超过 50")
    String settlementMethod,

    @Size(max = 100, message = "付款条件长度不能超过 100")
    String paymentTerms,

    @Size(max = 100, message = "开户行长度不能超过 100")
    String bankName,

    @Size(max = 50, message = "银行账号长度不能超过 50")
    String bankAccount,

    @Pattern(regexp = "^[ABC]$", message = "评级取值仅支持 A/B/C")
    String rating,

    @Min(value = 0, message = "交货提前期不能小于 0")
    Integer leadTime,

    @Pattern(regexp = "^\\d{1,14}(\\.\\d{1,6})?$", message = "最近月度绩效总分须为非负数字（最多 6 位小数）")
    String latestScore,

    @Size(max = 500, message = "备注长度不能超过 500")
    String remark,

    @NotNull(message = "乐观锁版本号不能为空")
    Integer version
) {
}
