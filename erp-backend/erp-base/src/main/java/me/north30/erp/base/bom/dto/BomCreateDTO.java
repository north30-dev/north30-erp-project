package me.north30.erp.base.bom.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 新增 BOM 请求 DTO。
 * <p>BOM 编号由服务端按"BM+父件编码去连字符+2 位版本序号"生成，入参不含编号；
 * 初始状态 0-草稿；数量以字符串传输（6 位小数口径），服务端解析为 DECIMAL(20,6)。</p>
 *
 * @param parentMaterialId 父件物料 ID（必填，material_type 须为 2-半成品/3-成品）
 * @param bomVersion       BOM 版本号（必填，≤20，如 V1.0；同父件下唯一）
 * @param quantity         父件基准数量（通常为 1，6 位小数字符串，缺省 1）
 * @param remark           备注（≤500）
 * @param items            BOM 明细行集合（必填非空）
 */
public record BomCreateDTO(
    @NotNull(message = "父件物料不能为空")
    Long parentMaterialId,

    @NotBlank(message = "BOM 版本号不能为空")
    @Size(max = 20, message = "BOM 版本号长度不能超过 20")
    String bomVersion,

    @Pattern(regexp = "^\\d{1,14}(\\.\\d{1,6})?$", message = "父件基准数量须为非负数字（最多 6 位小数）")
    String quantity,

    @Size(max = 500, message = "备注长度不能超过 500")
    String remark,

    @NotEmpty(message = "BOM 明细不能为空")
    @Valid
    List<BomItemDTO> items
) {
}
