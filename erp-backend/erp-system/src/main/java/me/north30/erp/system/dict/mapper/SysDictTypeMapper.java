package me.north30.erp.system.dict.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.north30.erp.system.dict.entity.SysDictType;

/**
 * 字典类型表 Mapper。
 */
public interface SysDictTypeMapper extends BaseMapper<SysDictType> {

    default SysDictType selectOneByDictType(String dictType) {
        return selectOne(new LambdaQueryWrapper<SysDictType>()
            .eq(SysDictType::getDictType, dictType));
    }

    default Long countByDictType(String dictType) {
        return selectCount(new LambdaQueryWrapper<SysDictType>()
            .eq(SysDictType::getDictType, dictType));
    }
}
