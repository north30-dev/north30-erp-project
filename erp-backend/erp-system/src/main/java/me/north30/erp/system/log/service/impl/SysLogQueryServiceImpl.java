package me.north30.erp.system.log.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.north30.erp.common.result.PageResult;
import me.north30.erp.common.util.DateTimeFormatUtil;
import me.north30.erp.common.util.QueryGuardUtil;
import me.north30.erp.system.log.dto.AuditLogQueryDTO;
import me.north30.erp.system.log.dto.LoginLogQueryDTO;
import me.north30.erp.system.log.entity.SysAuditLog;
import me.north30.erp.system.log.entity.SysLoginLog;
import me.north30.erp.system.common.enums.SystemErrorCode;
import me.north30.erp.system.log.converter.AuditLogConverter;
import me.north30.erp.system.log.converter.LoginLogConverter;
import me.north30.erp.system.log.mapper.SysAuditLogMapper;
import me.north30.erp.system.log.mapper.SysLoginLogMapper;
import me.north30.erp.system.log.service.SysLogQueryService;
import me.north30.erp.system.log.strategy.AuditLogDiffStrategy;
import me.north30.erp.system.log.vo.AuditLogVO;
import me.north30.erp.system.log.vo.LoginLogVO;
import me.north30.erp.system.common.util.PageParamResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 日志查询服务实现：审计日志与登录日志均为单表查询，统一走 LambdaQueryWrapper（接口文档 5.8/5.9）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysLogQueryServiceImpl implements SysLogQueryService {

    private final SysAuditLogMapper sysAuditLogMapper;
    private final SysLoginLogMapper sysLoginLogMapper;
    private final AuditLogConverter auditLogConverter;
    private final LoginLogConverter loginLogConverter;
    private final AuditLogDiffStrategy auditLogDiffStrategy;
    private final PageParamResolver pageParamResolver;

    @Override
    @Transactional(readOnly = true)
    public PageResult<AuditLogVO> pageAuditLogs(AuditLogQueryDTO query) {
        long pageNum = pageParamResolver.normalizePageNumStrict(query.pageNum());
        long pageSize = pageParamResolver.normalizePageSizeStrict(query.pageSize());
        // 时间区间起点含、终点不含；分页列表裁剪掉 before_json/after_json 大字段的显式列清单在 Mapper 内
        LocalDateTime timeStart = DateTimeFormatUtil.parseQueryTime(query.startTime(), false);
        LocalDateTime timeEnd = DateTimeFormatUtil.parseQueryTime(query.endTime(), true);
        Page<SysAuditLog> page = sysAuditLogMapper.selectPageByQuery(new Page<>(pageNum, pageSize), query,
            timeStart, timeEnd);
        List<AuditLogVO> list = page.getRecords().stream().map(auditLogConverter::toVO).toList();
        return PageResult.of(page.getTotal(), pageNum, pageSize, list);
    }

    @Override
    @Transactional(readOnly = true)
    public AuditLogVO getAuditLogDetail(Long id) {
        SysAuditLog entity = QueryGuardUtil.requirePresent(sysAuditLogMapper.selectById(id),
            SystemErrorCode.AUDIT_LOG_NOT_FOUND);
        AuditLogVO detail = auditLogConverter.toVO(entity);
        return detail.withDiffFields(auditLogDiffStrategy.resolveDiffFields(detail.beforeJson(), detail.afterJson()));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<LoginLogVO> pageLoginLogs(LoginLogQueryDTO query) {
        long pageNum = pageParamResolver.normalizePageNumStrict(query.pageNum());
        long pageSize = pageParamResolver.normalizePageSizeStrict(query.pageSize());
        // 时间区间起点含、终点不含
        LocalDateTime timeStart = DateTimeFormatUtil.parseQueryTime(query.startTime(), false);
        LocalDateTime timeEnd = DateTimeFormatUtil.parseQueryTime(query.endTime(), true);
        Page<SysLoginLog> page = sysLoginLogMapper.selectPageByQuery(new Page<>(pageNum, pageSize), query,
            timeStart, timeEnd);
        List<LoginLogVO> list = page.getRecords().stream().map(loginLogConverter::toVO).toList();
        return PageResult.of(page.getTotal(), pageNum, pageSize, list);
    }
}
