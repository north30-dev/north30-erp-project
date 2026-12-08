package me.north30.erp.base.warehouse.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 新增库位请求 DTO。
 * <p>库位编码仓库内唯一（warehouse_id + location_code）；库位容量以字符串传输
 * （6 位小数口径，接口文档 1.7），服务端解析为 DECIMAL(20,6)。</p>
 *
 * @param locationCode 库位编码（必填，≤50，仓库内唯一）
 * @param locationName 库位名称（必填，≤100）
 * @param warehouseId  所属仓库 ID（必填，须为已存在仓库）
 * @param area         库区（≤50，如电子料区/结构件区）
 * @param capacity     库位容量标记（≥0，6 位小数字符串）
 * @param isDefault    是否仓库默认库位 0-否 1-是（缺省 0）
 * @param remark       备注（≤500）
 */
public record LocationCreateDTO(

    @NotBlank(message = "库位编码不能为空")
    @Size(max = 50, message = "库位编码长度不能超过 50")
    String locationCode,

    @NotBlank(message = "库位名称不能为空")
    @Size(max = 100, message = "库位名称长度不能超过 100")
    String locationName,

    @NotNull(message = "所属仓库不能为空")
    Long warehouseId,

    @Size(max = 50, message = "库区长度不能超过 50")
    String area,

    @Pattern(regexp = "^\\d{1,14}(\\.\\d{1,6})?$", message = "库位容量须为非负数字（最多 6 位小数）")
    String capacity,

    @Min(value = 0, message = "默认库位标记取值仅支持 0-否 1-是")
    @Max(value = 1, message = "默认库位标记取值仅支持 0-否 1-是")
    Integer isDefault,

    @Size(max = 500, message = "备注长度不能超过 500")
    String remark
) {
}
