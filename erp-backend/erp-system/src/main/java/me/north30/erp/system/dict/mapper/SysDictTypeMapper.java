package me.north30.erp.system.dict.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import me.north30.erp.system.dict.dto.DictTypeQueryDTO;
import me.north30.erp.system.dict.entity.SysDictType;
import org.springframework.util.StringUtils;

/**
 * 字典类型表 Mapper。
 */
public interface SysDictTypeMapper extends BaseMapper<SysDictType> {

    default SysDictType selectOneByDictType(String dictType) {
        return selectOne(new LambdaQueryWrapper<SysDictType>()
            .eq(SysDictType::getDictType, dictType));
    }

    default boolean existsByDictType(String dictType) {
        return exists(new LambdaQueryWrapper<SysDictType>()
            .eq(SysDictType::getDictType, dictType));
    }

    /**
     * 分页查询字典类型：类型编码/名称模糊、状态可选，按 id 升序排列。
     *
     * @param page  分页对象（页码与条数由调用方装配）
     * @param query 字典类型分页查询参数
     * @return 字典类型分页结果
     */
    default Page<SysDictType> selectPageByQuery(Page<SysDictType> page, DictTypeQueryDTO query) {
        return selectPage(page, new LambdaQueryWrapper<SysDictType>()
            .like(StringUtils.hasText(query.dictType()), SysDictType::getDictType, query.dictType())
            .like(StringUtils.hasText(query.dictName()), SysDictType::getDictName, query.dictName())
            .eq(query.status() != null, SysDictType::getStatus, query.status())
            .orderByAsc(SysDictType::getId));
    }
}
