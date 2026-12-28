package me.north30.erp.architecture.rules;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;

import me.north30.erp.common.mybatis.BaseEntity;

/**
 * 持久层约定规则：Entity 继承 BaseEntity，MyBatis-Plus Wrapper 仅允许出现在 Mapper。
 */
public final class PersistenceRules {

    private PersistenceRules() {
    }

    /** 带 @TableName 的实体必须继承 BaseEntity */
    public static final ArchRule ENTITIES_SHOULD_EXTEND_BASE_ENTITY = ArchRuleDefinition.classes()
        .that().resideInAPackage("..entity..")
        .and().areAnnotatedWith(TableName.class)
        .should().beAssignableTo(BaseEntity.class)
        .because("实体继承 BaseEntity 复用审计字段，禁止重复定义");

    /** Wrapper 仅允许在 Mapper 中使用 */
    public static final ArchRule WRAPPERS_SHOULD_ONLY_BE_USED_IN_MAPPERS = ArchRuleDefinition.noClasses()
        .that().resideOutsideOfPackage("..mapper..")
        .should().dependOnClassesThat().resideInAPackage("com.baomidou.mybatisplus.core.conditions..")
        .because("带 Wrapper 的取数逻辑一律收进对应 Mapper 的 default 方法，Service/Strategy/Controller 禁止构造 Wrapper");
}
