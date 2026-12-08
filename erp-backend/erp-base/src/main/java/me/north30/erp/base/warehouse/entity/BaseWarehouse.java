package me.north30.erp.base.warehouse.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.north30.erp.common.mybatis.BaseEntity;

/**
 * 仓库主数据实体（base_warehouse，schema 24 号表，INV-01）。
 * <p>骨架阶段：仅字段定义，业务规则（仓库编码唯一、默认仓互斥、删除前库存引用校验）
 * 待 D3 W5 落地；id/审计字段/version/is_deleted/remark 继承自 {@link BaseEntity}。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_warehouse")
public class BaseWarehouse extends BaseEntity {

    /** 仓库编码（如 WH001，全局唯一） */
    private String warehouseCode;

    /** 仓库名称（原材料仓/半成品仓/苏州成品仓/东莞成品仓） */
    private String warehouseName;

    /** 仓库类型 1-原材料仓 2-半成品仓 3-成品仓 4-退货/隔离仓 */
    private Integer warehouseType;

    /** 所属组织（sys_dept.id，E-01） */
    private Long deptId;

    /** 仓库地址 */
    private String address;

    /** 仓管员 */
    private String keeper;

    /** 是否默认仓 0-否 1-是 */
    private Integer isDefault;

    /** 状态 0-停用 1-启用 */
    private Integer status;
}
