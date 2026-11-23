package me.north30.erp.system.dept.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.north30.erp.system.dept.entity.SysDept;

/**
 * 组织/部门表 Mapper。
 */
public interface SysDeptMapper extends BaseMapper<SysDept> {

    default Long countByDeptCode(String deptCode) {
        return selectCount(new LambdaQueryWrapper<SysDept>()
            .eq(SysDept::getDeptCode, deptCode));
    }

    default Long countByParentId(Long parentId) {
        return selectCount(new LambdaQueryWrapper<SysDept>()
            .eq(SysDept::getParentId, parentId));
    }
}
