package me.north30.erp.system.dept.service.impl;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import lombok.RequiredArgsConstructor;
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
        return QueryGuardUtil.requirePresent(sysDeptMapper.selectById(id),
                                             SystemErrorCode.DEPT_NOT_FOUND, "组织 " + id + " 不存在");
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
        QueryGuardUtil.requireCountZero(sysDeptMapper.countByParentId(dept.getId()),
                                        SystemErrorCode.DEPT_HAS_CHILDREN_OR_USERS,
                                        "组织 " + dept.getDeptName() + " 存在下级组织或绑定用户，不可删除");
    }

    @Override
    @Transactional(readOnly = true)
    public void requireDeptHasNoUsers(SysDept dept) {
        QueryGuardUtil.requireCountZero(sysUserDomainService.countByDeptId(dept.getId()),
                                        SystemErrorCode.DEPT_HAS_CHILDREN_OR_USERS,
                                        "组织 " + dept.getDeptName() + " 存在下级组织或绑定用户，不可删除");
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
        return Stream.concat(Stream.of(deptId), depts.stream()
                             .filter(dept -> !dept.getId().equals(deptId))
                             .filter(dept -> dept.isDescendantOf(deptId))
                             .map(SysDept::getId))
            .toList();
    }

}
