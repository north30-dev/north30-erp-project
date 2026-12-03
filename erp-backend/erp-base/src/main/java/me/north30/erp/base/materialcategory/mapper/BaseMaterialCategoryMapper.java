package me.north30.erp.base.materialcategory.mapper;

import java.util.List;

import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.north30.erp.base.materialcategory.dto.CategoryTreeQueryDTO;
import me.north30.erp.base.materialcategory.entity.BaseMaterialCategory;

/**
 * 物料分类表 Mapper。
 */
public interface BaseMaterialCategoryMapper extends BaseMapper<BaseMaterialCategory> {

    default boolean existsByCategoryCode(String categoryCode) {
        return exists(new LambdaQueryWrapper<BaseMaterialCategory>()
            .eq(BaseMaterialCategory::getCategoryCode, categoryCode));
    }

    default Long countByParentId(Long parentId) {
        return selectCount(new LambdaQueryWrapper<BaseMaterialCategory>()
                .eq(BaseMaterialCategory::getParentId, parentId));
    }

    default List<BaseMaterialCategory> listByParentId(Long parentId) {
        return selectList(new LambdaQueryWrapper<BaseMaterialCategory>()
                .eq(BaseMaterialCategory::getParentId, parentId)
                .orderByAsc(BaseMaterialCategory::getCategorySort)
                .orderByAsc(BaseMaterialCategory::getId));
    }

    /**
     * 分类列表查询：名称与编码模糊、状态精确（条件均可选），按 categorySort、id 升序排列。
     *
     * @param query 分类查询参数
     * @return 分类列表（树形组装由 CategoryTreeStrategy 在内存完成）
     */
    default List<BaseMaterialCategory> listByQuery(CategoryTreeQueryDTO query) {
        return selectList(new LambdaQueryWrapper<BaseMaterialCategory>()
            .like(StringUtils.hasText(query.categoryName()),
                BaseMaterialCategory::getCategoryName, query.categoryName())
            .like(StringUtils.hasText(query.categoryCode()),
                BaseMaterialCategory::getCategoryCode, query.categoryCode())
            .eq(query.status() != null, BaseMaterialCategory::getStatus, query.status())
            .orderByAsc(BaseMaterialCategory::getCategorySort)
            .orderByAsc(BaseMaterialCategory::getId));
    }



}
