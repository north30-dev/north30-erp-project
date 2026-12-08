package me.north30.erp.base.warehouse.entity;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.north30.erp.common.mybatis.BaseEntity;

/**
 * 库位主数据实体（base_location，schema 25 号表，INV-01）。
 * <p>骨架阶段：仅字段定义，业务规则（库位编码仓库内唯一 warehouse_id + location_code、
 * 删除前库存引用校验）待 D3 W5 落地；id/审计字段/version/is_deleted/remark 继承自 {@link BaseEntity}。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_location")
public class BaseLocation extends BaseEntity {

    /** 库位编码（仓库内唯一，如 YL-A-01） */
    private String locationCode;

    /** 库位名称 */
    private String locationName;

    /** 所属仓库（base_warehouse.id） */
    private Long warehouseId;

    /** 库区（如电子料区/结构件区） */
    private String area;

    /** 库位容量标记（DECIMAL(20,6)） */
    private BigDecimal capacity;

    /** 是否仓库默认库位 0-否 1-是 */
    private Integer isDefault;

    /** 状态 0-停用 1-启用 */
    private Integer status;
}
