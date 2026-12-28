package me.north30.erp.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import me.north30.erp.architecture.rules.ApiRules;
import me.north30.erp.architecture.rules.LayeringRules;
import me.north30.erp.architecture.rules.ModuleRules;
import me.north30.erp.architecture.rules.PersistenceRules;
import me.north30.erp.architecture.rules.TransactionRules;

/**
 * 架构测试入口：只负责汇总并执行各规则类中定义的约束，规则本体见 {@code rules} 子包下的 {@code *Rules} 类。
 */
@AnalyzeClasses(packages = "me.north30.erp", importOptions = ImportOption.DoNotIncludeTests.class)
public class ArchitectureTest {

    @ArchTest
    static final ArchRule commonShouldNotDependOnBusinessModules =
        ModuleRules.COMMON_SHOULD_NOT_DEPEND_ON_BUSINESS_MODULES;

    @ArchTest
    static final ArchRule systemAndBaseShouldNotDependOnBusiness =
        ModuleRules.SYSTEM_AND_BASE_SHOULD_NOT_DEPEND_ON_BUSINESS;

    @ArchTest
    static final ArchRule systemShouldNotDependOnBase =
        ModuleRules.SYSTEM_SHOULD_NOT_DEPEND_ON_BASE;

    @ArchTest
    static final ArchRule baseShouldNotDependOnSystem =
        ModuleRules.BASE_SHOULD_NOT_DEPEND_ON_SYSTEM;

    @ArchTest
    static final ArchRule systemShouldNotAccessOtherModuleMappers =
        ModuleRules.SYSTEM_SHOULD_NOT_ACCESS_OTHER_MODULE_MAPPERS;

    @ArchTest
    static final ArchRule baseShouldNotAccessOtherModuleMappers =
        ModuleRules.BASE_SHOULD_NOT_ACCESS_OTHER_MODULE_MAPPERS;

    @ArchTest
    static final ArchRule businessShouldNotAccessOtherModuleMappers =
        ModuleRules.BUSINESS_SHOULD_NOT_ACCESS_OTHER_MODULE_MAPPERS;

    @ArchTest
    static final ArchRule controllersShouldNotDependOnMappers =
        LayeringRules.CONTROLLERS_SHOULD_NOT_DEPEND_ON_MAPPERS;

    @ArchTest
    static final ArchRule dtosAndVosShouldBeRecords =
        ApiRules.DTOS_AND_VOS_SHOULD_BE_RECORDS;

    @ArchTest
    static final ArchRule controllersShouldNotExposeEntities =
        ApiRules.CONTROLLERS_SHOULD_NOT_EXPOSE_ENTITIES;

    @ArchTest
    static final ArchRule entitiesShouldExtendBaseEntity =
        PersistenceRules.ENTITIES_SHOULD_EXTEND_BASE_ENTITY;

    @ArchTest
    static final ArchRule wrappersShouldOnlyBeUsedInMappers =
        PersistenceRules.WRAPPERS_SHOULD_ONLY_BE_USED_IN_MAPPERS;

    @ArchTest
    static final ArchRule writeTransactionsShouldSpecifyRollbackFor =
        TransactionRules.WRITE_TRANSACTIONS_SHOULD_SPECIFY_ROLLBACK_FOR;
}
