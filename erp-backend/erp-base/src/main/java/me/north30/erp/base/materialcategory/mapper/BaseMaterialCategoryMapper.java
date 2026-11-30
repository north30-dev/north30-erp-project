package me.north30.erp.base.materialcategory.mapper;

import java.util.List;

import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.north30.erp.base.materialcategory.entity.BaseMaterialCategory;

/**
 * 物料分类表 Mapper。
 */
public interface BaseMaterialCategoryMapper extends BaseMapper<BaseMaterialCategory> {

    default Long countByCategoryCode(String categoryCode) {
        return selectCount(new LambdaQueryWrapper<BaseMaterialCategory>()
                .eq(BaseMaterialCategory::getCategoryCode, categoryCode));
    }

    default Long countByParentId(Long parentId) {
        return selectCount(new LambdaQueryWrapper<BaseMaterialCategory>()
                .eq(BaseMaterialCategory::getParentId, parentId));
    }

    default List<BaseMaterialCategory> listSortedByParentId(Long parentId) {
        return selectList(new LambdaQueryWrapper<BaseMaterialCategory>()
                .eq(BaseMaterialCategory::getParentId, parentId)
                .orderByAsc(BaseMaterialCategory::getCategorySort)
                .orderByAsc(BaseMaterialCategory::getId));
    }

    default List<BaseMaterialCategory> listSortedEnabled(String categoryName, String categoryCode, Integer status) {
        return selectList(new LambdaQueryWrapper<BaseMaterialCategory>()
            .like(StringUtils.hasText(categoryName), BaseMaterialCategory::getCategoryName, categoryName)
            .like(StringUtils.hasText(categoryCode), BaseMaterialCategory::getCategoryCode, categoryCode)
            .eq(status != null, BaseMaterialCategory::getStatus, status)
            .orderByAsc(BaseMaterialCategory::getCategorySort)
            .orderByAsc(BaseMaterialCategory::getId));
    }



}
