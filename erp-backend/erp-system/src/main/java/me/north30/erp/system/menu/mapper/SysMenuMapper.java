package me.north30.erp.system.menu.mapper;

import java.util.Collection;
import java.util.List;

import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.north30.erp.system.menu.entity.SysMenu;

/**
 * 菜单与权限点表 Mapper。
 */
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    default SysMenu selectOneByMenuName(String menuName) {
        return selectOne(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getMenuName, menuName));
    }

    default List<SysMenu> listAllEnabled() {
        return selectList(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getStatus, 1));
    }


    default List<SysMenu> listAll(String menuName, String perms, Integer status) {
        return selectList(new LambdaQueryWrapper<SysMenu>()
                .like(StringUtils.hasText(menuName), SysMenu::getMenuName, menuName)
                .like(StringUtils.hasText(perms), SysMenu::getPerms, perms)
                .eq(status != null, SysMenu::getStatus, status));
    }

    default List<SysMenu> listByParentId(Long parentId) {
        return selectList(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getParentId, parentId)
                .orderByAsc(SysMenu::getMenuSort)
                .orderByAsc(SysMenu::getId));
    }

    default List<SysMenu> listEnabledByIds(Collection<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return List.of();
        }
        return selectList(new LambdaQueryWrapper<SysMenu>()
            .in(SysMenu::getId, ids)
            .eq(SysMenu::getStatus, 1));
    }

    default List<SysMenu> listByIds(Collection<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return List.of();
        }
        return selectByIds(ids);
    }

    default Long countByParentId(Long id) {
        return selectCount(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getParentId, id));
    }

    /**
     * 将内置且停用的菜单批量重新启用（is_system=1 且 status=0 → status=1），返回更新行数。
     */
    default int updateStatusByIsSystemAndDisabled() {
        return update(null, new LambdaUpdateWrapper<SysMenu>()
            .eq(SysMenu::getIsSystem, 1)
            .eq(SysMenu::getStatus, 0)
            .set(SysMenu::getStatus, 1));
    }

    /**
     * 权限标识唯一性判断：perms 精确匹配，excludeId 非空时排除自身（修改场景），LIMIT 1 语义。
     */
    default boolean existsByPermsExcludingId(String perms, Long excludeId) {
        return exists(new LambdaQueryWrapper<SysMenu>()
            .eq(SysMenu::getPerms, perms)
            .ne(excludeId != null, SysMenu::getId, excludeId));
    }

}
