package me.north30.erp.system.log.converter;

import me.north30.erp.system.log.entity.SysLoginLog;
import me.north30.erp.system.log.vo.LoginLogVO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

/**
 * 登录日志域对象转换器（MapStruct 编译期生成，全项目唯一转换方案）。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface LoginLogConverter {

    /**
     * 登录日志实体 → VO。
     */
    LoginLogVO toVO(SysLoginLog entity);
}
