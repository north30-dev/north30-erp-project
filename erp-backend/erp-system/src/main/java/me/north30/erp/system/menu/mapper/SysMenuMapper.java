package me.north30.erp.system.menu.mapper;

import java.util.List;

import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.north30.erp.system.menu.entity.SysMenu;

/**
 * 菜单与权限点表 Mapper。
 */
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    default List<SysMenu> listAll(String menuName, String perms, Integer status) {
        return selectList(new LambdaQueryWrapper<SysMenu>()
                .like(StringUtils.hasText(menuName), SysMenu::getMenuName, menuName)
                .like(StringUtils.hasText(perms), SysMenu::getPerms, perms)
                .eq(status != null, SysMenu::getStatus, status));
    }

    default Long countChildren(Long id) {
        return selectCount(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getParentId, id));
    }

}
