package me.north30.erp.base.material.strategy;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import me.north30.erp.base.material.dto.MaterialCodeMapQueryDTO;
import me.north30.erp.base.material.dto.MaterialQueryDTO;
import me.north30.erp.base.material.entity.BaseMaterial;
import me.north30.erp.base.material.entity.BaseMaterialCodeMap;
import me.north30.erp.base.material.mapper.BaseMaterialCodeMapMapper;
import me.north30.erp.base.material.mapper.BaseMaterialMapper;
import me.north30.erp.common.constant.PageConstants;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 物料查询策略：物料/旧码映射分页查询与分页参数归一（IO 类，注入本域 Mapper）。
 * <p>查询条件构造已收口至对应 Mapper 的 default 方法
 * （{@link BaseMaterialMapper#selectPageByQuery} / {@link BaseMaterialMapper#listByQuery} /
 * {@link BaseMaterialCodeMapMapper#selectPageByQuery}），本类只负责分页装配。</p>
 * <p>注意：接口文档 6.2.1 的 categoryId 筛选语义为"含下级"，其展开依赖分类域
 * 提供后代 ID 批量查询最小接口，本期跨域契约未覆盖，暂按精确匹配落地（偏差见任务报告）。</p>
 */
@Component
@RequiredArgsConstructor
public class MaterialQueryStrategy {

    private final BaseMaterialMapper materialMapper;
    private final BaseMaterialCodeMapMapper codeMapMapper;

    /**
     * 物料分页查询（创建时间倒序）。
     *
     * @param query 查询参数
     * @return 物料分页结果
     */
    public Page<BaseMaterial> pageMaterials(MaterialQueryDTO query) {
        return materialMapper.selectPageByQuery(
            new Page<>(resolvePageNum(query.pageNum()), resolvePageSize(query.pageSize())), query);
    }

    /**
     * 物料列表查询（导出全量，创建时间倒序）。
     *
     * @param query 查询参数
     * @return 物料列表
     */
    public List<BaseMaterial> listMaterials(MaterialQueryDTO query) {
        return materialMapper.listByQuery(query);
    }

    /**
     * 旧码映射分页查询（迁移时间倒序）。
     *
     * @param query 查询参数
     * @return 旧码映射分页结果
     */
    public Page<BaseMaterialCodeMap> pageCodeMaps(MaterialCodeMapQueryDTO query) {
        return codeMapMapper.selectPageByQuery(
            new Page<>(resolvePageNum(query.pageNum()), resolvePageSize(query.pageSize())), query);
    }

    /**
     * 分页页码归一：缺省第 1 页（防御二层，HTTP 层已有 @Min(1) 校验）。
     *
     * @param pageNum 入参页码
     * @return 归一后页码
     */
    public int resolvePageNum(Integer pageNum) {
        if (pageNum == null || pageNum < 1) {
            return PageConstants.DEFAULT_PAGE_NUM;
        }
        return pageNum;
    }

    /**
     * 每页条数归一：缺省 20 条、上限按 PageConstants.MAX_PAGE_SIZE 截断（绕过 HTTP 直调兜底）。
     *
     * @param pageSize 入参每页条数
     * @return 归一后每页条数
     */
    public int resolvePageSize(Integer pageSize) {
        if (pageSize == null || pageSize < 1) {
            return PageConstants.DEFAULT_PAGE_SIZE;
        }
        return Math.min(pageSize, PageConstants.MAX_PAGE_SIZE);
    }
}
