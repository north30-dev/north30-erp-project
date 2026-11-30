package me.north30.erp.system.log.mapper;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import me.north30.erp.system.log.dto.LoginLogQueryDTO;
import me.north30.erp.system.log.entity.SysLoginLog;
import org.springframework.util.StringUtils;

/**
 * 登录日志表 Mapper。
 */
public interface SysLoginLogMapper extends BaseMapper<SysLoginLog> {

    /**
     * 分页查询登录日志：用户名模糊、事件类型/结果精确、事件时间区间（起点含、终点不含，均可选），
     * 按登录时间、id 倒序排列。
     *
     * @param page      分页对象（页码与条数由调用方装配）
     * @param query     登录日志分页查询参数
     * @param timeStart 事件时间区间起点（含，可为 null）
     * @param timeEnd   事件时间区间终点（不含，可为 null）
     * @return 登录日志分页结果
     */
    default Page<SysLoginLog> selectPageByQuery(Page<SysLoginLog> page, LoginLogQueryDTO query,
                                                LocalDateTime timeStart, LocalDateTime timeEnd) {
        return selectPage(page, new LambdaQueryWrapper<SysLoginLog>()
            .like(StringUtils.hasText(query.username()), SysLoginLog::getUsername, query.username())
            .eq(query.loginType() != null, SysLoginLog::getLoginType, query.loginType())
            .eq(query.resultStatus() != null, SysLoginLog::getResultStatus, query.resultStatus())
            .orderByDesc(SysLoginLog::getLoginTime)
            .orderByDesc(SysLoginLog::getId)
            .ge(timeStart != null, SysLoginLog::getLoginTime, timeStart)
            .lt(timeEnd != null, SysLoginLog::getLoginTime, timeEnd));
    }
}
