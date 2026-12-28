package me.north30.erp.base.material.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.springframework.util.StringUtils;

import me.north30.erp.base.material.dto.MaterialQueryDTO;
import me.north30.erp.base.material.entity.BaseMaterial;

/**
 * 物料主数据表 Mapper（base_material）。
 */
public interface BaseMaterialMapper extends BaseMapper<BaseMaterial> {

    /**
     * 编码唯一性判断（新增/修改守卫，修改时排除自身 ID）。
     *
     * @param materialCode 物料编码
     * @param excludeId    排除的物料 ID（新增传 null）
     * @return 编码已被其他物料占用时 true
     */
    default boolean existsByMaterialCodeExcludingId(String materialCode, Long excludeId) {
        return exists(new LambdaQueryWrapper<BaseMaterial>()
            .eq(BaseMaterial::getMaterialCode, materialCode)
            .ne(excludeId != null, BaseMaterial::getId, excludeId));
    }

    /**
     * 四要素查重取重复物料（名称 + 规格 + 品牌 + 单位，规格/品牌空值按 isNull 匹配，
     * 修改时排除自身 ID），错误提示需携带既有物料编码故返回实体。
     *
     * @param materialName 物料名称
     * @param spec         规格型号（可空）
     * @param brand        品牌（可空）
     * @param unit         计量单位
     * @param excludeId    排除的物料 ID（新增传 null）
     * @return 命中的重复物料（无则 null）
     */
    default BaseMaterial selectOneByFourElementsExcludingId(String materialName, String spec, String brand,
                                                            String unit, Long excludeId) {
        return selectOne(new LambdaQueryWrapper<BaseMaterial>()
            .eq(BaseMaterial::getMaterialName, materialName)
            .eq(StringUtils.hasText(spec), BaseMaterial::getSpec, spec)
            .isNull(!StringUtils.hasText(spec), BaseMaterial::getSpec)
            .eq(StringUtils.hasText(brand), BaseMaterial::getBrand, brand)
            .isNull(!StringUtils.hasText(brand), BaseMaterial::getBrand)
            .eq(BaseMaterial::getUnit, unit)
            .ne(excludeId != null, BaseMaterial::getId, excludeId)
            .last("LIMIT 1"));
    }

    /**
     * 预载全量物料四要素投影（material_code/material_name/spec/brand/unit，导入批量查重用）。
     *
     * @return 四要素投影列表
     */
    default List<BaseMaterial> listFourElementProjection() {
        return selectList(new LambdaQueryWrapper<BaseMaterial>()
            .select(BaseMaterial::getMaterialCode, BaseMaterial::getMaterialName,
                BaseMaterial::getSpec, BaseMaterial::getBrand, BaseMaterial::getUnit));
    }

    /**
     * 按物料编码取物料（编码唯一，LIMIT 1 兜底）。
     *
     * @param materialCode 物料编码
     * @return 物料实体（无则 null）
     */
    default BaseMaterial selectOneByMaterialCode(String materialCode) {
        return selectOne(new LambdaQueryWrapper<BaseMaterial>()
            .eq(BaseMaterial::getMaterialCode, materialCode)
            .last("LIMIT 1"));
    }

    /**
     * 分类挂载物料计数（删除分类守卫用）。
     *
     * @param categoryId 分类 ID
     * @return 挂载物料数
     */
    default Long countByCategoryId(Long categoryId) {
        return selectCount(new LambdaQueryWrapper<BaseMaterial>()
            .eq(BaseMaterial::getCategoryId, categoryId));
    }

    /**
     * 分页查询物料列表：编码/名称模糊，分类/类型/来源/状态/ABC/MRP 精确，创建时间倒序。
     *
     * @param page  分页对象（页码与条数由调用方装配）
     * @param query 查询参数
     * @return 物料分页结果
     */
    default Page<BaseMaterial> selectPageByQuery(Page<BaseMaterial> page, MaterialQueryDTO query) {
        return selectPage(page, buildListWrapper(query));
    }

    /**
     * 列表查询物料全量（导出场景）：条件同 {@link #selectPageByQuery}，创建时间倒序。
     *
     * @param query 查询参数
     * @return 物料列表
     */
    default List<BaseMaterial> listByQuery(MaterialQueryDTO query) {
        return selectList(buildListWrapper(query));
    }

    /** 构建物料列表查询条件：编码/名称模糊，分类/类型/来源/状态/ABC/MRP 精确，创建时间倒序。 */
    private LambdaQueryWrapper<BaseMaterial> buildListWrapper(MaterialQueryDTO query) {
        return new LambdaQueryWrapper<BaseMaterial>()
            .like(StringUtils.hasText(query.materialCode()), BaseMaterial::getMaterialCode, query.materialCode())
            .like(StringUtils.hasText(query.materialName()), BaseMaterial::getMaterialName, query.materialName())
            .eq(query.categoryId() != null, BaseMaterial::getCategoryId, query.categoryId())
            .eq(query.materialType() != null, BaseMaterial::getMaterialType, query.materialType())
            .eq(query.sourceType() != null, BaseMaterial::getSourceType, query.sourceType())
            .eq(query.status() != null, BaseMaterial::getStatus, query.status())
            .eq(StringUtils.hasText(query.abcClass()), BaseMaterial::getAbcClass, query.abcClass())
            .eq(query.isMrpActive() != null, BaseMaterial::getIsMrpActive, query.isMrpActive())
            .orderByDesc(BaseMaterial::getCreateTime);
    }

    
}
