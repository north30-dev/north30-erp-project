package me.north30.erp.base.supplier.controller;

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
import me.north30.erp.base.supplier.dto.SupplierCreateDTO;
import me.north30.erp.base.supplier.dto.SupplierQueryDTO;
import me.north30.erp.base.supplier.dto.SupplierStatusDTO;
import me.north30.erp.base.supplier.dto.SupplierUpdateDTO;
import me.north30.erp.base.supplier.service.SupplierApplicationService;
import me.north30.erp.base.supplier.vo.SupplierDetailVO;
import me.north30.erp.base.supplier.vo.SupplierMutationVO;
import me.north30.erp.base.supplier.vo.SupplierPerformanceVO;
import me.north30.erp.base.supplier.vo.SupplierStatusVO;
import me.north30.erp.base.supplier.vo.SupplierVO;
import me.north30.erp.common.audit.AuditLog;
import me.north30.erp.common.audit.AuditModuleEnum;
import me.north30.erp.common.audit.OperateTypeEnum;
import me.north30.erp.common.result.PageResult;
import me.north30.erp.common.result.Result;

/**
 * 供应商主数据管理接口（/api/base/suppliers，CS-02/CS-03、PUR-08，11250 号段占位）。
 * <p>骨架：端点/权限点/出入参契约先行，业务实现待 D3 W5 落地。</p>
 */
@Tag(name = "供应商主数据", description = "/api/base/suppliers，CS-02/CS-03、PUR-08")
@RestController
@RequestMapping("/api/base/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    /** 422 业务校验失败示例（body.code 携带业务错误码，GlobalExceptionHandler 统一处理） */
    private static final String BIZ_ERROR_EXAMPLE = """
        {"code": 11250, "message": "供应商 SUP0001 不存在", "data": null, "timestamp": "2026-01-01 00:00:00", "traceId": "..."}\
        """;

    private final SupplierApplicationService supplierApplicationService;

    /**
     * 供应商分页查询（base:supplier:list）。
     */
    @GetMapping
    @PreAuthorize("hasAuthority('base:supplier:list')")
    @Operation(summary = "供应商分页查询", description = "权限点 base:supplier:list；编码/名称模糊，状态/评级/供货品类精确匹配")
    public Result<PageResult<SupplierVO>> page(@ParameterObject @Valid SupplierQueryDTO query) {
        return Result.success(supplierApplicationService.page(query));
    }

    /**
     * 供应商详情（base:supplier:detail）。
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('base:supplier:detail')")
    @Operation(summary = "供应商详情", description = "权限点 base:supplier:detail；不存在返回 422/11250 号段占位；银行账号对非财务角色掩码展示")
    @ApiResponse(responseCode = "422", description = "业务校验失败（11250 号段占位：供应商不存在）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<SupplierDetailVO> detail(@PathVariable Long id) {
        return Result.success(supplierApplicationService.getDetail(id));
    }

    /**
     * 新增供应商（base:supplier:create）：编码唯一，缺省评级 C/提前期 15/绩效 0/状态 1-启用。
     */
    @PostMapping
    @PreAuthorize("hasAuthority('base:supplier:create')")
    @AuditLog(module = AuditModuleEnum.MATERIAL, operateType = OperateTypeEnum.CREATE)
    @Operation(summary = "新增供应商", description = "权限点 base:supplier:create；编码唯一（11250 号段占位），缺省评级 C、提前期 15 天、绩效总分 0、状态 1-启用")
    @ApiResponse(responseCode = "422", description = "业务校验失败（11250 号段占位：编码已存在）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<SupplierMutationVO> create(@Valid @RequestBody SupplierCreateDTO dto) {
        return Result.success(supplierApplicationService.create(dto));
    }

    /**
     * 修改供应商（base:supplier:update，部分更新 + 乐观锁，编码不可修改）。
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('base:supplier:update')")
    @AuditLog(module = AuditModuleEnum.MATERIAL, operateType = OperateTypeEnum.UPDATE)
    @Operation(summary = "修改供应商", description = "权限点 base:supplier:update；部分更新语义，null 表示不修改；编码不可修改；version 不一致返回 409/10601")
    @ApiResponse(responseCode = "422", description = "业务校验失败（11250 号段占位：供应商不存在）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    @ApiResponse(responseCode = "409", description = "乐观锁冲突（10601，version 与库内不一致）")
    public Result<SupplierMutationVO> update(@PathVariable Long id, @Valid @RequestBody SupplierUpdateDTO dto) {
        return Result.success(supplierApplicationService.update(id, dto));
    }

    /**
     * 删除供应商（base:supplier:delete，逻辑删除）。
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('base:supplier:delete')")
    @AuditLog(module = AuditModuleEnum.MATERIAL, operateType = OperateTypeEnum.DELETE)
    @Operation(summary = "删除供应商", description = "权限点 base:supplier:delete；逻辑删除；被采购单据引用的删除守卫待 D5 采购域落地后接入")
    @ApiResponse(responseCode = "422", description = "业务校验失败（11250 号段占位：供应商不存在/已被采购单据引用）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<Void> delete(@PathVariable Long id) {
        supplierApplicationService.delete(id);
        return Result.success();
    }

    /**
     * 供应商启用/停用（base:supplier:update，乐观锁）。
     */
    @PostMapping("/{id}/status")
    @PreAuthorize("hasAuthority('base:supplier:update')")
    @AuditLog(module = AuditModuleEnum.MATERIAL, operateType = OperateTypeEnum.UPDATE)
    @Operation(summary = "供应商启用/停用", description = "权限点 base:supplier:update；0-停用 1-启用，version 不一致返回 409/10601")
    @ApiResponse(responseCode = "422", description = "业务校验失败（11250 号段占位：供应商不存在/状态值非法）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    @ApiResponse(responseCode = "409", description = "乐观锁冲突（10601，version 与库内不一致）")
    public Result<SupplierStatusVO> updateStatus(@PathVariable Long id, @Valid @RequestBody SupplierStatusDTO dto) {
        return Result.success(supplierApplicationService.updateStatus(id, dto));
    }

    /**
     * 供应商绩效查询（base:supplier:performance，D5 采购域 PUR-08 预留）。
     */
    @GetMapping("/{id}/performance")
    @PreAuthorize("hasAuthority('base:supplier:performance')")
    @Operation(summary = "供应商绩效查询", description = "权限点 base:supplier:performance；评级/交货提前期/最近月度绩效总分，为 D5 采购域（PUR-08）下单展示排序预留")
    @ApiResponse(responseCode = "422", description = "业务校验失败（11250 号段占位：供应商不存在）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<SupplierPerformanceVO> performance(@PathVariable Long id) {
        return Result.success(supplierApplicationService.getPerformance(id));
    }
}
