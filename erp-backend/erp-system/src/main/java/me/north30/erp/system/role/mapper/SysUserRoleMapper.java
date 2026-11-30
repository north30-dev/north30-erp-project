package me.north30.erp.system.role.mapper;

import java.util.Collection;
import java.util.List;

import org.springframework.util.CollectionUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.north30.erp.system.role.entity.SysUserRole;

/**
 * 用户-角色关联表 Mapper。
 */
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {

    default List<SysUserRole> listByUserId(Long userId) {
        return selectList(new LambdaQueryWrapper<SysUserRole>()
            .eq(SysUserRole::getUserId, userId));
    }

    default List<SysUserRole> listByRoleIds (Collection<Long> roleIds) {
        if (CollectionUtils.isEmpty(roleIds)) {
            return List.of();
        }
        return selectList(new LambdaQueryWrapper<SysUserRole>()
            .in(SysUserRole::getRoleId, roleIds));
    }

    default List<SysUserRole> listByUserIds (Collection<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return List.of();
        }
        return selectList(new LambdaQueryWrapper<SysUserRole>()
            .in(SysUserRole::getUserId, userIds));
    }

    default Long countUsersByRoleId(Long roleId) {
        return selectCount(new LambdaQueryWrapper<SysUserRole>()
            .eq(SysUserRole::getRoleId, roleId));
    }

    default Long countRolesByUserId(Long userId) {
        return selectCount(new LambdaQueryWrapper<SysUserRole>()
            .eq(SysUserRole::getUserId, userId));
    }

    /**
     * 按用户 ID 逻辑删除其全部角色关联，返回删除行数。
     */
    default int deleteByUserId(Long userId) {
        return delete(new LambdaQueryWrapper<SysUserRole>()
            .eq(SysUserRole::getUserId, userId));
    }
}
