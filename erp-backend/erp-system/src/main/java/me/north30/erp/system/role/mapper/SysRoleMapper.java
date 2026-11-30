package me.north30.erp.system.role.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import me.north30.erp.system.role.dto.RolePageQueryDTO;
import me.north30.erp.system.role.entity.SysRole;
import org.springframework.util.StringUtils;

/**
 * 角色表 Mapper。
 */
public interface SysRoleMapper extends BaseMapper<SysRole> {

    default SysRole selectOneByRoleCode (String roleCode) {
        return selectOne(new LambdaQueryWrapper<SysRole>()
            .eq(SysRole::getRoleCode, roleCode));
    }

    /**
     * 分页查询角色列表：角色编码/名称模糊、状态精确（条件均可选，排序由 Page OrderItem 承载）。
     *
     * @param page  分页对象（页码、条数与排序项由调用方装配）
     * @param query 角色分页查询参数
     * @return 角色分页结果
     */
    default Page<SysRole> selectPageByQuery(Page<SysRole> page, RolePageQueryDTO query) {
        return selectPage(page, new LambdaQueryWrapper<SysRole>()
            .like(StringUtils.hasText(query.roleCode()), SysRole::getRoleCode, query.roleCode())
            .like(StringUtils.hasText(query.roleName()), SysRole::getRoleName, query.roleName())
            .eq(query.status() != null, SysRole::getStatus, query.status()));
    }
}
