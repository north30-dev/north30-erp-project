package me.north30.erp.system.dict.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.north30.erp.system.dict.entity.SysDictItem;

/**
 * 字典项表 Mapper。
 */
public interface SysDictItemMapper extends BaseMapper<SysDictItem> {

    default Long count(String dictType, String itemValue, String lang) {
        return selectCount(new LambdaQueryWrapper<SysDictItem>()
            .eq(SysDictItem::getDictType, dictType)
            .eq(SysDictItem::getItemValue, itemValue)
            .eq(SysDictItem::getLang, lang));
    }

    default Long countByDictType(String dictType) {
        return selectCount(new LambdaQueryWrapper<SysDictItem>()
            .eq(SysDictItem::getDictType, dictType));
    }

    default Long countEnabled(String dictType, String itemValue, String lang) {
        return selectCount(new LambdaQueryWrapper<SysDictItem>()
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
    
}
