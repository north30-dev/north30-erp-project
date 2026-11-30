package me.north30.erp.system.unit.dept.service.impl;

import me.north30.erp.common.exception.BusinessException;
import me.north30.erp.system.common.enums.SystemErrorCode;
import me.north30.erp.system.unit.dept.DeptTestFactory;
import me.north30.erp.system.unit.security.support.MpTableInfoInit;
import me.north30.erp.system.dept.entity.SysDept;
import me.north30.erp.system.dept.mapper.SysDeptMapper;
import me.north30.erp.system.dept.service.impl.SysDeptDomainServiceImpl;
import me.north30.erp.system.user.service.SysUserDomainService;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

/**
 * {@link SysDeptDomainServiceImpl} 纯单元测试：存在性、编码唯一与删除前置守卫。
 */
@ExtendWith(MockitoExtension.class)
class SysDeptDomainServiceImplTest {

    @Mock
    private SysDeptMapper sysDeptMapper;

    @Mock
    private SysUserDomainService sysUserDomainService;

    @InjectMocks
    private SysDeptDomainServiceImpl service;

    @BeforeAll
    static void initMpTableInfo() {
        // requireDeptCodeAvailable/requireDeptHasNoChildren 内部构建 LambdaQueryWrapper，
        // 纯 Mockito 测试需预先注册实体列缓存
        MpTableInfoInit.init(SysDept.class);
    }

    @Nested
    @DisplayName("getById：根据 ID 获取部门")
    class GetByIdTest {

        @Test
        @DisplayName("部门存在，返回部门")
        void shouldReturnDept_whenDeptExists() {
            // Given
            SysDept dept = DeptTestFactory.rootDept(1L, "ORG001", "总部", 1, 1);
            given(sysDeptMapper.selectById(1L)).willReturn(dept);

            // When
            SysDept actual = service.getById(1L);

            // Then
            assertThat(actual).isSameAs(dept);
            verify(sysDeptMapper).selectById(1L);
        }

        @Test
        @DisplayName("部门不存在，返回 null")
        void shouldReturnNull_whenDeptMissing() {
            // Given
            given(sysDeptMapper.selectById(99L)).willReturn(null);

            // When
            SysDept actual = service.getById(99L);

            // Then
            assertThat(actual).isNull();
        }
    }

    @Nested
    @DisplayName("requireDept：校验组织存在")
    class RequireDeptTest {

        @Test
        @DisplayName("组织存在，返回实体")
        void shouldReturnDept_whenDeptExists() {
            // Given
            SysDept dept = DeptTestFactory.rootDept(1L, "ORG001", "总部", 1, 1);
            given(sysDeptMapper.selectById(1L)).willReturn(dept);

            // When
            SysDept actual = service.requireDept(1L);

            // Then
            assertThat(actual).isSameAs(dept);
        }

        @Test
        @DisplayName("组织不存在，抛 18024")
        void shouldThrow_whenDeptMissing() {
            // Given
            given(sysDeptMapper.selectById(99L)).willReturn(null);

            // When + Then
            assertThatThrownBy(() -> service.requireDept(99L))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getCode()).isEqualTo(SystemErrorCode.DEPT_NOT_FOUND.getCode()))
                .hasMessage("组织 99 不存在");
        }
    }

    @Nested
    @DisplayName("requireDeptCodeAvailable：校验组织编码唯一")
    class RequireDeptCodeAvailableTest {

        @Test
        @DisplayName("编码可用，正常返回")
        void shouldPass_whenCodeAvailable() {
            // Given
            given(sysDeptMapper.existsByDeptCode("ORG001")).willReturn(false);

            // When + Then：不抛异常
            service.requireDeptCodeAvailable("ORG001");
            verify(sysDeptMapper).existsByDeptCode("ORG001");
        }

        @Test
        @DisplayName("编码已存在，抛 18026")
        void shouldThrow_whenCodeExists() {
            // Given
            given(sysDeptMapper.existsByDeptCode("ORG001")).willReturn(true);

            // When + Then
            assertThatThrownBy(() -> service.requireDeptCodeAvailable("ORG001"))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getCode()).isEqualTo(SystemErrorCode.DEPT_CODE_EXISTS.getCode()))
                .hasMessage("组织编码 ORG001 已存在");
        }
    }

    @Nested
    @DisplayName("requireDeptHasNoChildren：删除前校验无下级组织")
    class RequireDeptHasNoChildrenTest {

        @Test
        @DisplayName("无下级组织，正常返回")
        void shouldPass_whenNoChildren() {
            // Given
            SysDept dept = DeptTestFactory.rootDept(1L, "ORG001", "总部", 1, 1);
            given(sysDeptMapper.countByParentId(1L)).willReturn(0L);

            // When + Then：不抛异常
            service.requireDeptHasNoChildren(dept);
        }

        @Test
        @DisplayName("存在下级组织，抛 18025")
        void shouldThrow_whenHasChildren() {
            // Given
            SysDept dept = DeptTestFactory.rootDept(1L, "ORG001", "总部", 1, 1);
            given(sysDeptMapper.countByParentId(1L)).willReturn(2L);

            // When + Then
            assertThatThrownBy(() -> service.requireDeptHasNoChildren(dept))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getCode()).isEqualTo(SystemErrorCode.DEPT_HAS_CHILDREN_OR_USERS.getCode()))
                .hasMessage("组织 总部 存在下级组织或绑定用户，不可删除");
        }
    }

    @Nested
    @DisplayName("requireDeptHasNoUsers：删除前校验无绑定用户")
    class RequireDeptHasNoUsersTest {

        @Test
        @DisplayName("无绑定用户，正常返回")
        void shouldPass_whenNoUsers() {
            // Given
            SysDept dept = DeptTestFactory.rootDept(1L, "ORG001", "总部", 1, 1);
            given(sysUserDomainService.countByDeptId(1L)).willReturn(0L);

            // When + Then：不抛异常
            service.requireDeptHasNoUsers(dept);
        }

        @Test
        @DisplayName("存在绑定用户，抛 18025")
        void shouldThrow_whenHasUsers() {
            // Given
            SysDept dept = DeptTestFactory.rootDept(1L, "ORG001", "总部", 1, 1);
            given(sysUserDomainService.countByDeptId(1L)).willReturn(3L);

            // When + Then
            assertThatThrownBy(() -> service.requireDeptHasNoUsers(dept))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getCode()).isEqualTo(SystemErrorCode.DEPT_HAS_CHILDREN_OR_USERS.getCode()))
                .hasMessage("组织 总部 存在下级组织或绑定用户，不可删除");
        }
    }

    @Nested
    @DisplayName("listSelfAndDescendantIds：解析组织及下级组织 ID 集合")
    class ListSelfAndDescendantIdsTest {

        @Test
        @DisplayName("一次全量查后按 ancestors 内存过滤，返回含自身与下级的 ID 集合")
        void shouldReturnSelfAndDescendants_whenAncestorsContainDept() {
            // Given：1(自身)、5(下级，ancestors 0,1)、6(他支，ancestors 0,2)、7(空 ancestors)
            SysDept self = DeptTestFactory.dept(1L, "ORG001", "总部", 0L, 1, 1, "0", 1);
            SysDept child = DeptTestFactory.dept(5L, "ORG005", "生产部", 1L, 1, 2, "0,1", 1);
            SysDept other = DeptTestFactory.dept(6L, "ORG006", "销售部", 2L, 1, 2, "0,2", 1);
            SysDept blank = DeptTestFactory.dept(7L, "ORG007", "空路径", 1L, 1, 2, " ", 1);
            given(sysDeptMapper.listIdAndAncestors()).willReturn(List.of(self, child, other, blank));

            // When
            List<Long> deptIds = service.listSelfAndDescendantIds(1L);

            // Then：含自身 1 与下级 5（ancestors 路径匹配），不含他支 6 与空路径 7
            assertThat(deptIds).containsExactly(1L, 5L);
        }

        @Test
        @DisplayName("全量结果中无目标组织时仅返回自身（含自身不变式）")
        void shouldReturnOnlySelf_whenDeptMissingFromList() {
            // Given：全量结果中无 id=99 的组织
            SysDept other = DeptTestFactory.dept(6L, "ORG006", "销售部", 2L, 1, 2, "0,2", 1);
            given(sysDeptMapper.listIdAndAncestors()).willReturn(List.of(other));

            // When
            List<Long> deptIds = service.listSelfAndDescendantIds(99L);

            // Then：仅含自身
            assertThat(deptIds).containsExactly(99L);
        }
    }
}
