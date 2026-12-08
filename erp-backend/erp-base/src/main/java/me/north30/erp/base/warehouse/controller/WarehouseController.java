package me.north30.erp.base.warehouse.controller;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.north30.erp.base.warehouse.dto.WarehouseCreateDTO;
import me.north30.erp.base.warehouse.dto.WarehouseQueryDTO;
import me.north30.erp.base.warehouse.dto.WarehouseUpdateDTO;
import me.north30.erp.base.warehouse.service.WarehouseApplicationService;
import me.north30.erp.base.warehouse.vo.WarehouseMutationVO;
import me.north30.erp.base.warehouse.vo.WarehouseVO;
import me.north30.erp.common.audit.AuditLog;
import me.north30.erp.common.audit.AuditModuleEnum;
import me.north30.erp.common.audit.OperateTypeEnum;
import me.north30.erp.common.result.Result;

/**
 * 仓库主数据管理接口（/api/base/warehouses，INV-01）。
 * <p>业务约定：仓库编码全局唯一；修改携带乐观锁 version，不一致返回 409/10601；
 * 删除前库存引用校验为 D4 预留桩（引用计数未落地前恒为 0）。</p>
 * <p>审计枚举暂无库存基础模块，@AuditLog 模块统一沿用 MATERIAL。</p>
 */
@Tag(name = "仓库主数据", description = "/api/base/warehouses，INV-01")
@RestController
@RequestMapping("/api/base/warehouses")
@RequiredArgsConstructor
public class WarehouseController {

    /** 422 业务校验失败示例（body.code 携带业务错误码，GlobalExceptionHandler 统一处理） */
    private static final String BIZ_ERROR_EXAMPLE = """
        {"code": 11001, "message": "仓库编码 WH001 已存在", "data": null, "timestamp": "2026-01-01 00:00:00", "traceId": "..."}\
        """;

    private final WarehouseApplicationService warehouseApplicationService;

    /**
     * 仓库列表查询（不翻页，base:warehouse:list）。
     */
    @GetMapping
    @PreAuthorize("hasAuthority('base:warehouse:list')")
    @Operation(summary = "仓库列表查询", description = "权限点 base:warehouse:list；编码/名称模糊，类型/状态精确匹配，列表查询不翻页")
    public Result<List<WarehouseVO>> list(@ParameterObject @Valid WarehouseQueryDTO query) {
        return Result.success(warehouseApplicationService.list(query));
    }

    /**
     * 新增仓库（base:warehouse:create）。
     */
    @PostMapping
    @PreAuthorize("hasAuthority('base:warehouse:create')")
    @AuditLog(module = AuditModuleEnum.MATERIAL, operateType = OperateTypeEnum.CREATE)
    @Operation(summary = "新增仓库", description = "权限点 base:warehouse:create；仓库编码全局唯一，默认仓互斥，初始状态 1-启用")
    @ApiResponse(responseCode = "422", description = "业务校验失败（仓库编码已存在等）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<WarehouseMutationVO> create(@Valid @RequestBody WarehouseCreateDTO dto) {
        return Result.success(warehouseApplicationService.create(dto));
    }

    /**
     * 修改仓库（base:warehouse:update，乐观锁）。
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('base:warehouse:update')")
    @AuditLog(module = AuditModuleEnum.MATERIAL, operateType = OperateTypeEnum.UPDATE)
    @Operation(summary = "修改仓库", description = "权限点 base:warehouse:update；部分更新语义，null 表示不修改；仓库编码不可修改；version 不一致返回 409/10601")
    @ApiResponse(responseCode = "422", description = "业务校验失败（仓库不存在等）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    @ApiResponse(responseCode = "409", description = "乐观锁冲突（10601，version 与库内不一致）")
    public Result<WarehouseMutationVO> update(@PathVariable Long id, @Valid @RequestBody WarehouseUpdateDTO dto) {
        return Result.success(warehouseApplicationService.update(id, dto));
    }

    /**
     * 删除仓库（base:warehouse:delete，逻辑删除）。
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('base:warehouse:delete')")
    @AuditLog(module = AuditModuleEnum.MATERIAL, operateType = OperateTypeEnum.DELETE)
    @Operation(summary = "删除仓库", description = "权限点 base:warehouse:delete；逻辑删除；删除前校验仓库下无库位、无库存引用（D4 预留桩）")
    @ApiResponse(responseCode = "422", description = "业务校验失败（仓库不存在/已被库位或库存引用等）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<Void> delete(@PathVariable Long id) {
        warehouseApplicationService.delete(id);
        return Result.success();
    }
}
