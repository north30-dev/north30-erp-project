package me.north30.erp.base.bom.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.north30.erp.common.mybatis.BaseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * BOM 明细实体（base_bom_item，schema 21 号表）。
 * <p>同一 BOM 内同一子件唯一；子件标准用量按 1 个父件折算。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_bom_item")
public class BaseBomItem extends BaseEntity {

    /** 替代规则：1-完全替代（1:1） */
    public static final int REPLACE_RULE_FULL = 1;

    /** 替代规则：2-部分替代（按比例） */
    public static final int REPLACE_RULE_RATIO = 2;

    /** 所属 BOM 头（base_bom.id） */
    private Long bomId;

    /** 子件物料 ID（base_material.id，须为启用状态） */
    private Long childMaterialId;

    /** 子件标准用量（按 1 个父件折算，DECIMAL(20,6)，>0） */
    private BigDecimal childQty;

    /** 损耗率（%，DECIMAL(5,2)，0~100） */
    private BigDecimal lossRate;

    /** 报废率（%，DECIMAL(5,2)，0~100） */
    private BigDecimal scrapRate;

    /** 工序/行序 */
    private Integer seqNo;

    /** 是否替代料 */
    private Boolean isAlternative;

    /** 替代优先级（1 最高，is_alternative=true 时有效） */
    private Integer alternativePriority;

    /** 替代规则 1-完全替代(1:1) 2-部分替代(按比例) */
    private Integer replaceRule;

    /** 替代比例（DECIMAL(20,6)，部分替代时有效） */
    private BigDecimal replaceRatio;

    /** 替代关系生效日期（DATE） */
    private LocalDate effectiveDate;
}
