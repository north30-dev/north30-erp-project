package me.north30.erp.system.dept.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.north30.erp.system.dept.dto.DeptTreeQueryDTO;
import me.north30.erp.system.dept.entity.SysDept;
import org.springframework.util.StringUtils;

/**
 * 组织/部门表 Mapper。
 */
public interface SysDeptMapper extends BaseMapper<SysDept> {

    default boolean existsByDeptCode(String deptCode) {
        return exists(new LambdaQueryWrapper<SysDept>()
            .eq(SysDept::getDeptCode, deptCode));
    }

    default Long countByParentId(Long parentId) {
        return selectCount(new LambdaQueryWrapper<SysDept>()
            .eq(SysDept::getParentId, parentId));
    }

    default List<SysDept> listByParentId(Long parentId) {
        return selectList(new LambdaQueryWrapper<SysDept>()
            .eq(SysDept::getParentId, parentId)
            .orderByAsc(SysDept::getDeptSort)
            .orderByAsc(SysDept::getId));
    }

    /**
     * 组织树查询：名称模糊、类型与状态精确（条件均可选），按 deptSort、id 升序排列。
     *
     * @param query 组织树查询参数
     * @return 组织列表（树形组装由 DeptTreeUtil 在内存完成）
     */
    default List<SysDept> listByQuery(DeptTreeQueryDTO query) {
        return selectList(new LambdaQueryWrapper<SysDept>()
            .like(StringUtils.hasText(query.deptName()), SysDept::getDeptName, query.deptName())
            .eq(query.deptType() != null, SysDept::getDeptType, query.deptType())
            .eq(query.status() != null, SysDept::getStatus, query.status())
            .orderByAsc(SysDept::getDeptSort)
            .orderByAsc(SysDept::getId));
    }

    /**
     * 查询全量组织的 id 与 ancestors 投影（组织树展开用，组织规模小一次全量查）。
     *
     * @return id + ancestors 投影列表
     */
    default List<SysDept> listIdAndAncestors() {
        return selectList(new LambdaQueryWrapper<SysDept>()
            .select(SysDept::getId, SysDept::getAncestors));
    }
}
