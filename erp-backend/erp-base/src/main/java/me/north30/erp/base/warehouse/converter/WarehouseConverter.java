package me.north30.erp.base.warehouse.converter;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import me.north30.erp.base.warehouse.dto.LocationCreateDTO;
import me.north30.erp.base.warehouse.dto.LocationUpdateDTO;
import me.north30.erp.base.warehouse.dto.WarehouseCreateDTO;
import me.north30.erp.base.warehouse.dto.WarehouseUpdateDTO;
import me.north30.erp.base.warehouse.entity.BaseLocation;
import me.north30.erp.base.warehouse.entity.BaseWarehouse;
import me.north30.erp.base.warehouse.vo.LocationMutationVO;
import me.north30.erp.base.warehouse.vo.LocationVO;
import me.north30.erp.base.warehouse.vo.WarehouseMutationVO;
import me.north30.erp.base.warehouse.vo.WarehouseVO;
import me.north30.erp.common.util.DateTimeFormatUtil;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

/**
 * 仓库/库位域对象转换器（MapStruct 编译期生成，全项目唯一转换方案）。
 * <p>与 MyBatis 的 {@code org.apache.ibatis.annotations.Mapper} 无关，勿混淆；
 * MapperScan 只扫描 {@code **.mapper} 包，不会加载本接口。</p>
 * <p>ignoreByDefault + 显式声明映射字段：目标字段未声明映射即不拷贝，杜绝静默丢字段。
 * 库位容量转换经 {@link #parseDecimal}/{@link #formatDecimal} 统一走 BigDecimal
 * （数据库 DECIMAL(20,6)，接口层 6 位小数字符串口径）。</p>
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface WarehouseConverter {

    /**
     * 新增仓库 DTO → 实体。
     * <p>创建默认值（isDefault 缺省 0、status 缺省 1-启用）由 Service 编排处理，不在此映射。</p>
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "warehouseCode")
    @Mapping(target = "warehouseName")
    @Mapping(target = "warehouseType")
    @Mapping(target = "deptId")
    @Mapping(target = "address")
    @Mapping(target = "keeper")
    @Mapping(target = "isDefault")
    BaseWarehouse create(WarehouseCreateDTO dto);

    /**
     * 修改仓库 DTO → 部分更新实体：null 字段不覆盖库内值（选填字段 null 表示不修改）。
     * <p>仓库编码不可修改（无映射字段即天然不拷贝）；携带乐观锁 version。</p>
     */
    @BeanMapping(ignoreByDefault = true, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "warehouseName")
    @Mapping(target = "warehouseType")
    @Mapping(target = "deptId")
    @Mapping(target = "address")
    @Mapping(target = "keeper")
    @Mapping(target = "isDefault")
    @Mapping(target = "version")
    BaseWarehouse update(WarehouseUpdateDTO dto);

    /**
     * 仓库实体 → 列表项 VO。
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id")
    @Mapping(target = "warehouseCode")
    @Mapping(target = "warehouseName")
    @Mapping(target = "warehouseType")
    @Mapping(target = "deptId")
    @Mapping(target = "address")
    @Mapping(target = "keeper")
    @Mapping(target = "isDefault")
    @Mapping(target = "status")
    WarehouseVO toVO(BaseWarehouse entity);

    /**
     * 仓库实体列表 → VO 列表。
     *
     * @param entities 仓库实体列表
     * @return VO 列表
     */
    default List<WarehouseVO> toVOs(List<BaseWarehouse> entities) {
        return entities.stream().map(this::toVO).toList();
    }

    /**
     * 仓库实体 → 新增/修改响应 VO。
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id")
    @Mapping(target = "warehouseCode")
    @Mapping(target = "version")
    WarehouseMutationVO toMutationVO(BaseWarehouse entity);

    /**
     * 新增库位 DTO → 实体（capacity 字符串解析为 BigDecimal）。
     * <p>创建默认值（isDefault 缺省 0、status 缺省 1-启用）由 Service 编排处理，不在此映射。</p>
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "locationCode")
    @Mapping(target = "locationName")
    @Mapping(target = "warehouseId")
    @Mapping(target = "area")
    @Mapping(target = "capacity", source = "capacity", qualifiedByName = "parseDecimal")
    @Mapping(target = "isDefault")
    BaseLocation createLocation(LocationCreateDTO dto);

    /**
     * 修改库位 DTO → 部分更新实体：null 字段不覆盖库内值（选填字段 null 表示不修改）。
     * <p>库位编码不可修改（无映射字段即天然不拷贝）；携带乐观锁 version。</p>
     */
    @BeanMapping(ignoreByDefault = true, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "locationName")
    @Mapping(target = "warehouseId")
    @Mapping(target = "area")
    @Mapping(target = "capacity", source = "capacity", qualifiedByName = "parseDecimal")
    @Mapping(target = "isDefault")
    @Mapping(target = "version")
    BaseLocation updateLocation(LocationUpdateDTO dto);

    /**
     * 库位实体 → 列表项 VO（capacity 格式化为 6 位小数字符串）。
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id")
    @Mapping(target = "locationCode")
    @Mapping(target = "locationName")
    @Mapping(target = "warehouseId")
    @Mapping(target = "area")
    @Mapping(target = "capacity", source = "entity.capacity", qualifiedByName = "formatDecimal")
    @Mapping(target = "isDefault")
    @Mapping(target = "status")
    LocationVO toLocationVO(BaseLocation entity);

    /**
     * 库位实体列表 → VO 列表。
     *
     * @param entities 库位实体列表
     * @return VO 列表
     */
    default List<LocationVO> toLocationVOs(List<BaseLocation> entities) {
        return entities.stream().map(this::toLocationVO).toList();
    }

    /**
     * 库位实体 → 新增/修改响应 VO。
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id")
    @Mapping(target = "locationCode")
    @Mapping(target = "warehouseId")
    @Mapping(target = "version")
    LocationMutationVO toLocationMutationVO(BaseLocation entity);

    /**
     * 库位容量 BigDecimal → 6 位小数字符串（null 安全，接口文档 1.7 口径）。
     */
    @Named("formatDecimal")
    default String formatDecimal(BigDecimal value) {
        return value == null ? null : value.setScale(6, RoundingMode.HALF_UP).toPlainString();
    }

    /**
     * 库位容量字符串 → BigDecimal（HTTP 层 @Pattern 已保证非负数字格式，null/空串直通）。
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
