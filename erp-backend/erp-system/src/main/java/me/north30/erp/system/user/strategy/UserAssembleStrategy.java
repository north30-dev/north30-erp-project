package me.north30.erp.system.user.strategy;

import lombok.RequiredArgsConstructor;
import me.north30.erp.common.util.CsvUtil;
import me.north30.erp.common.util.DateTimeFormatUtil;
import me.north30.erp.common.util.DesensitizeUtil;
import me.north30.erp.system.dept.service.SysDeptDomainService;
import me.north30.erp.system.role.entity.SysUserRole;
import me.north30.erp.system.role.service.SysRoleDomainService;
import me.north30.erp.system.role.service.SysUserRoleService;
import me.north30.erp.system.user.converter.UserConverter;
import me.north30.erp.system.user.entity.SysUser;
import me.north30.erp.system.user.vo.UserVO;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户装配策略：VO 批量装配与 CSV 导出。
 * <p>IO 类策略（@Component），组织名/角色编码取数跨域走 dept/role 域 Service
 * （SysDeptDomainService/SysUserRoleService/SysRoleDomainService）；
 * 全程一次 IN 查询后内存关联，避免循环查库（N+1）。</p>
 */
@Component
@RequiredArgsConstructor
public class UserAssembleStrategy {

    /** CSV 导出表头（列与用户列表页一致） */
    private static final List<String> CSV_HEADER = List.of(
        "用户ID", "用户编号", "用户名", "姓名", "联系电话", "邮箱", "所属组织",
        "角色", "状态", "是否管理员", "最后登录时间", "创建时间");

    private final SysDeptDomainService sysDeptDomainService;
    private final SysUserRoleService sysUserRoleService;
    private final SysRoleDomainService sysRoleDomainService;
    private final UserConverter userConverter;

    /**
     * 批量装配用户列表 VO：组织名称、角色编码一次批量取数后内存关联。
     *
     * @param users 用户实体列表
     * @return 用户 VO 列表
     */
    public List<UserVO> toUserVOs(List<SysUser> users) {
        if (users.isEmpty()) {
            return List.of();
        }
        Map<Long, String> deptNames = loadDeptNames(users);
        Map<Long, List<String>> roleNames = loadRoleNamesByUserIds(
            users.stream().map(SysUser::getId).toList());
        return users.stream()
            .map(user -> userConverter.toUserVO(user,
                deptNames.get(user.getDeptId()),
                roleNames.getOrDefault(user.getId(), List.of())))
            .toList();
    }

    /**
     * 按角色 ID 集合批量加载角色名称映射（getDetail 详情装配用）。
     *
     * @param roleIds 角色 ID 集合
     * @return 角色 ID 映射角色名称的映射
     */
    public Map<Long, String> loadRoleNameMap(Collection<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return Map.of();
        }
        return sysRoleDomainService.getRoleNameMap(roleIds);
    }

    /**
     * 导出用户列表为 CSV 字节（BOM/分隔/转义统一委托 CsvUtil，业务层只负责字段组装）。
     *
     * @param users 用户实体列表
     * @return CSV 文件内容字节
     */
    public byte[] toCsvBytes(List<SysUser> users) {
        Map<Long, String> deptNames = loadDeptNames(users);
        Map<Long, List<String>> roleNames = loadRoleNamesByUserIds(
            users.stream().map(SysUser::getId).toList());
        List<List<String>> rows = users.stream()
            .map(user -> List.of(
                String.valueOf(user.getId()),
                nullSafe(user.getUserCode()),
                nullSafe(user.getUsername()),
                nullSafe(user.getRealName()),
                nullSafe(DesensitizeUtil.maskPhone(user.getPhone())),
                nullSafe(user.getEmail()),
                nullSafe(deptNames.get(user.getDeptId())),
                String.join(";", roleNames.getOrDefault(user.getId(), List.of())),
                user.getStatus() != null && user.getStatus() == 1 ? "启用" : "停用",
                user.isAdmin() ? "是" : "否",
                nullSafe(DateTimeFormatUtil.format(user.getLastLoginTime())),
                nullSafe(DateTimeFormatUtil.format(user.getCreateTime()))))
            .toList();
        return CsvUtil.toCsvBytes(CSV_HEADER, rows);
    }

    /**
     * CSV 字段 null 归一为空串（Hutool CsvWriter 对 null 的输出口径不受控，显式兜底）。
     *
     * @param value 字段值
     * @return 非空字段值
     */
    private static String nullSafe(String value) {
        return value == null ? "" : value;
    }

    /**
     * 批量加载组织名称（一次 IN 查询，避免循环查库）。
     *
     * @param users 用户实体列表
     * @return 组织 ID 映射组织名称的映射
     */
    private Map<Long, String> loadDeptNames(List<SysUser> users) {
        Set<Long> deptIds = users.stream()
            .map(SysUser::getDeptId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        if (deptIds.isEmpty()) {
            // 用 HashMap 而非 Map.of()：用户 dept_id 可为 null，不可变 Map.get(null) 会抛 NPE
            return new HashMap<>();
        }
        return sysDeptDomainService.getDeptNameMap(deptIds);
    }

    /**
     * 批量加载用户角色名称映射（user_role + role 各一次 IN 查询，避免循环查库）。
     *
     * @param userIds 用户 ID 集合
     * @return 用户 ID 映射角色名称列表的映射
     */
    private Map<Long, List<String>> loadRoleNamesByUserIds(List<Long> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        List<SysUserRole> userRoles = sysUserRoleService.listByUserIds(userIds);
        if (userRoles.isEmpty()) {
            return Map.of();
        }
        Set<Long> roleIds = userRoles.stream()
            .map(SysUserRole::getRoleId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        Map<Long, String> roleNameMap = loadRoleNameMap(roleIds);
        return userRoles.stream()
            .collect(Collectors.groupingBy(SysUserRole::getUserId,
                Collectors.mapping(ur -> roleNameMap.get(ur.getRoleId()),
                    Collectors.filtering(Objects::nonNull, Collectors.toList()))));
    }
}
