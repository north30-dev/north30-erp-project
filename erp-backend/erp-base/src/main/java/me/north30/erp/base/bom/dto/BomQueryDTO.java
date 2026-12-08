package me.north30.erp.base.bom.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * BOM 分页查询/导出请求 DTO（GET 查询参数绑定）。
 *
 * @param parentMaterialId   父件物料 ID（精确匹配）
 * @param bomCode            BOM 编号（模糊）
 * @param bomVersion         BOM 版本号（精确匹配）
 * @param status             状态 0-草稿 1-审核 2-生效 3-历史
 * @param parentMaterialType 父件物料类型 1-原材料 2-半成品 3-成品 4-辅料（可选）
 * @param pageNum            页码（从 1 开始，缺省由服务层兜底）
 * @param pageSize           每页条数（1-200）
 */
public record BomQueryDTO(
    Long parentMaterialId,

    @Size(max = 50, message = "BOM 编号长度不能超过 50")
    String bomCode,

    @Size(max = 20, message = "BOM 版本号长度不能超过 20")
    String bomVersion,

    @Min(value = 0, message = "状态取值仅支持 0-草稿 1-审核 2-生效 3-历史")
    @Max(value = 3, message = "状态取值仅支持 0-草稿 1-审核 2-生效 3-历史")
    Integer status,

    @Min(value = 1, message = "父件物料类型取值仅支持 1-原材料 2-半成品 3-成品 4-辅料")
    @Max(value = 4, message = "父件物料类型取值仅支持 1-原材料 2-半成品 3-成品 4-辅料")
    Integer parentMaterialType,

    @Min(value = 1, message = "页码不能小于 1")
    Integer pageNum,

    @Min(value = 1, message = "每页条数不能小于 1")
    @Max(value = 200, message = "每页条数不能超过 200")
    Integer pageSize
) {
}
