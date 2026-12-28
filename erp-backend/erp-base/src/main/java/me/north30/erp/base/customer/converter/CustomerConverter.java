package me.north30.erp.base.customer.converter;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.math.RoundingMode;

import me.north30.erp.base.customer.dto.CustomerCreateDTO;
import me.north30.erp.base.customer.dto.CustomerUpdateDTO;
import me.north30.erp.base.customer.entity.BaseCustomer;
import me.north30.erp.base.customer.vo.CustomerCreditVO;
import me.north30.erp.base.customer.vo.CustomerDetailVO;
import me.north30.erp.base.customer.vo.CustomerMutationVO;
import me.north30.erp.base.customer.vo.CustomerStatusVO;
import me.north30.erp.base.customer.vo.CustomerVO;
import me.north30.erp.common.util.DateTimeFormatUtil;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

/**
 * 客户域对象转换器（MapStruct 编译期生成，全项目唯一转换方案）。
 * <p>与 MyBatis 的 {@code org.apache.ibatis.annotations.Mapper} 无关，勿混淆；
 * MapperScan 只扫描 {@code **.mapper} 包，不会加载本接口。</p>
 * <p>ignoreByDefault + 显式声明映射字段：目标字段未声明映射即不拷贝，杜绝静默丢字段。
 * 金额转换经 {@link #parseDecimal}/{@link #formatDecimal} 统一走 BigDecimal
 * （数据库 DECIMAL(20,6)，接口层 6 位小数字符串口径）。</p>
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CustomerConverter {

    /**
     * 新增客户 DTO → 实体。
     * <p>编码唯一守卫与创建默认值（信用额度 0/信用期限 60/状态 1-启用）由 Service 编排处理，不在此映射。</p>
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "customerCode")
    @Mapping(target = "customerName")
    @Mapping(target = "unifiedSocialCreditCode")
    @Mapping(target = "contact")
    @Mapping(target = "phone")
    @Mapping(target = "deliveryAddress")
    @Mapping(target = "settlementMethod")
    @Mapping(target = "creditLimit", source = "creditLimit", qualifiedByName = "parseDecimal")
    @Mapping(target = "creditDays")
    @Mapping(target = "region")
    @Mapping(target = "industry")
    @Mapping(target = "scale")
    @Mapping(target = "customerLevel")
    @Mapping(target = "tags")
    @Mapping(target = "deptId")
    @Mapping(target = "ownerId")
    @Mapping(target = "bankName")
    @Mapping(target = "bankAccount")
    @Mapping(target = "remark")
    BaseCustomer create(CustomerCreateDTO dto);

    /**
     * 修改客户 DTO → 部分更新实体：null 字段不覆盖库内值（选填字段 null 表示不修改）。
     * <p>客户编码不可修改（无映射字段即天然不拷贝）；携带乐观锁 version。</p>
     */
    @BeanMapping(ignoreByDefault = true, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "customerName")
    @Mapping(target = "unifiedSocialCreditCode")
    @Mapping(target = "contact")
    @Mapping(target = "phone")
    @Mapping(target = "deliveryAddress")
    @Mapping(target = "settlementMethod")
    @Mapping(target = "creditLimit", source = "creditLimit", qualifiedByName = "parseDecimal")
    @Mapping(target = "creditDays")
    @Mapping(target = "region")
    @Mapping(target = "industry")
    @Mapping(target = "scale")
    @Mapping(target = "customerLevel")
    @Mapping(target = "tags")
    @Mapping(target = "deptId")
    @Mapping(target = "ownerId")
    @Mapping(target = "bankName")
    @Mapping(target = "bankAccount")
    @Mapping(target = "remark")
    @Mapping(target = "version")
    BaseCustomer update(CustomerUpdateDTO dto);

    /**
     * 实体 → 列表项 VO。
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id")
    @Mapping(target = "customerCode")
    @Mapping(target = "customerName")
    @Mapping(target = "unifiedSocialCreditCode")
    @Mapping(target = "contact")
    @Mapping(target = "phone")
    @Mapping(target = "deliveryAddress")
    @Mapping(target = "settlementMethod")
    @Mapping(target = "creditLimit", source = "creditLimit", qualifiedByName = "formatDecimal")
    @Mapping(target = "creditDays")
    @Mapping(target = "region")
    @Mapping(target = "industry")
    @Mapping(target = "scale")
    @Mapping(target = "customerLevel")
    @Mapping(target = "tags")
    @Mapping(target = "deptId")
    @Mapping(target = "ownerId")
    @Mapping(target = "bankName")
    @Mapping(target = "bankAccount")
    @Mapping(target = "status")
    CustomerVO toVO(BaseCustomer entity);

    /**
     * 实体 → 详情 VO（全字段 + 审计时间 yyyy-MM-dd HH:mm:ss 字符串口径）。
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id")
    @Mapping(target = "customerCode")
    @Mapping(target = "customerName")
    @Mapping(target = "unifiedSocialCreditCode")
    @Mapping(target = "contact")
    @Mapping(target = "phone")
    @Mapping(target = "deliveryAddress")
    @Mapping(target = "settlementMethod")
    @Mapping(target = "creditLimit", source = "creditLimit", qualifiedByName = "formatDecimal")
    @Mapping(target = "creditDays")
    @Mapping(target = "region")
    @Mapping(target = "industry")
    @Mapping(target = "scale")
    @Mapping(target = "customerLevel")
    @Mapping(target = "tags")
    @Mapping(target = "deptId")
    @Mapping(target = "ownerId")
    @Mapping(target = "bankName")
    @Mapping(target = "bankAccount")
    @Mapping(target = "status")
    @Mapping(target = "version")
    @Mapping(target = "createBy")
    @Mapping(target = "createTime", source = "createTime", qualifiedByName = "formatTime")
    @Mapping(target = "updateBy")
    @Mapping(target = "updateTime", source = "updateTime", qualifiedByName = "formatTime")
    @Mapping(target = "remark")
    CustomerDetailVO toDetailVO(BaseCustomer entity);

    /**
     * 实体 → 新增/修改响应 VO。
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id")
    @Mapping(target = "customerCode")
    @Mapping(target = "version")
    CustomerMutationVO toMutationVO(BaseCustomer entity);

    /**
     * 实体 → 启用/停用响应 VO。
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id")
    @Mapping(target = "status")
    @Mapping(target = "version")
    CustomerStatusVO toStatusVO(BaseCustomer entity);

    /**
     * 实体 → 信用信息 VO（授信口径，CS-03 与销售信用管控用）。
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id")
    @Mapping(target = "customerCode")
    @Mapping(target = "customerName")
    @Mapping(target = "creditLimit", source = "creditLimit", qualifiedByName = "formatDecimal")
    @Mapping(target = "creditDays")
    CustomerCreditVO toCreditVO(BaseCustomer entity);

    /**
     * 金额 BigDecimal → 6 位小数字符串（null 安全，接口文档 1.7 口径）。
     */
    @Named("formatDecimal")
    default String formatDecimal(BigDecimal value) {
        return value == null ? null : value.setScale(6, RoundingMode.HALF_UP).toPlainString();
    }

    /**
     * 金额字符串 → BigDecimal（HTTP 层 @Pattern 已保证非负数字格式，null/空串直通）。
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
