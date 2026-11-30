package me.north30.erp.system.role.mapper;

import java.util.Collection;
import java.util.List;

import org.springframework.util.CollectionUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.north30.erp.system.role.entity.SysRoleMenu;

/**
 * 角色-菜单关联表 Mapper。
 */
public interface SysRoleMenuMapper extends BaseMapper<SysRoleMenu> {

    /**
     * 按菜单 ID 判断是否存在角色授权关联（LIMIT 1 语义）。
     */
    default boolean existsByMenuId(Long menuId) {
        return exists(new LambdaQueryWrapper<SysRoleMenu>()
            .eq(SysRoleMenu::getMenuId, menuId));
    }

    /**
     * 按角色 ID 逻辑删除其全部菜单授权关联，返回删除行数。
     */
    default int deleteByRoleId(Long roleId) {
        return delete(new LambdaQueryWrapper<SysRoleMenu>()
            .eq(SysRoleMenu::getRoleId, roleId));
    }

    /**
     * 按角色 ID 查询其全部菜单授权关联。
     */
    default List<SysRoleMenu> listByRoleId(Long roleId) {
        return selectList(new LambdaQueryWrapper<SysRoleMenu>()
            .eq(SysRoleMenu::getRoleId, roleId));
    }

    default List<SysRoleMenu> listByRoleIds(Collection<Long> roleIds) {
        if (CollectionUtils.isEmpty(roleIds)) {
            return List.of();
        }
        return selectList(new LambdaQueryWrapper<SysRoleMenu>()
            .in(SysRoleMenu::getRoleId, roleIds));
    }
}
