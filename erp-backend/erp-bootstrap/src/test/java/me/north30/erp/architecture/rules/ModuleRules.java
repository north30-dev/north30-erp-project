package me.north30.erp.architecture.rules;

import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;

/**
 * 模块依赖规则：common / system / base / business 模块边界与跨模块 Mapper 访问约束。
 */
public final class ModuleRules {

    private ModuleRules() {
    }

    /** erp-common 不依赖任何业务模块或启动模块 */
    public static final ArchRule COMMON_SHOULD_NOT_DEPEND_ON_BUSINESS_MODULES = ArchRuleDefinition.noClasses()
        .that().resideInAPackage("me.north30.erp.common..")
        .should().dependOnClassesThat()
        .resideInAnyPackage("me.north30.erp.system..", "me.north30.erp.base..",
            "me.north30.erp.business..", "me.north30.erp.config..")
        .because("erp-common 不得依赖任何业务模块或启动模块");

    /** system/base 不依赖 business */
    public static final ArchRule SYSTEM_AND_BASE_SHOULD_NOT_DEPEND_ON_BUSINESS = ArchRuleDefinition.noClasses()
        .that().resideInAnyPackage("me.north30.erp.system..", "me.north30.erp.base..")
        .should().dependOnClassesThat().resideInAPackage("me.north30.erp.business..")
        .because("system/base 仅依赖 common，不得依赖 business");

    /** system 不依赖 base */
    public static final ArchRule SYSTEM_SHOULD_NOT_DEPEND_ON_BASE = ArchRuleDefinition.noClasses()
        .that().resideInAPackage("me.north30.erp.system..")
        .should().dependOnClassesThat().resideInAPackage("me.north30.erp.base..")
        .because("system 与 base 平级，仅依赖 common，不得互依");

    /** base 不依赖 system */
    public static final ArchRule BASE_SHOULD_NOT_DEPEND_ON_SYSTEM = ArchRuleDefinition.noClasses()
        .that().resideInAPackage("me.north30.erp.base..")
        .should().dependOnClassesThat().resideInAPackage("me.north30.erp.system..")
        .because("system 与 base 平级，仅依赖 common，不得互依");

    /** system 不直接依赖其他模块 Mapper */
    public static final ArchRule SYSTEM_SHOULD_NOT_ACCESS_OTHER_MODULE_MAPPERS = ArchRuleDefinition.noClasses()
        .that().resideInAPackage("me.north30.erp.system..")
        .should().dependOnClassesThat()
        .resideInAnyPackage("me.north30.erp.base..mapper..", "me.north30.erp.business..mapper..")
        .because("跨模块禁止直接调用 Mapper，必须通过目标域 Service 最小接口");

    /** base 不直接依赖其他模块 Mapper */
    public static final ArchRule BASE_SHOULD_NOT_ACCESS_OTHER_MODULE_MAPPERS = ArchRuleDefinition.noClasses()
        .that().resideInAPackage("me.north30.erp.base..")
        .should().dependOnClassesThat()
        .resideInAnyPackage("me.north30.erp.system..mapper..", "me.north30.erp.business..mapper..")
        .because("跨模块禁止直接调用 Mapper，必须通过目标域 Service 最小接口");

    /** business 不直接依赖其他模块 Mapper */
    public static final ArchRule BUSINESS_SHOULD_NOT_ACCESS_OTHER_MODULE_MAPPERS = ArchRuleDefinition.noClasses()
        .that().resideInAPackage("me.north30.erp.business..")
        .should().dependOnClassesThat()
        .resideInAnyPackage("me.north30.erp.system..mapper..", "me.north30.erp.base..mapper..")
        .because("跨模块禁止直接调用 Mapper，必须通过目标域 Service 最小接口");
}
