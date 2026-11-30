package me.north30.erp.system.config.mapper;

import java.util.Collection;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import me.north30.erp.system.config.dto.ConfigQueryDTO;
import me.north30.erp.system.config.entity.SysConfig;
import org.springframework.util.StringUtils;

/**
 * 系统参数表 Mapper。
 */
public interface SysConfigMapper extends BaseMapper<SysConfig> {

    /**
     * 分页查询系统参数：键名/名称模糊、分组与状态精确（条件均可选），按 id 升序排列。
     *
     * @param page  分页对象（页码与条数由调用方装配）
     * @param query 系统参数分页查询参数
     * @return 系统参数分页结果
     */
    default Page<SysConfig> selectPageByQuery(Page<SysConfig> page, ConfigQueryDTO query) {
        return selectPage(page, new LambdaQueryWrapper<SysConfig>()
            .like(StringUtils.hasText(query.configKey()), SysConfig::getConfigKey, query.configKey())
            .like(StringUtils.hasText(query.configName()), SysConfig::getConfigName, query.configName())
            .eq(StringUtils.hasText(query.configGroup()), SysConfig::getConfigGroup, query.configGroup())
            .eq(query.status() != null, SysConfig::getStatus, query.status())
            .orderByAsc(SysConfig::getId));
    }

    default List<SysConfig> listEnabledByKeys(Collection<String> configKeys) {
        return selectList(new LambdaQueryWrapper<SysConfig>()
            .in(SysConfig::getConfigKey, configKeys)
            .eq(SysConfig::getStatus, 1));
    }    

    default boolean existsByConfigKey(String configKey) {
        return exists(new LambdaQueryWrapper<SysConfig>()
            .eq(SysConfig::getConfigKey, configKey));
    }

    default SysConfig selectOneEnabledByConfigKey(String configKey) {
        return selectOne(new LambdaQueryWrapper<SysConfig>()
            .eq(SysConfig::getConfigKey, configKey)
            .eq(SysConfig::getStatus, 1)
            .last("LIMIT 1"));
    }
}
