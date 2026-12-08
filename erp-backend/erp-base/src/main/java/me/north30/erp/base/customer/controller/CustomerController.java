package me.north30.erp.base.customer.controller;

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
import me.north30.erp.base.customer.dto.CustomerCreateDTO;
import me.north30.erp.base.customer.dto.CustomerQueryDTO;
import me.north30.erp.base.customer.dto.CustomerStatusDTO;
import me.north30.erp.base.customer.dto.CustomerUpdateDTO;
import me.north30.erp.base.customer.service.CustomerApplicationService;
import me.north30.erp.base.customer.vo.CustomerCreditVO;
import me.north30.erp.base.customer.vo.CustomerDetailVO;
import me.north30.erp.base.customer.vo.CustomerMutationVO;
import me.north30.erp.base.customer.vo.CustomerStatusVO;
import me.north30.erp.base.customer.vo.CustomerVO;
import me.north30.erp.common.audit.AuditLog;
import me.north30.erp.common.audit.AuditModuleEnum;
import me.north30.erp.common.audit.OperateTypeEnum;
import me.north30.erp.common.result.PageResult;
import me.north30.erp.common.result.Result;

/**
 * 客户主数据管理接口（/api/base/customers，客户域 CS-01/CS-03）。
 * <p>骨架期仅定义接口契约：权限点、审计注解与 Swagger 文档齐备，方法体直接返回
 * 统一响应；业务实现由应用服务层 D3 W5 落地。审计枚举暂无客户模块，
 * 统一沿用 MATERIAL。</p>
 */
@Tag(name = "客户主数据", description = "/api/base/customers，客户域 CS-01/CS-03")
@RestController
@RequestMapping("/api/base/customers")
@RequiredArgsConstructor
public class CustomerController {

    /** 422 业务校验失败示例（body.code 携带业务错误码，GlobalExceptionHandler 统一处理；11201 为客户域占位号段） */
    private static final String BIZ_ERROR_EXAMPLE = """
        {"code": 11201, "message": "客户 CUS0001 不存在", "data": null, "timestamp": "2026-01-01 00:00:00", "traceId": "..."}\
        """;

    private final CustomerApplicationService customerApplicationService;

    /**
     * 客户分页查询（base:customer:list）。
     */
    @GetMapping
    @PreAuthorize("hasAuthority('base:customer:list')")
    @Operation(summary = "客户分页查询", description = "权限点 base:customer:list；编码/名称模糊，状态/地区/客户等级精确匹配")
    public Result<PageResult<CustomerVO>> page(@ParameterObject @Valid CustomerQueryDTO query) {
        return Result.success(customerApplicationService.page(query));
    }

    /**
     * 客户详情（base:customer:detail）。
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('base:customer:detail')")
    @Operation(summary = "客户详情", description = "权限点 base:customer:detail；银行账号非财务角色掩码展示；不存在返回 422/11201 号段占位")
    @ApiResponse(responseCode = "422", description = "业务校验失败（11201 号段占位：客户不存在）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<CustomerDetailVO> detail(@PathVariable Long id) {
        return Result.success(customerApplicationService.getDetail(id));
    }

    /**
     * 新增客户（base:customer:create）：编码唯一守卫，初始状态 1-启用。
     */
    @PostMapping
    @PreAuthorize("hasAuthority('base:customer:create')")
    @AuditLog(module = AuditModuleEnum.MATERIAL, operateType = OperateTypeEnum.CREATE)
    @Operation(summary = "新增客户", description = "权限点 base:customer:create；编码唯一（11201 号段占位），初始状态 1-启用；信用额度缺省 0、信用期限缺省 60")
    @ApiResponse(responseCode = "422", description = "业务校验失败（11201 号段占位：编码已存在/参数非法）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<CustomerMutationVO> create(@Valid @RequestBody CustomerCreateDTO dto) {
        return Result.success(customerApplicationService.create(dto));
    }

    /**
     * 修改客户（base:customer:update，乐观锁）。
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('base:customer:update')")
    @AuditLog(module = AuditModuleEnum.MATERIAL, operateType = OperateTypeEnum.UPDATE)
    @Operation(summary = "修改客户", description = "权限点 base:customer:update；部分更新语义，null 表示不修改；客户编码不可修改；version 不一致返回 409/10601")
    @ApiResponse(responseCode = "422", description = "业务校验失败（11201 号段占位：客户不存在/参数非法）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    @ApiResponse(responseCode = "409", description = "乐观锁冲突（10601，version 与库内不一致）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<CustomerMutationVO> update(@PathVariable Long id, @Valid @RequestBody CustomerUpdateDTO dto) {
        return Result.success(customerApplicationService.update(id, dto));
    }

    /**
     * 删除客户（base:customer:delete，逻辑删除）。
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('base:customer:delete')")
    @AuditLog(module = AuditModuleEnum.MATERIAL, operateType = OperateTypeEnum.DELETE)
    @Operation(summary = "删除客户", description = "权限点 base:customer:delete；逻辑删除；不存在返回 422/11201 号段占位")
    @ApiResponse(responseCode = "422", description = "业务校验失败（11201 号段占位：客户不存在）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<Void> delete(@PathVariable Long id) {
        customerApplicationService.delete(id);
        return Result.success();
    }

    /**
     * 客户启用/停用（base:customer:update，状态机 + 乐观锁）。
     */
    @PostMapping("/{id}/status")
    @PreAuthorize("hasAuthority('base:customer:update')")
    @AuditLog(module = AuditModuleEnum.MATERIAL, operateType = OperateTypeEnum.UPDATE)
    @Operation(summary = "客户启用/停用", description = "权限点 base:customer:update；状态机 0-停用/1-启用，同值流转幂等；乐观锁 version 不一致返回 409/10601")
    @ApiResponse(responseCode = "422", description = "业务校验失败（11201 号段占位：客户不存在/状态非法）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    @ApiResponse(responseCode = "409", description = "乐观锁冲突（10601，version 与库内不一致）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<CustomerStatusVO> updateStatus(@PathVariable Long id, @Valid @RequestBody CustomerStatusDTO dto) {
        return Result.success(customerApplicationService.updateStatus(id, dto));
    }

    /**
     * 客户信用信息（base:customer:credit，授信口径 CS-03）。
     */
    @GetMapping("/{id}/credit")
    @PreAuthorize("hasAuthority('base:customer:credit')")
    @Operation(summary = "客户信用信息", description = "权限点 base:customer:credit；返回信用额度/信用期限（授信口径，CS-03 与销售信用管控用）；不存在返回 422/11201 号段占位")
    @ApiResponse(responseCode = "422", description = "业务校验失败（11201 号段占位：客户不存在）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<CustomerCreditVO> getCredit(@PathVariable Long id) {
        return Result.success(customerApplicationService.getCredit(id));
    }
}
