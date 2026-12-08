package me.north30.erp.base.supplier.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 供应商分页查询请求 DTO（GET 查询参数绑定）。
 *
 * @param supplierCode   供应商编码（模糊）
 * @param supplierName   供应商名称（模糊）
 * @param status         状态 0-停用 1-启用（精确）
 * @param rating         评级 A/B/C（精确）
 * @param supplyCategory 供货品类（精确匹配）
 * @param pageNum        页码（从 1 开始，缺省由服务层兜底）
 * @param pageSize       每页条数（1-200）
 */
public record SupplierQueryDTO(

    @Size(max = 50, message = "供应商编码长度不能超过 50")
    String supplierCode,

    @Size(max = 200, message = "供应商名称长度不能超过 200")
    String supplierName,

    @Min(value = 0, message = "状态取值仅支持 0-停用 1-启用")
    @Max(value = 1, message = "状态取值仅支持 0-停用 1-启用")
    Integer status,

    @Pattern(regexp = "^[ABC]$", message = "评级取值仅支持 A/B/C")
    String rating,

    @Size(max = 500, message = "供货品类长度不能超过 500")
    String supplyCategory,

    @Min(value = 1, message = "页码不能小于 1")
    Integer pageNum,

    @Min(value = 1, message = "每页条数不能小于 1")
    @Max(value = 200, message = "每页条数不能超过 200")
    Integer pageSize
) {
}
