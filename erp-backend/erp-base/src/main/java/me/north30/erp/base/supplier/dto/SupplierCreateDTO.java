package me.north30.erp.base.supplier.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 新增供应商请求 DTO。
 * <p>编码唯一性守卫（11250 号段占位）与创建缺省值填充（评级缺省 C、提前期缺省 15、
 * 绩效总分缺省 0、状态缺省 1-启用）由服务层落地；
 * 绩效总分为 DECIMAL(5,2)，以字符串传输（接口层 6 位小数口径，接口文档 1.7）。</p>
 *
 * @param supplierCode            供应商编码（必填，≤50，SUP + 4 位流水，全局唯一且不可修改）
 * @param supplierName            供应商名称（必填，≤200，工商全称）
 * @param unifiedSocialCreditCode 统一社会信用代码（≤18 位）
 * @param contact                 主联系人（≤50）
 * @param phone                   联系电话（≤30）
 * @param supplyCategory          供货品类（≤500，物料分类编码集合，逗号分隔，CS-02/SC-03）
 * @param settlementMethod        结算方式（≤50）
 * @param paymentTerms            付款条件（≤100，如月结 30 天）
 * @param bankName                开户行（≤100）
 * @param bankAccount             银行账号（≤50，非财务角色掩码展示）
 * @param rating                  评级 A/B/C（缺省 C）
 * @param leadTime                供应商交货提前期（天，≥0，缺省 15）
 * @param latestScore             最近月度绩效总分（0-999.99，非负数字字符串，缺省 0）
 * @param remark                  备注（≤500）
 */
public record SupplierCreateDTO(

    @NotBlank(message = "供应商编码不能为空")
    @Size(max = 50, message = "供应商编码长度不能超过 50")
    String supplierCode,

    @NotBlank(message = "供应商名称不能为空")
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
    String remark
) {
}
