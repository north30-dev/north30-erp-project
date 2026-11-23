package me.north30.erp.system.user.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.north30.erp.system.user.entity.SysUser;

/**
 * 用户表 Mapper。
 */
public interface SysUserMapper extends BaseMapper<SysUser> {

    default SysUser selectByUsername(String username) {
        return selectOne(new LambdaQueryWrapper<SysUser>()
            .eq(SysUser::getUsername, username));
    }

    default Long countByDeptId(Long deptId) {
        return selectCount(new LambdaQueryWrapper<SysUser>()
            .eq(SysUser::getDeptId, deptId));
    }

    default boolean existsByUsername(String username) {
        return exists(new LambdaQueryWrapper<SysUser>()
            .eq(SysUser::getUsername, username));
    }

    default boolean existsByUserCode(String userCode) {
        return exists(new LambdaQueryWrapper<SysUser>()
            .eq(SysUser::getUserCode, userCode));
    }
}
