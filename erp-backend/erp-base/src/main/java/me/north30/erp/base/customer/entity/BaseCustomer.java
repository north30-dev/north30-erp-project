package me.north30.erp.base.customer.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.north30.erp.common.mybatis.BaseEntity;

import java.math.BigDecimal;

/**
 * 客户主数据实体（base_customer，schema 22 号表，CS-01/CS-03）。
 * <p>骨架期仅承载字段映射，状态机与编码唯一守卫由
 * {@code me.north30.erp.base.customer.service.CustomerDomainService} 落地；
 * 金额字段为 DECIMAL(20,6) 语义，统一 {@link BigDecimal}。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_customer")
public class BaseCustomer extends BaseEntity {

    /** 客户编码（CUS + 4 位流水，如 CUS0001） */
    private String customerCode;

    /** 客户名称（工商全称） */
    private String customerName;

    /** 统一社会信用代码（18 位，GB 32100 校验） */
    private String unifiedSocialCreditCode;

    /** 主联系人 */
    private String contact;

    /** 联系电话 */
    private String phone;

    /** 默认收货地址（多地址记入 remark） */
    private String deliveryAddress;

    /** 结算方式（款到发货/月结30天/月结60天/月结90天） */
    private String settlementMethod;

    /** 信用额度（DECIMAL(20,6)，≥0） */
    private BigDecimal creditLimit;

    /** 信用期限（天） */
    private Integer creditDays;

    /** 地区维度（华东/华南/华北，CS-03） */
    private String region;

    /** 行业维度（CS-03） */
    private String industry;

    /** 规模维度（CS-03） */
    private String scale;

    /** 客户等级（战略/重点/普通，CS-03 与 SAL-07 价格策略） */
    private String customerLevel;

    /** 多维分类标签集合（逗号分隔，CS-03） */
    private String tags;

    /** 归属销售分公司（sys_dept.id，数据权限） */
    private Long deptId;

    /** 客户负责人/业务员（sys_user.id，数据权限 SALES_ORDER.CUSTOMER_OWNER） */
    private Long ownerId;

    /** 开户行（脱敏展示） */
    private String bankName;

    /** 银行账号（非财务角色掩码展示 6222****1234） */
    private String bankAccount;

    /** 状态 0-停用 1-启用 */
    private Integer status;
}
