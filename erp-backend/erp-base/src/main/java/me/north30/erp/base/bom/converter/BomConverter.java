package me.north30.erp.base.bom.converter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

import me.north30.erp.base.bom.dto.BomCreateDTO;
import me.north30.erp.base.bom.dto.BomUpdateDTO;
import me.north30.erp.base.bom.entity.BaseBom;
import me.north30.erp.base.bom.entity.BaseBomItem;
import me.north30.erp.base.bom.vo.BomDetailVO;
import me.north30.erp.base.bom.vo.BomItemVO;
import me.north30.erp.base.bom.vo.BomVO;
import me.north30.erp.common.util.DateTimeFormatUtil;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

/**
 * BOM 域对象转换器（MapStruct 编译期生成，全项目唯一转换方案）。
 * <p>与 MyBatis 的 {@code org.apache.ibatis.annotations.Mapper} 无关，勿混淆；
 * MapperScan 只扫描 {@code **.mapper} 包，不会加载本接口。</p>
 * <p>ignoreByDefault + 显式声明映射字段：目标字段未声明映射即不拷贝，杜绝静默丢字段。
 * 数量/比率转换经 {@link #parseDecimal}/{@link #formatDecimal} 统一走 BigDecimal
 * （数据库 DECIMAL(20,6)，接口层 6 位小数字符串口径）；日期（DATE）字段 String ↔ LocalDate
 * 走 MapStruct 内置转换，时间（TIMESTAMP）字段经 {@link #formatTime}。</p>
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface BomConverter {

    /**
     * 新增 BOM DTO → 头实体。
     * <p>BOM 编号（服务端生成）、层级/状态等创建默认值由 Service 编排处理，不在此映射；
     * items 明细落库由 Service 逐行转换处理。</p>
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "parentMaterialId")
    @Mapping(target = "bomVersion")
    @Mapping(target = "quantity", source = "quantity", qualifiedByName = "parseDecimal")
    @Mapping(target = "remark")
    BaseBom create(BomCreateDTO dto);

    /**
     * 修改 BOM DTO → 部分更新头实体：null 字段不覆盖库内值（quantity/remark 选填，null 表示不修改）。
     * <p>items 明细全量替换、乐观锁 version 携带于返回实体供 Service 使用。</p>
     */
    @BeanMapping(ignoreByDefault = true, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "quantity", source = "quantity", qualifiedByName = "parseDecimal")
    @Mapping(target = "remark")
    @Mapping(target = "version")
    BaseBom update(BomUpdateDTO dto);

    /**
     * BOM 头实体 → 列表项 VO（父件编码/名称等展示字段由 Service 经物料域批量接口回填，避免 N+1）。
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id")
    @Mapping(target = "bomCode")
    @Mapping(target = "parentMaterialId")
    @Mapping(target = "bomVersion")
    @Mapping(target = "quantity", source = "entity.quantity", qualifiedByName = "formatDecimal")
    @Mapping(target = "bomLevel")
    @Mapping(target = "status")
    @Mapping(target = "effectiveDate")
    @Mapping(target = "expiryDate")
    @Mapping(target = "approveBy")
    @Mapping(target = "approveTime", source = "entity.approveTime", qualifiedByName = "formatTime")
    @Mapping(target = "remark")
    BomVO toVO(BaseBom entity);

    /**
     * BOM 头实体列表 → VO 列表。
     *
     * @param entities BOM 头实体列表
     * @return 列表项 VO 列表
     */
    default List<BomVO> toVOs(List<BaseBom> entities) {
        return entities.stream().map(this::toVO).toList();
    }

    /**
     * BOM 头实体 + 明细 VO 集合 → 详情 VO（items 由 Service 先经 {@link #toItemVOs} 装配后传入）。
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id")
    @Mapping(target = "bomCode")
    @Mapping(target = "parentMaterialId")
    @Mapping(target = "bomVersion")
    @Mapping(target = "quantity", source = "entity.quantity", qualifiedByName = "formatDecimal")
    @Mapping(target = "bomLevel")
    @Mapping(target = "status")
    @Mapping(target = "effectiveDate")
    @Mapping(target = "expiryDate")
    @Mapping(target = "approveBy")
    @Mapping(target = "approveTime", source = "entity.approveTime", qualifiedByName = "formatTime")
    @Mapping(target = "version")
    @Mapping(target = "createBy")
    @Mapping(target = "createTime", source = "entity.createTime", qualifiedByName = "formatTime")
    @Mapping(target = "updateBy")
    @Mapping(target = "updateTime", source = "entity.updateTime", qualifiedByName = "formatTime")
    @Mapping(target = "remark")
    @Mapping(target = "items", source = "items")
    BomDetailVO toDetailVO(BaseBom entity, List<BomItemVO> items);

    /**
     * BOM 明细实体 → 明细项 VO。
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id")
    @Mapping(target = "bomId")
    @Mapping(target = "childMaterialId")
    @Mapping(target = "childQty", source = "entity.childQty", qualifiedByName = "formatDecimal")
    @Mapping(target = "lossRate", source = "entity.lossRate", qualifiedByName = "formatDecimal")
    @Mapping(target = "scrapRate", source = "entity.scrapRate", qualifiedByName = "formatDecimal")
    @Mapping(target = "seqNo")
    @Mapping(target = "isAlternative")
    @Mapping(target = "alternativePriority")
    @Mapping(target = "replaceRule")
    @Mapping(target = "replaceRatio", source = "entity.replaceRatio", qualifiedByName = "formatDecimal")
    @Mapping(target = "effectiveDate")
    @Mapping(target = "remark")
    BomItemVO toItemVO(BaseBomItem entity);

    /**
     * BOM 明细实体列表 → VO 列表。
     *
     * @param entities 明细实体列表
     * @return 明细项 VO 列表
     */
    default List<BomItemVO> toItemVOs(List<BaseBomItem> entities) {
        return entities.stream().map(this::toItemVO).toList();
    }

    /**
     * 数量/比率 BigDecimal → 6 位小数字符串（null 安全，接口文档 1.7 口径）。
     */
    @Named("formatDecimal")
    default String formatDecimal(BigDecimal value) {
        return value == null ? null : value.setScale(6, RoundingMode.HALF_UP).toPlainString();
    }

    /**
     * 数量/比率字符串 → BigDecimal（HTTP 层 @Pattern 已保证非负数字格式，null/空串直通）。
     */
    @Named("parseDecimal")
    default BigDecimal parseDecimal(String value) {
        return value == null || value.isBlank() ? null : new BigDecimal(value);
    }

    /**
     * 时间 → "yyyy-MM-dd HH:mm:ss" 字符串（委托 DateTimeFormatUtil，null 安全）。
     */
    @Named("formatTime")
    default String formatTime(LocalDateTime time) {
        return DateTimeFormatUtil.format(time);
    }
}
