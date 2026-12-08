package me.north30.erp.base.warehouse.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 修改库位请求 DTO（部分更新语义 + 乐观锁）。
 * <p>库位编码不可修改（无对应入参字段）；选填字段 null 表示不修改；
 * version 与库内不一致返回 409/10601。</p>
 *
 * @param locationName 库位名称（≤100，null 表示不修改）
 * @param warehouseId  所属仓库 ID（null 表示不修改）
 * @param area         库区（≤50，null 表示不修改）
 * @param capacity     库位容量标记（≥0，6 位小数字符串，null 表示不修改）
 * @param isDefault    是否仓库默认库位 0-否 1-是（null 表示不修改）
 * @param remark       备注（≤500，null 表示不修改）
 * @param version      乐观锁版本号（必填，与 base_location.version 一致）
 */
public record LocationUpdateDTO(

    @Size(max = 100, message = "库位名称长度不能超过 100")
    String locationName,

    Long warehouseId,

    @Size(max = 50, message = "库区长度不能超过 50")
    String area,

    @Pattern(regexp = "^\\d{1,14}(\\.\\d{1,6})?$", message = "库位容量须为非负数字（最多 6 位小数）")
    String capacity,

    @Min(value = 0, message = "默认库位标记取值仅支持 0-否 1-是")
    @Max(value = 1, message = "默认库位标记取值仅支持 0-否 1-是")
    Integer isDefault,

    @Size(max = 500, message = "备注长度不能超过 500")
    String remark,

    @NotNull(message = "乐观锁版本号不能为空")
    Integer version
) {
}
