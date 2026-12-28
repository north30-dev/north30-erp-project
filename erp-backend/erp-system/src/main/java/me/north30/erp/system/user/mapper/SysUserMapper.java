package me.north30.erp.system.user.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import me.north30.erp.system.user.dto.UserQueryDTO;
import me.north30.erp.system.user.entity.SysUser;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

/**
 * 用户表 Mapper。
 */
public interface SysUserMapper extends BaseMapper<SysUser> {
    /**
     * 通过用户名查询用户。
     *
     * @param username 用户名
     * @return 用户
     */
    default SysUser selectOneByUsername(String username) {
        return selectOne(new LambdaQueryWrapper<SysUser>()
            .eq(SysUser::getUsername, username));
    }

    /**
     * 通过部门ID统计用户数量。
     * @param deptId  部门ID
     * @return 用户数量
     */
    default Long countUsersByDeptId(Long deptId) {
        return selectCount(new LambdaQueryWrapper<SysUser>()
            .eq(SysUser::getDeptId, deptId));
    }

    /**
     * 通过用户名判断用户是否存在
     *
     * @param username 用户名
     * @return 用户是否存在
     */
    default boolean existsByUsername(String username) {
        return exists(new LambdaQueryWrapper<SysUser>()
            .eq(SysUser::getUsername, username));
    }

    /**
     * 根据用户编号判断用户是否存在
     *
     * @param userCode 用户编号
     * @return 用户是否存在
     */
    default boolean existsByUserCode(String userCode) {
        return exists(new LambdaQueryWrapper<SysUser>()
            .eq(SysUser::getUserCode, userCode));
    }

    /**
     * 重置口令：按 ID 更新密码并将 password_update_time 置空（触发下次登录强制改密），
     * 经空实体承载 update_by/update_time 自动填充。
     *
     * @param id              用户 ID
     * @param encodedPassword 加密后的口令
     * @return 更新行数
     */
    default int updatePassword(Long id, String encodedPassword) {
        return update(new SysUser(), new LambdaUpdateWrapper<SysUser>()
            .eq(SysUser::getId, id)
            .set(SysUser::getPassword, encodedPassword)
            .set(SysUser::getPasswordUpdateTime, null));
    }

    /**
     * 分页查询用户列表：username/realName 模糊、userCode 精确、status 精确、组织及下级过滤，
     * 创建时间倒序。组织树展开（deptIds）由调用方经 UserQueryStrategy 解析后传入。
     *
     * @param page    分页对象（页码与条数由调用方装配）
     * @param query   用户查询参数
     * @param deptIds 组织及下级组织 ID 集合（空集合表示不限定组织）
     * @return 用户分页结果
     */
    default Page<SysUser> selectPageByQuery(Page<SysUser> page, UserQueryDTO query, List<Long> deptIds) {
        return selectPage(page, buildListWrapper(query, deptIds));
    }

    /**
     * 列表查询用户全量（导出场景）：条件同 {@link #selectPageByQuery}，创建时间倒序。
     *
     * @param query   用户查询参数
     * @param deptIds 组织及下级组织 ID 集合（空集合表示不限定组织）
     * @return 用户列表
     */
    default List<SysUser> listByQuery(UserQueryDTO query, List<Long> deptIds) {
        return selectList(buildListWrapper(query, deptIds));
    }

    /** 构建用户列表查询条件：username/realName 模糊、userCode 精确、status 精确、组织过滤，创建时间倒序。 */
    private LambdaQueryWrapper<SysUser> buildListWrapper(UserQueryDTO query, List<Long> deptIds) {
        return new LambdaQueryWrapper<SysUser>()
            .like(StringUtils.hasText(query.username()), SysUser::getUsername, query.username())
            .like(StringUtils.hasText(query.realName()), SysUser::getRealName, query.realName())
            .eq(StringUtils.hasText(query.userCode()), SysUser::getUserCode, query.userCode())
            .eq(query.status() != null, SysUser::getStatus, query.status())
            .in(!CollectionUtils.isEmpty(deptIds), SysUser::getDeptId, deptIds)
            .orderByDesc(SysUser::getCreateTime);
    }
}
