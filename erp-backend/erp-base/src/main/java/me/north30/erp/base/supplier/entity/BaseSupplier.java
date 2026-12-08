package me.north30.erp.base.supplier.entity;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.north30.erp.common.mybatis.BaseEntity;

/**
 * 供应商主数据实体（base_supplier，schema 23 号表，CS-02/CS-03、PUR-08）。
 * <p>骨架：仅承载表字段映射；状态流转/编码唯一等充血校验待 D3 W5 业务实现落地。
 * id/审计字段（create_by/create_time/update_by/update_time）/version/is_deleted/remark
 * 已由 {@link BaseEntity} 承载，勿重复定义；绩效总分 latest_score 为 DECIMAL(5,2)，统一 {@link BigDecimal}。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_supplier")
public class BaseSupplier extends BaseEntity {

    /** 供应商编码（SUP + 4 位流水，如 SUP0001，全局唯一，不可修改） */
    private String supplierCode;

    /** 供应商名称（工商全称） */
    private String supplierName;

    /** 统一社会信用代码（18 位） */
    private String unifiedSocialCreditCode;

    /** 主联系人 */
    private String contact;

    /** 联系电话 */
    private String phone;

    /** 供货品类（物料分类编码集合，逗号分隔，CS-02/SC-03） */
    private String supplyCategory;

    /** 结算方式 */
    private String settlementMethod;

    /** 付款条件（如月结 30 天） */
    private String paymentTerms;

    /** 开户行 */
    private String bankName;

    /** 银行账号（非财务角色掩码展示） */
    private String bankAccount;

    /** 评级 A/B/C（PUR-08，缺省 C） */
    private String rating;

    /** 供应商交货提前期（天，缺省 15） */
    private Integer leadTime;

    /** 最近月度绩效总分（PUR-08，DECIMAL(5,2)，下单展示排序） */
    private BigDecimal latestScore;

    /** 状态 0-停用 1-启用 */
    private Integer status;
}
