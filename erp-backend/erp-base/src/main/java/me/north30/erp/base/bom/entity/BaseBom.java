package me.north30.erp.base.bom.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.north30.erp.common.mybatis.BaseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * BOM 主表实体（base_bom，schema 20 号表）。
 * <p>同一父件同一时刻仅允许一个生效版本（status=2），仅生效版本参与 MRP 运算与工单锁版；
 * 业务版本号 bom_version（V1.0/V1.1/V2.0）与父类乐观锁 version 语义互不相关。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_bom")
public class BaseBom extends BaseEntity {

    /** 状态：0-草稿（可修改/可删除/可提交审核） */
    public static final int STATUS_DRAFT = 0;

    /** 状态：1-审核（审核流程中） */
    public static final int STATUS_AUDITING = 1;

    /** 状态：2-生效（同父件唯一，参与 MRP 与工单锁版） */
    public static final int STATUS_ACTIVE = 2;

    /** 状态：3-历史（被新生效版本取代） */
    public static final int STATUS_HISTORY = 3;

    /** BOM 编号（BM+父件编码去连字符+2位版本序号，如 BM010300012801，服务端生成） */
    private String bomCode;

    /** 父件物料 ID（base_material.id，material_type 须为 2-半成品/3-成品） */
    private Long parentMaterialId;

    /** BOM 版本号（V1.0 / V1.1 / V2.0；避免与全局乐观锁 version 冲突） */
    private String bomVersion;

    /** 父件基准数量（DECIMAL(20,6)，通常为 1） */
    private BigDecimal quantity;

    /** BOM 层级（自顶层成品算起，最大 10 层） */
    private Integer bomLevel;

    /** 状态 0-草稿 1-审核 2-生效 3-历史（仅生效版本参与 MRP 与工单锁版） */
    private Integer status;

    /** 生效日期（DATE） */
    private LocalDate effectiveDate;

    /** 失效日期（DATE） */
    private LocalDate expiryDate;

    /** 审核人 */
    private String approveBy;

    /** 审核时间（TIMESTAMP） */
    private LocalDateTime approveTime;
}
