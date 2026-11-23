package me.north30.erp.system.config.mapper;

import java.util.Collection;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.north30.erp.system.config.entity.SysConfig;

/**
 * 系统参数表 Mapper。
 */
public interface SysConfigMapper extends BaseMapper<SysConfig> {

    default List<SysConfig> listEnabledByKeys(Collection<String> configKeys) {
        return selectList(new LambdaQueryWrapper<SysConfig>()
            .in(SysConfig::getConfigKey, configKeys)
            .eq(SysConfig::getStatus, 1));
    }    

    default Long countByConfigKey(String configKey) {
        return selectCount(new LambdaQueryWrapper<SysConfig>()
            .eq(SysConfig::getConfigKey, configKey));
    }

    default SysConfig selectOneEnabledByConfigKey(String configKey) {
        return selectOne(new LambdaQueryWrapper<SysConfig>()
            .eq(SysConfig::getConfigKey, configKey)
            .eq(SysConfig::getStatus, 1)
            .last("LIMIT 1"));
    }
}
