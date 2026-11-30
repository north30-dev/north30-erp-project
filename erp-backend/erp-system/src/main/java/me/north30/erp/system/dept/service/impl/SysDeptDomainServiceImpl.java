package me.north30.erp.system.dept.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import me.north30.erp.common.exception.BusinessException;
import me.north30.erp.common.util.QueryGuardUtil;
import me.north30.erp.system.common.enums.SystemErrorCode;
import me.north30.erp.system.dept.entity.SysDept;
import me.north30.erp.system.dept.mapper.SysDeptMapper;
import me.north30.erp.system.dept.service.SysDeptDomainService;
import me.north30.erp.system.user.service.SysUserDomainService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 组织/部门服务实现。
 */
@Service
@RequiredArgsConstructor
public class SysDeptDomainServiceImpl implements SysDeptDomainService {

    /** 顶级组织父 ID */
    private static final long ROOT_PARENT_ID = 0L;

    private final SysDeptMapper sysDeptMapper;
    private final SysUserDomainService sysUserDomainService;

    @Override
    @Transactional(readOnly = true)
    public SysDept getById(Long id) {
        return sysDeptMapper.selectById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, String> getDeptNameMap(Collection<Long> deptIds) {
        // 返回可变 HashMap：调用方可能以 dept_id=null 做映射取值，不可变 Map.get(null) 会抛 NPE
        if (deptIds == null || deptIds.isEmpty()) {
            return new HashMap<>();
        }
        return sysDeptMapper.selectByIds(deptIds).stream()
            .collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName, (a, b) -> a, HashMap::new));
    }

    @Override
    @Transactional(readOnly = true)
    public SysDept requireDept(Long id) {
        SysDept dept = sysDeptMapper.selectById(id);
        if (dept == null) {
            throw new BusinessException(SystemErrorCode.DEPT_NOT_FOUND, "组织 " + id + " 不存在");
        }
        return dept;
    }

    @Override
    @Transactional(readOnly = true)
    public void requireDeptCodeAvailable(String deptCode) {
        QueryGuardUtil.requireAbsent(sysDeptMapper.existsByDeptCode(deptCode),
            SystemErrorCode.DEPT_CODE_EXISTS, "组织编码 " + deptCode + " 已存在");
    }

    @Override
    @Transactional(readOnly = true)
    public void requireDeptHasNoChildren(SysDept dept) {
        Long count = sysDeptMapper.countByParentId(dept.getId());
        if (count > 0) {
            throw new BusinessException(SystemErrorCode.DEPT_HAS_CHILDREN_OR_USERS,
                "组织 " + dept.getDeptName() + " 存在下级组织或绑定用户，不可删除");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public void requireDeptHasNoUsers(SysDept dept) {
        if (sysUserDomainService.countByDeptId(dept.getId()) > 0) {
            throw new BusinessException(SystemErrorCode.DEPT_HAS_CHILDREN_OR_USERS,
                "组织 " + dept.getDeptName() + " 存在下级组织或绑定用户，不可删除");
        }
    }

    
    @Override
    @Transactional(readOnly = true)
    public List<SysDept> listSiblings(Long parentId) {
        long pid = parentId == null ? ROOT_PARENT_ID : parentId;
        return sysDeptMapper.listByParentId(pid);
    }

    @Override
    @Transactional(readOnly = true)
    public int nextDeptSort(Long parentId) {
        return listSiblings(parentId).stream()
            .map(SysDept::getDeptSort)
            .filter(Objects::nonNull)
            .max(Integer::compareTo)
            .orElse(0) + 10;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> listSelfAndDescendantIds(Long deptId) {
        List<SysDept> depts = sysDeptMapper.listIdAndAncestors();
        List<Long> deptIds = new ArrayList<>();
        deptIds.add(deptId);
        for (SysDept dept : depts) {
            if (dept.getId().equals(deptId)) {
                continue;
            }
            if (containsAncestor(dept.getAncestors(), deptId)) {
                deptIds.add(dept.getId());
            }
        }
        return deptIds;
    }

    /**
     * 判断 ancestors 祖级路径（如 0,1,5）是否包含指定组织 ID。
     *
     * @param ancestors 祖级路径（逗号分隔）
     * @param deptId 组织 ID
     * @return 是否包含指定组织 ID
     */
    private boolean containsAncestor(String ancestors, Long deptId) {
        if (ancestors == null || ancestors.isBlank()) {
            return false;
        }
        return Arrays.stream(ancestors.split(","))
            .anyMatch(part -> part.trim().equals(String.valueOf(deptId)));
    }

}
