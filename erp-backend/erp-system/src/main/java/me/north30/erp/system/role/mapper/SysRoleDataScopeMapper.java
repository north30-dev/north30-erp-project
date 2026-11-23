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

}
