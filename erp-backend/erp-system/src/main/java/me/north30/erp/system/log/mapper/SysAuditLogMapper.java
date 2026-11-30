package me.north30.erp.system.log.mapper;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import me.north30.erp.system.log.dto.AuditLogQueryDTO;
import me.north30.erp.system.log.entity.SysAuditLog;
import org.springframework.util.StringUtils;

/**
 * 审计日志表 Mapper（只增不改不删）。
 */
public interface SysAuditLogMapper extends BaseMapper<SysAuditLog> {

    /**
     * 分页查询审计日志：单据号/操作人模糊、模块/业务类型/操作类型/结果精确、操作时间区间
     * （起点含、终点不含，均可选），按操作时间、id 倒序排列。
     * <p>分页列表显式裁剪 before_json/after_json 大字段，仅详情接口返回全量列。</p>
     *
     * @param page      分页对象（页码与条数由调用方装配）
     * @param query     审计日志分页查询参数
     * @param timeStart 操作时间区间起点（含，可为 null）
     * @param timeEnd   操作时间区间终点（不含，可为 null）
     * @return 审计日志分页结果
     */
    default Page<SysAuditLog> selectPageByQuery(Page<SysAuditLog> page, AuditLogQueryDTO query,
                                                LocalDateTime timeStart, LocalDateTime timeEnd) {
        LambdaQueryWrapper<SysAuditLog> wrapper = new LambdaQueryWrapper<SysAuditLog>()
            .select(SysAuditLog::getId, SysAuditLog::getModule, SysAuditLog::getBizType,
                SysAuditLog::getBizCode, SysAuditLog::getOperateType, SysAuditLog::getOperateDesc,
                SysAuditLog::getOperateBy, SysAuditLog::getOperateTime, SysAuditLog::getOperateIp,
                SysAuditLog::getRequestUri, SysAuditLog::getRequestMethod, SysAuditLog::getResultStatus,
                SysAuditLog::getErrorCode, SysAuditLog::getErrorMessage, SysAuditLog::getCostTime,
                SysAuditLog::getTraceId)
            .like(StringUtils.hasText(query.bizCode()), SysAuditLog::getBizCode, query.bizCode())
            .eq(StringUtils.hasText(query.module()), SysAuditLog::getModule, query.module())
            .eq(StringUtils.hasText(query.bizType()), SysAuditLog::getBizType, query.bizType())
            .eq(StringUtils.hasText(query.operateType()), SysAuditLog::getOperateType, query.operateType())
            .like(StringUtils.hasText(query.operateBy()), SysAuditLog::getOperateBy, query.operateBy())
            .eq(query.resultStatus() != null, SysAuditLog::getResultStatus, query.resultStatus())
            .orderByDesc(SysAuditLog::getOperateTime)
            .orderByDesc(SysAuditLog::getId)
            .ge(timeStart != null, SysAuditLog::getOperateTime, timeStart)
            .lt(timeEnd != null, SysAuditLog::getOperateTime, timeEnd);
        return selectPage(page, wrapper);
    }
}
