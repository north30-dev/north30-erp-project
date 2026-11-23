package me.north30.erp.system.role.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.north30.erp.system.role.entity.SysRole;

/**
 * 角色表 Mapper。
 */
public interface SysRoleMapper extends BaseMapper<SysRole> {

    default SysRole selectByRoleCode (String roleCode) {
        return selectOne(new LambdaQueryWrapper<SysRole>()
            .eq(SysRole::getRoleCode, roleCode));
    }
}
