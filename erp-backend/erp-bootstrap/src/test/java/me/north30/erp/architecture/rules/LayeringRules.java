package me.north30.erp.architecture.rules;

import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;

/**
 * 分层依赖规则：Controller 只做参数校验/调 Service/封装响应，不越层依赖 Mapper。
 */
public final class LayeringRules {

    private LayeringRules() {
    }

    /** Controller 不依赖 Mapper */
    public static final ArchRule CONTROLLERS_SHOULD_NOT_DEPEND_ON_MAPPERS = ArchRuleDefinition.noClasses()
        .that().resideInAPackage("..controller..")
        .should().dependOnClassesThat().resideInAPackage("..mapper..")
        .because("Controller 只做参数校验/调 Service/封装响应，禁止直接依赖 Mapper");
}
