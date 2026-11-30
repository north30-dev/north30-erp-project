package me.north30.erp.system.dict.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import me.north30.erp.system.dict.dto.DictItemQueryDTO;
import me.north30.erp.system.dict.entity.SysDictItem;
import org.springframework.util.StringUtils;

/**
 * 字典项表 Mapper。
 */
public interface SysDictItemMapper extends BaseMapper<SysDictItem> {

    /**
     * 分页查询字典项：类型 + 语言精确、状态可选，按 itemSort、id 升序排列。
     *
     * @param page  分页对象（页码与条数由调用方装配）
     * @param query 字典项分页查询参数
     * @param lang  语言编码（缺省归一由调用方处理）
     * @return 字典项分页结果
     */
    default Page<SysDictItem> selectPageByQuery(Page<SysDictItem> page, DictItemQueryDTO query, String lang) {
        return selectPage(page, new LambdaQueryWrapper<SysDictItem>()
            .eq(SysDictItem::getDictType, query.dictType())
            .eq(SysDictItem::getLang, lang)
            .eq(query.status() != null, SysDictItem::getStatus, query.status())
            .orderByAsc(SysDictItem::getItemSort)
            .orderByAsc(SysDictItem::getId));
    }

    default boolean existsByDictTypeAndItemValueAndLang(String dictType, String itemValue, String lang) {
        return exists(new LambdaQueryWrapper<SysDictItem>()
            .eq(SysDictItem::getDictType, dictType)
            .eq(SysDictItem::getItemValue, itemValue)
            .eq(SysDictItem::getLang, lang));
    }

    default Long countByDictType(String dictType) {
        return selectCount(new LambdaQueryWrapper<SysDictItem>()
            .eq(SysDictItem::getDictType, dictType));
    }

    default boolean existsEnabledByDictTypeAndItemValueAndLang(String dictType, String itemValue, String lang) {
        return exists(new LambdaQueryWrapper<SysDictItem>()
            .eq(SysDictItem::getDictType, dictType)
            .eq(SysDictItem::getItemValue, itemValue)
            .eq(SysDictItem::getLang, lang)
            .eq(SysDictItem::getStatus, 1));
    }

    default List<SysDictItem> listByDictType(String dictType, String lang) {
        return selectList(new LambdaQueryWrapper<SysDictItem>()
            .eq(SysDictItem::getDictType, dictType)
            .eq(SysDictItem::getLang, lang));
    }

    /**
     * 查询同分组（dictType + lang）字典项并按显示顺序排序（itemSort、id 升序），
     * 供排序相邻交换场景使用（与 {@link #listByDictType} 的区别在于显式排序）。
     */
    default List<SysDictItem> listByDictTypeAndLang(String dictType, String lang) {
        return selectList(new LambdaQueryWrapper<SysDictItem>()
            .eq(SysDictItem::getDictType, dictType)
            .eq(SysDictItem::getLang, lang)
            .orderByAsc(SysDictItem::getItemSort)
            .orderByAsc(SysDictItem::getId));
    }

    /**
     * 查询分组内启用字典项（dictType + lang + status=1），按显示顺序排序，供下拉选项渲染。
     */
    default List<SysDictItem> listEnabledByDictTypeAndLang(String dictType, String lang) {
        return selectList(new LambdaQueryWrapper<SysDictItem>()
            .eq(SysDictItem::getDictType, dictType)
            .eq(SysDictItem::getLang, lang)
            .eq(SysDictItem::getStatus, 1)
            .orderByAsc(SysDictItem::getItemSort)
            .orderByAsc(SysDictItem::getId));
    }
}
