package me.north30.erp.base.supplier.converter;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.math.RoundingMode;

import me.north30.erp.base.supplier.dto.SupplierCreateDTO;
import me.north30.erp.base.supplier.dto.SupplierUpdateDTO;
import me.north30.erp.base.supplier.entity.BaseSupplier;
import me.north30.erp.base.supplier.vo.SupplierDetailVO;
import me.north30.erp.base.supplier.vo.SupplierMutationVO;
import me.north30.erp.base.supplier.vo.SupplierPerformanceVO;
import me.north30.erp.base.supplier.vo.SupplierStatusVO;
import me.north30.erp.base.supplier.vo.SupplierVO;
import me.north30.erp.common.util.DateTimeFormatUtil;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

/**
 * 供应商域对象转换器（MapStruct 编译期生成，全项目唯一转换方案）。
 * <p>与 MyBatis 的 {@code org.apache.ibatis.annotations.Mapper} 无关，勿混淆；
 * MapperScan 只扫描 {@code **.mapper} 包，不会加载本接口。</p>
 * <p>ignoreByDefault + 显式声明映射字段：目标字段未声明映射即不拷贝，杜绝静默丢字段。
 * 绩效总分转换经 {@link #parseDecimal}/{@link #formatDecimal} 统一走 BigDecimal
 * （数据库 DECIMAL(5,2)，接口层 6 位小数字符串口径）。</p>
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface SupplierConverter {

    /**
     * 新增供应商 DTO → 实体。
     * <p>创建缺省值（评级 C、提前期 15、绩效总分 0、状态 1-启用）由 Service 编排处理，不在此映射。</p>
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "supplierCode")
    @Mapping(target = "supplierName")
    @Mapping(target = "unifiedSocialCreditCode")
    @Mapping(target = "contact")
    @Mapping(target = "phone")
    @Mapping(target = "supplyCategory")
    @Mapping(target = "settlementMethod")
    @Mapping(target = "paymentTerms")
    @Mapping(target = "bankName")
    @Mapping(target = "bankAccount")
    @Mapping(target = "rating")
    @Mapping(target = "leadTime")
    @Mapping(target = "latestScore", source = "latestScore", qualifiedByName = "parseDecimal")
    @Mapping(target = "remark")
    BaseSupplier create(SupplierCreateDTO dto);

    /**
     * 修改供应商 DTO → 部分更新实体：null 字段不覆盖库内值（选填字段 null 表示不修改）。
     * <p>供应商编码不可修改（无映射字段即天然不拷贝）；携带乐观锁 version。</p>
     */
    @BeanMapping(ignoreByDefault = true, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "supplierName")
    @Mapping(target = "unifiedSocialCreditCode")
    @Mapping(target = "contact")
    @Mapping(target = "phone")
    @Mapping(target = "supplyCategory")
    @Mapping(target = "settlementMethod")
    @Mapping(target = "paymentTerms")
    @Mapping(target = "bankName")
    @Mapping(target = "bankAccount")
    @Mapping(target = "rating")
    @Mapping(target = "leadTime")
    @Mapping(target = "latestScore", source = "latestScore", qualifiedByName = "parseDecimal")
    @Mapping(target = "remark")
    @Mapping(target = "version")
    BaseSupplier update(SupplierUpdateDTO dto);

    /**
     * 实体 → 列表项 VO（不含开户行/银行账号等财务敏感字段）。
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id")
    @Mapping(target = "supplierCode")
    @Mapping(target = "supplierName")
    @Mapping(target = "unifiedSocialCreditCode")
    @Mapping(target = "contact")
    @Mapping(target = "phone")
    @Mapping(target = "supplyCategory")
    @Mapping(target = "settlementMethod")
    @Mapping(target = "paymentTerms")
    @Mapping(target = "rating")
    @Mapping(target = "leadTime")
    @Mapping(target = "latestScore", source = "entity.latestScore", qualifiedByName = "formatDecimal")
    @Mapping(target = "status")
    SupplierVO toVO(BaseSupplier entity);

    /**
     * 实体 → 详情 VO（银行账号掩码由 Service 按角色处理后传入，本映射透传库内值）。
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id")
    @Mapping(target = "supplierCode")
    @Mapping(target = "supplierName")
    @Mapping(target = "unifiedSocialCreditCode")
    @Mapping(target = "contact")
    @Mapping(target = "phone")
    @Mapping(target = "supplyCategory")
    @Mapping(target = "settlementMethod")
    @Mapping(target = "paymentTerms")
    @Mapping(target = "bankName")
    @Mapping(target = "bankAccount")
    @Mapping(target = "rating")
    @Mapping(target = "leadTime")
    @Mapping(target = "latestScore", source = "entity.latestScore", qualifiedByName = "formatDecimal")
    @Mapping(target = "status")
    @Mapping(target = "version")
    @Mapping(target = "createBy")
    @Mapping(target = "createTime", source = "entity.createTime", qualifiedByName = "formatTime")
    @Mapping(target = "updateBy")
    @Mapping(target = "updateTime", source = "entity.updateTime", qualifiedByName = "formatTime")
    @Mapping(target = "remark")
    SupplierDetailVO toDetailVO(BaseSupplier entity);

    /**
     * 实体 → 新增/修改响应 VO（version 为写库后最新版本）。
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id")
    @Mapping(target = "supplierCode")
    @Mapping(target = "version")
    SupplierMutationVO toMutationVO(BaseSupplier entity);

    /**
     * 实体 → 启用/停用响应 VO（version 为写库后最新版本）。
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id")
    @Mapping(target = "status")
    @Mapping(target = "version")
    SupplierStatusVO toStatusVO(BaseSupplier entity);

    /**
     * 实体 → 绩效视图 VO（D5 采购域 PUR-08 预留）。
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id")
    @Mapping(target = "supplierCode")
    @Mapping(target = "supplierName")
    @Mapping(target = "rating")
    @Mapping(target = "leadTime")
    @Mapping(target = "latestScore", source = "entity.latestScore", qualifiedByName = "formatDecimal")
    SupplierPerformanceVO toPerformanceVO(BaseSupplier entity);

    /**
     * 金额/分数 BigDecimal → 6 位小数字符串（null 安全，接口文档 1.7 口径）。
     */
    @Named("formatDecimal")
    default String formatDecimal(BigDecimal value) {
        return value == null ? null : value.setScale(6, RoundingMode.HALF_UP).toPlainString();
    }

    /**
     * 金额/分数字符串 → BigDecimal（HTTP 层 @Pattern 已保证非负数字格式，null/空串直通）。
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
