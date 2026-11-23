package me.north30.erp.system.role.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import me.north30.erp.system.role.entity.SysUserRole;
import me.north30.erp.system.role.mapper.SysUserRoleMapper;
import me.north30.erp.system.role.service.SysUserRoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * 用户-角色关联服务实现。
 */
@Service
@RequiredArgsConstructor
public class SysUserRoleServiceImpl implements SysUserRoleService {

    private final SysUserRoleMapper sysUserRoleMapper;

    @Override
    @Transactional(readOnly = true)
    public List<SysUserRole> listByUserId(Long userId) {
        return sysUserRoleMapper.listByUserId(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createUserRole(SysUserRole userRole) {
        return sysUserRoleMapper.insert(userRole) > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SysUserRole> listByRoleIds(Collection<Long> roleIds) {
        return sysUserRoleMapper.listByRoleIds(roleIds);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SysUserRole> listByUserIds(Collection<Long> userIds) {
        return sysUserRoleMapper.listByUserIds(userIds);
    }

    @Override
    @Transactional(readOnly = true)
    public long countUsersByRoleId(Long roleId) {
        return sysUserRoleMapper.countUsersByRoleId(roleId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByUserId(Long userId) {
        return sysUserRoleMapper.countByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> listRoleIdsByUserId(Long userId) {
        return listByUserId(userId).stream()
            .map(SysUserRole::getRoleId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createForUser(Long userId, Long roleId) {
        SysUserRole userRole = new SysUserRole();
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        sysUserRoleMapper.insert(userRole);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByUserId(Long userId) {
        sysUserRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));
    }
}
