package me.north30.erp.base.customer.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * 客户分页查询请求 DTO（GET 查询参数绑定）。
 *
 * @param customerCode  客户编码（模糊）
 * @param customerName  客户名称（模糊）
 * @param status        状态 0-停用 1-启用（精确）
 * @param region        地区维度（精确，华东/华南/华北）
 * @param customerLevel 客户等级（精确，战略/重点/普通）
 * @param pageNum       页码（从 1 开始，缺省由服务层兜底）
 * @param pageSize      每页条数（1-200）
 */
public record CustomerQueryDTO(

    @Size(max = 50, message = "客户编码长度不能超过 50")
    String customerCode,

    @Size(max = 200, message = "客户名称长度不能超过 200")
    String customerName,

    @Min(value = 0, message = "状态取值仅支持 0-停用 1-启用")
    @Max(value = 1, message = "状态取值仅支持 0-停用 1-启用")
    Integer status,

    @Size(max = 50, message = "地区长度不能超过 50")
    String region,

    @Size(max = 50, message = "客户等级长度不能超过 50")
    String customerLevel,

    @Min(value = 1, message = "页码不能小于 1")
    Integer pageNum,

    @Min(value = 1, message = "每页条数不能小于 1")
    @Max(value = 200, message = "每页条数不能超过 200")
    Integer pageSize
) {
}
