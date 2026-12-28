package me.north30.erp.architecture.rules;

import java.util.Set;

import org.springframework.web.bind.annotation.RestController;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;

import me.north30.erp.common.mybatis.BaseEntity;

/**
 * API 契约规则：DTO/VO 类型与 Controller 入参出参约束。
 */
public final class ApiRules {

    private ApiRules() {
    }

    /** 顶层 DTO/VO 必须是 record */
    public static final ArchRule DTOS_AND_VOS_SHOULD_BE_RECORDS = ArchRuleDefinition.classes()
        .that().resideInAnyPackage("..dto..", "..vo..")
        .and().areTopLevelClasses()
        .should().beRecords()
        .because("DTO/VO 一律使用 record");

    /** Controller 公共方法签名不得使用 Entity（含泛型参数） */
    public static final ArchRule CONTROLLERS_SHOULD_NOT_EXPOSE_ENTITIES = ArchRuleDefinition.methods()
        .that().areDeclaredInClassesThat().areAnnotatedWith(RestController.class)
        .and().arePublic()
        .should(notUseEntityInSignature())
        .because("Controller 入参出参一律 DTO/VO，禁止直接使用 Entity");

    private static ArchCondition<JavaMethod> notUseEntityInSignature() {
        return new ArchCondition<>("not use Entity in method signature") {
            @Override
            public void check(JavaMethod method, ConditionEvents events) {
                checkTypes(method, method.getReturnType().getAllInvolvedRawTypes(), "返回", events);
                method.getParameterTypes()
                    .forEach(type -> checkTypes(method, type.getAllInvolvedRawTypes(), "入参", events));
            }

            private void checkTypes(JavaMethod method, Set<JavaClass> types, String usage, ConditionEvents events) {
                types.stream()
                    .filter(ApiRules::isEntity)
                    .findFirst()
                    .ifPresent(entity -> events.add(SimpleConditionEvent.violated(method,
                        method.getFullName() + " " + usage + "使用 Entity 类型 " + entity.getName())));
            }
        };
    }

    private static boolean isEntity(JavaClass javaClass) {
        return javaClass.isAssignableTo(BaseEntity.class)
            || javaClass.getPackageName().contains(".entity");
    }
}
