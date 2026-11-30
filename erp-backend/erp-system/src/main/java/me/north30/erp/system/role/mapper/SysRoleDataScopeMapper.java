package me.north30.erp.system.role.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.north30.erp.system.role.entity.SysRoleDataScope;

/**
 * 角色数据权限范围配置表 Mapper。
 */
public interface SysRoleDataScopeMapper extends BaseMapper<SysRoleDataScope> {

    default List<SysRoleDataScope> listByRoleId(Long roleId) {
        return selectList(new LambdaQueryWrapper<SysRoleDataScope>()
            .eq(SysRoleDataScope::getRoleId, roleId));
    }

    /**
     * 按角色 ID 逻辑删除其全部数据范围配置，返回删除行数。
     */
    default int deleteByRoleId(Long roleId) {
        return delete(new LambdaQueryWrapper<SysRoleDataScope>()
            .eq(SysRoleDataScope::getRoleId, roleId));
    }

}
