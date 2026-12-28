package me.north30.erp.architecture.rules;

import java.util.Arrays;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;

/**
 * 事务规则：Service 方法上声明的写事务必须指定 rollbackFor = Exception.class。
 * <p>查询方法（readOnly = true）不强制事务；写方法是否漏标事务由评审与单测保障，本规则不做命名猜测。</p>
 */
public final class TransactionRules {

    private TransactionRules() {
    }

    /** 非只读 @Transactional 必须声明 rollbackFor = Exception.class */
    public static final ArchRule WRITE_TRANSACTIONS_SHOULD_SPECIFY_ROLLBACK_FOR = ArchRuleDefinition.methods()
        .that().areDeclaredInClassesThat().areAnnotatedWith(Service.class)
        .and().arePublic()
        .and().doNotHaveModifier(JavaModifier.STATIC)
        .should(haveValidTransactionAnnotation())
        .because("Service 写事务必须声明 @Transactional(rollbackFor = Exception.class)");

    private static ArchCondition<JavaMethod> haveValidTransactionAnnotation() {
        return new ArchCondition<>("have @Transactional(rollbackFor = Exception.class) when not readOnly") {
            @Override
            public void check(JavaMethod method, ConditionEvents events) {
                method.tryGetAnnotationOfType(Transactional.class.getName())
                    .map(annotation -> annotation.as(Transactional.class))
                    .ifPresent(transactional -> {
                        if (transactional.readOnly()) {
                            return;
                        }
                        if (!Arrays.asList(transactional.rollbackFor()).contains(Exception.class)) {
                            events.add(SimpleConditionEvent.violated(method,
                                method.getFullName() + " 的 @Transactional 缺少 rollbackFor = Exception.class"));
                        }
                    });
            }
        };
    }
}
