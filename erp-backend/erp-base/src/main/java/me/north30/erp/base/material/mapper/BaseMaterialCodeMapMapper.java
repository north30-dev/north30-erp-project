package me.north30.erp.base.material.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.springframework.util.StringUtils;

import me.north30.erp.base.material.dto.MaterialCodeMapQueryDTO;
import me.north30.erp.base.material.entity.BaseMaterialCodeMap;

/**
 * 物料旧码→新码映射表 Mapper（base_material_code_map）。
 */
public interface BaseMaterialCodeMapMapper extends BaseMapper<BaseMaterialCodeMap> {

    /**
     * 旧码映射唯一性判断（old_code + source_dept 对应部分唯一索引，修改时排除自身 ID）。
     *
     * @param oldCode    旧编码
     * @param sourceDept 来源部门
     * @param excludeId  排除的映射 ID（新增传 null）
     * @return 映射已被其他记录占用时 true
     */
    default boolean existsByOldCodeAndSourceDeptExcludingId(String oldCode, String sourceDept, Long excludeId) {
        return exists(new LambdaQueryWrapper<BaseMaterialCodeMap>()
            .eq(BaseMaterialCodeMap::getOldCode, oldCode)
            .eq(BaseMaterialCodeMap::getSourceDept, sourceDept)
            .ne(excludeId != null, BaseMaterialCodeMap::getId, excludeId));
    }

    /**
     * 分页查询旧码映射：旧编码/新物料编码模糊，来源部门/合并组/迁移批次精确，迁移时间倒序。
     *
     * @param page  分页对象（页码与条数由调用方装配）
     * @param query 查询参数
     * @return 旧码映射分页结果
     */
    default Page<BaseMaterialCodeMap> selectPageByQuery(Page<BaseMaterialCodeMap> page,
                                                        MaterialCodeMapQueryDTO query) {
        return selectPage(page, new LambdaQueryWrapper<BaseMaterialCodeMap>()
            .like(StringUtils.hasText(query.oldCode()), BaseMaterialCodeMap::getOldCode, query.oldCode())
            .like(StringUtils.hasText(query.newMaterialCode()),
                BaseMaterialCodeMap::getNewMaterialCode, query.newMaterialCode())
            .eq(StringUtils.hasText(query.sourceDept()), BaseMaterialCodeMap::getSourceDept, query.sourceDept())
            .eq(StringUtils.hasText(query.mergeGroup()), BaseMaterialCodeMap::getMergeGroup, query.mergeGroup())
            .eq(StringUtils.hasText(query.migrateBatch()),
                BaseMaterialCodeMap::getMigrateBatch, query.migrateBatch())
            .orderByDesc(BaseMaterialCodeMap::getMigratedAt));
    }
}
