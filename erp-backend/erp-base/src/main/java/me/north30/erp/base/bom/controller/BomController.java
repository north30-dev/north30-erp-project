package me.north30.erp.base.bom.controller;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.north30.erp.base.bom.dto.BomApproveDTO;
import me.north30.erp.base.bom.dto.BomCreateDTO;
import me.north30.erp.base.bom.dto.BomCycleCheckDTO;
import me.north30.erp.base.bom.dto.BomEffectiveDTO;
import me.north30.erp.base.bom.dto.BomQueryDTO;
import me.north30.erp.base.bom.dto.BomSubmitDTO;
import me.north30.erp.base.bom.dto.BomUpdateDTO;
import me.north30.erp.base.bom.service.BomApplicationService;
import me.north30.erp.base.bom.vo.BomCycleCheckVO;
import me.north30.erp.base.bom.vo.BomDetailVO;
import me.north30.erp.base.bom.vo.BomMutationVO;
import me.north30.erp.base.bom.vo.BomTreeVO;
import me.north30.erp.base.bom.vo.BomVO;
import me.north30.erp.base.bom.vo.BomWhereUsedVO;
import me.north30.erp.common.audit.AuditLog;
import me.north30.erp.common.audit.AuditModuleEnum;
import me.north30.erp.common.audit.OperateTypeEnum;
import me.north30.erp.common.result.PageResult;
import me.north30.erp.common.result.Result;

/**
 * BOM 管理接口（/api/base/boms，BOM-01～BOM-05：维护/多级展开/版本管理/反查/环路检测）。
 * <p>骨架阶段：除列表导出（方法体 TODO，D3 W5 落实现）外，各端点直接调用应用服务，
 * 业务异常与错误码（11101-11199 号段占位）由 Service 实现落地时抛出，
 * GlobalExceptionHandler 统一处理。</p>
 */
@Tag(name = "BOM 管理", description = "/api/base/boms，BOM 维护/展开/版本/反查/环路检测")
@RestController
@RequestMapping("/api/base/boms")
@RequiredArgsConstructor
public class BomController {

    /** 422 业务校验失败示例（body.code 携带业务错误码，GlobalExceptionHandler 统一处理） */
    private static final String BIZ_ERROR_EXAMPLE = """
        {"code": 11101, "message": "BOM 业务校验失败（11101-11199 号段占位）", "data": null, "timestamp": "2026-01-01 00:00:00", "traceId": "..."}\
        """;

    /** 导出文件名时间格式 */
    private static final DateTimeFormatter FILENAME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final BomApplicationService bomApplicationService;

    /**
     * BOM 分页查询（base:bom:list）。
     */
    @GetMapping
    @PreAuthorize("hasAuthority('base:bom:list')")
    @Operation(summary = "BOM 分页查询", description = "权限点 base:bom:list；BOM 编号模糊，父件/版本/状态/父件类型等精确匹配")
    public Result<PageResult<BomVO>> page(@ParameterObject @Valid BomQueryDTO query) {
        return Result.success(bomApplicationService.page(query));
    }

    /**
     * BOM 详情（base:bom:detail）。
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('base:bom:detail')")
    @Operation(summary = "BOM 详情", description = "权限点 base:bom:detail；返回头信息 + 明细集合 + 乐观锁版本；不存在返回 422（11101-11199 号段占位）")
    @ApiResponse(responseCode = "422", description = "业务校验失败（BOM 不存在等，错误码 11101-11199 号段占位）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<BomDetailVO> detail(@PathVariable Long id) {
        return Result.success(bomApplicationService.getDetail(id));
    }

    /**
     * BOM 多级展开树（base:bom:detail）。
     */
    @GetMapping("/{id}/tree")
    @PreAuthorize("hasAuthority('base:bom:detail')")
    @Operation(summary = "BOM 多级展开树", description = "权限点 base:bom:detail；按明细递归展开多级树（深度上限 10 层），子件编码/名称由物料域批量回填")
    @ApiResponse(responseCode = "422", description = "业务校验失败（BOM 不存在等，错误码 11101-11199 号段占位）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<BomTreeVO> tree(@PathVariable Long id) {
        return Result.success(bomApplicationService.getTree(id));
    }

    /**
     * 新增 BOM（base:bom:create）：编号服务端生成，初始 0-草稿。
     */
    @PostMapping
    @PreAuthorize("hasAuthority('base:bom:create')")
    @AuditLog(module = AuditModuleEnum.MATERIAL, operateType = OperateTypeEnum.CREATE)
    @Operation(summary = "新增 BOM", description = "权限点 base:bom:create；BOM 编号服务端按 BM+父件编码去连字符+2 位版本序号生成，初始 0-草稿；保存前须过环路检测")
    @ApiResponse(responseCode = "422", description = "业务校验失败（版本号重复/父件非法/明细环路等，错误码 11101-11199 号段占位）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<BomMutationVO> create(@Valid @RequestBody BomCreateDTO dto) {
        return Result.success(bomApplicationService.create(dto));
    }

    /**
     * 修改 BOM（base:bom:update，乐观锁，仅 0-草稿可修改）。
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('base:bom:update')")
    @AuditLog(module = AuditModuleEnum.MATERIAL, operateType = OperateTypeEnum.UPDATE)
    @Operation(summary = "修改 BOM", description = "权限点 base:bom:update；仅 0-草稿可修改；quantity/remark 部分更新语义（null 表示不修改），items 非 null 时全量替换明细；version 不一致返回 409/10601")
    @ApiResponse(responseCode = "422", description = "业务校验失败（BOM 不存在/非草稿状态等，错误码 11101-11199 号段占位）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    @ApiResponse(responseCode = "409", description = "乐观锁冲突（10601，version 与库内不一致）")
    public Result<BomMutationVO> update(@PathVariable Long id, @Valid @RequestBody BomUpdateDTO dto) {
        return Result.success(bomApplicationService.update(id, dto));
    }

    /**
     * 删除 BOM（base:bom:delete，仅 0-草稿可删除，头与明细一并逻辑删除）。
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('base:bom:delete')")
    @AuditLog(module = AuditModuleEnum.MATERIAL, operateType = OperateTypeEnum.DELETE)
    @Operation(summary = "删除 BOM", description = "权限点 base:bom:delete；仅 0-草稿可删除，头与明细一并逻辑删除")
    @ApiResponse(responseCode = "422", description = "业务校验失败（BOM 不存在/非草稿状态，错误码 11101-11199 号段占位）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<Void> delete(@PathVariable Long id) {
        bomApplicationService.delete(id);
        return Result.success(null);
    }

    /**
     * BOM 提交审核（base:bom:update，状态机守卫）。
     */
    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAuthority('base:bom:update')")
    @AuditLog(module = AuditModuleEnum.MATERIAL, operateType = OperateTypeEnum.UPDATE)
    @Operation(summary = "BOM 提交审核", description = "权限点 base:bom:update；状态机守卫：仅 0-草稿可提交，置 1-审核")
    @ApiResponse(responseCode = "422", description = "业务校验失败（BOM 不存在/非草稿状态，错误码 11101-11199 号段占位）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<BomMutationVO> submit(@PathVariable Long id, @Valid @RequestBody BomSubmitDTO dto) {
        return Result.success(bomApplicationService.submit(id, dto));
    }

    /**
     * BOM 审核（base:bom:approve，通过或驳回，状态机守卫）。
     */
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('base:bom:approve')")
    @AuditLog(module = AuditModuleEnum.MATERIAL, operateType = OperateTypeEnum.APPROVE)
    @Operation(summary = "BOM 审核", description = "权限点 base:bom:approve；状态机守卫：仅 1-审核可审核，通过进入待生效、驳回回 0-草稿；审核人/审核时间落库")
    @ApiResponse(responseCode = "422", description = "业务校验失败（BOM 不存在/非审核状态，错误码 11101-11199 号段占位）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<BomMutationVO> approve(@PathVariable Long id, @Valid @RequestBody BomApproveDTO dto) {
        return Result.success(bomApplicationService.approve(id, dto));
    }

    /**
     * BOM 生效（base:bom:approve，唯一生效版本守卫）。
     */
    @PostMapping("/{id}/effective")
    @PreAuthorize("hasAuthority('base:bom:approve')")
    @AuditLog(module = AuditModuleEnum.MATERIAL, operateType = OperateTypeEnum.APPROVE)
    @Operation(summary = "BOM 生效", description = "权限点 base:bom:approve；审核通过后置 2-生效并回填生效/失效日期，同父件原生效版本自动置 3-历史（同一父件仅一个生效版本）")
    @ApiResponse(responseCode = "422", description = "业务校验失败（BOM 不存在/未审核通过/日期非法，错误码 11101-11199 号段占位）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<BomMutationVO> effective(@PathVariable Long id, @Valid @RequestBody BomEffectiveDTO dto) {
        return Result.success(bomApplicationService.effective(id, dto));
    }

    /**
     * BOM 新版本（base:bom:update，基于既有版本复制生成新草稿）。
     */
    @PostMapping("/{id}/new-version")
    @PreAuthorize("hasAuthority('base:bom:update')")
    @AuditLog(module = AuditModuleEnum.MATERIAL, operateType = OperateTypeEnum.CREATE)
    @Operation(summary = "BOM 新版本", description = "权限点 base:bom:update；基于指定版本复制头与明细生成新草稿（bomVersion 递增），原版本不受影响")
    @ApiResponse(responseCode = "422", description = "业务校验失败（BOM 不存在/版本递增冲突，错误码 11101-11199 号段占位）",
        content = @Content(mediaType = "application/json",
            examples = @ExampleObject(value = BIZ_ERROR_EXAMPLE)))
    public Result<BomMutationVO> newVersion(@PathVariable Long id) {
        return Result.success(bomApplicationService.newVersion(id));
    }

    /**
     * BOM 环路检测（base:bom:detail，无审计日志）。
     */
    @PostMapping("/cycle-check")
    @PreAuthorize("hasAuthority('base:bom:detail')")
    @Operation(summary = "BOM 环路检测", description = "权限点 base:bom:detail；以 parentMaterialId 为根沿 items 展开检测环路，valid=false 时返回环路物料编码链")
    public Result<BomCycleCheckVO> cycleCheck(@Valid @RequestBody BomCycleCheckDTO dto) {
        return Result.success(bomApplicationService.cycleCheck(dto));
    }

    /**
     * BOM 反查（base:bom:detail）：查询引用指定子件的 BOM 头集合。
     */
    @GetMapping("/where-used")
    @PreAuthorize("hasAuthority('base:bom:detail')")
    @Operation(summary = "BOM 反查", description = "权限点 base:bom:detail；按子件物料 ID 反查引用它的 BOM（编号/版本/父件信息/用量）")
    public Result<List<BomWhereUsedVO>> whereUsed(
        @Parameter(description = "子件物料 ID（必填）") @RequestParam Long childMaterialId) {
        return Result.success(bomApplicationService.whereUsed(childMaterialId));
    }

    /**
     * BOM 列表导出（base:bom:export，CSV 文件流；D3 W5 落实现）。
     */
    @GetMapping("/export")
    @PreAuthorize("hasAuthority('base:bom:export')")
    @Operation(summary = "BOM 列表导出", description = "权限点 base:bom:export；按与分页查询一致的筛选条件导出，返回 CSV 文件流（UTF-8 BOM），文件名在 Content-Disposition 头")
    @ApiResponse(responseCode = "200", description = "CSV 文件流",
        content = @Content(mediaType = "text/csv"))
    public ResponseEntity<byte[]> export(@ParameterObject @Valid BomQueryDTO query) {
        // TODO: D3 W5 业务实现：按查询条件装配导出行，经 csvResponse 返回 CSV 文件流
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * CSV 文件流响应（UTF-8 BOM，Content-Disposition 文件名 UTF-8 编码；D3 W5 导出实现启用）。
     */
    private static ResponseEntity<byte[]> csvResponse(byte[] csv, String filename) {
        String encoded = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encoded)
            .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
            .body(csv);
    }
}
