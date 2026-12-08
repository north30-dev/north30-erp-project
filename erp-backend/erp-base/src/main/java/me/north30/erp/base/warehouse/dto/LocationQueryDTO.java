package me.north30.erp.base.warehouse.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * 库位分页查询请求 DTO（GET 查询参数绑定）。
 *
 * @param warehouseId  所属仓库 ID（精确）
 * @param locationCode 库位编码（模糊）
 * @param locationName 库位名称（模糊）
 * @param status       状态 0-停用 1-启用（精确）
 * @param pageNum      页码（从 1 开始，缺省由服务层兜底）
 * @param pageSize     每页条数（1-200）
 */
public record LocationQueryDTO(

    Long warehouseId,

    @Size(max = 50, message = "库位编码长度不能超过 50")
    String locationCode,

    @Size(max = 100, message = "库位名称长度不能超过 100")
    String locationName,

    @Min(value = 0, message = "状态取值仅支持 0-停用 1-启用")
    @Max(value = 1, message = "状态取值仅支持 0-停用 1-启用")
    Integer status,

    @Min(value = 1, message = "页码不能小于 1")
    Integer pageNum,

    @Min(value = 1, message = "每页条数不能小于 1")
    @Max(value = 200, message = "每页条数不能超过 200")
    Integer pageSize
) {
}
