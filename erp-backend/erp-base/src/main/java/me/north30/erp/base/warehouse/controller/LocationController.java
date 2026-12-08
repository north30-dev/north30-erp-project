package me.north30.erp.base.warehouse.controller;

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
import me.north30.erp.base.warehouse.dto.LocationCreateDTO;
import me.north30.erp.base.warehouse.dto.LocationQueryDTO;
import me.north30.erp.base.warehouse.dto.LocationUpdateDTO;
import me.north30.erp.base.warehouse.service.LocationApplicationService;
import me.north30.erp.base.warehouse.vo.LocationMutationVO;
import me.north30.erp.base.warehouse.vo.LocationVO;
import me.north30.erp.common.audit.AuditLog;
import me.north30.erp.common.audit.AuditModuleEnum;
import me.north30.erp.common.audit.OperateTypeEnum;
import me.north30.erp.common.result.PageResult;
import me.north30.erp.common.result.Result;

/**
 * 库位主数据管理接口（/api/base/locations，INV-01）。
 * <p>业务约定：库位编码仓库内唯一（warehouse_id + location_code）；所属仓库须已存在；
 * 修改携带乐观锁 version，不一致返回 409/10601；
 * 删除前库存引用校验为 D4 预留桩（引用计数未落地前恒为 0）。</p>
 * <p>审计枚举暂无库存基础模块，@AuditLog 模块统一沿用 MATERIAL。</p>
 */
@Tag(name = "库位主数据", description = "/api/base/locations，INV-01")
@RestController
@RequestMapping("/api/base/locations")
@RequiredArgsConstructor
public class LocationController {

    /** 422 业务校验失败示例（body.code 携带业务错误码，GlobalExceptionHandler 统一处理） */
    private static final String BIZ_ERROR_EXAMPLE = """
        {"code": 11001, "message": "库位编码 YL-A-01 在该仓库下已存在", "data": null, "timestamp": "2026-01-01 00:00:00", "traceId": "..."}\
        """;

    private final LocationApplicationService locationApplicationService;

    /**
     * 库位分页查询（base:location:list）。
     */
    @GetMapping
    @PreAuthorize("hasAuthority('base:location:list')")
    @Operation(summary = "库位分页查询", description = "权限点 base:location:list；仓库/状态精确，编码/名称模糊匹配，创建时间倒序")
    public Result<PageResult<LocationVO>> page(@ParameterObject @Valid LocationQueryDTO query) {
        return Result.success(locationApplicationService.page(query));
    }

    /**
     * 新增库位（base:location:create）。
     */
    @PostMapping
    @PreAuthorize("hasAuthority('base:location:create')")
    @AuditLog(module = AuditModuleEnum.MATERIAL, operateType = OperateTypeEnum.CREATE)
    @Operation(summary = "新增库位", description = "权限点 base:location:create；所属仓库须已存在，库位编码仓库内唯一（warehouse_id + location_code），初始状态 1-启用")
    @ApiResponse(responseCode = "422", description = "业务校验失败（仓库不存在/库位编码重复等）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<LocationMutationVO> create(@Valid @RequestBody LocationCreateDTO dto) {
        return Result.success(locationApplicationService.create(dto));
    }

    /**
     * 修改库位（base:location:update，乐观锁）。
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('base:location:update')")
    @AuditLog(module = AuditModuleEnum.MATERIAL, operateType = OperateTypeEnum.UPDATE)
    @Operation(summary = "修改库位", description = "权限点 base:location:update；部分更新语义，null 表示不修改；库位编码不可修改；version 不一致返回 409/10601")
    @ApiResponse(responseCode = "422", description = "业务校验失败（库位不存在等）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    @ApiResponse(responseCode = "409", description = "乐观锁冲突（10601，version 与库内不一致）")
    public Result<LocationMutationVO> update(@PathVariable Long id, @Valid @RequestBody LocationUpdateDTO dto) {
        return Result.success(locationApplicationService.update(id, dto));
    }

    /**
     * 删除库位（base:location:delete，逻辑删除）。
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('base:location:delete')")
    @AuditLog(module = AuditModuleEnum.MATERIAL, operateType = OperateTypeEnum.DELETE)
    @Operation(summary = "删除库位", description = "权限点 base:location:delete；逻辑删除；删除前库存引用校验为 D4 预留桩")
    @ApiResponse(responseCode = "422", description = "业务校验失败（库位不存在/已被库存引用等）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<Void> delete(@PathVariable Long id) {
        locationApplicationService.delete(id);
        return Result.success();
    }
}
