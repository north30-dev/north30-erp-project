package me.north30.erp.base.bom.vo;

import java.util.List;

/**
 * BOM 详情 VO（头信息 + 明细集合 + 乐观锁版本 + 审计时间字符串口径）。
 * <p>数量为 6 位小数字符串口径；日期/时间为字符串口径。</p>
 *
 * @param id               BOM 头 ID
 * @param bomCode          BOM 编号
 * @param parentMaterialId 父件物料 ID
 * @param bomVersion       BOM 版本号
 * @param quantity         父件基准数量（6 位小数字符串）
 * @param bomLevel         BOM 层级
 * @param status           状态 0-草稿 1-审核 2-生效 3-历史
 * @param effectiveDate    生效日期（yyyy-MM-dd）
 * @param expiryDate       失效日期（yyyy-MM-dd）
 * @param approveBy        审核人
 * @param approveTime      审核时间（yyyy-MM-dd HH:mm:ss）
 * @param version          乐观锁版本号（修改/提交/审核/生效请求回传）
 * @param createBy         创建人
 * @param createTime       创建时间（yyyy-MM-dd HH:mm:ss）
 * @param updateBy         更新人
 * @param updateTime       更新时间（yyyy-MM-dd HH:mm:ss）
 * @param remark           备注
 * @param items            BOM 明细集合
 */
public record BomDetailVO(
    Long id,
    String bomCode,
    Long parentMaterialId,
    String bomVersion,
    String quantity,
    Integer bomLevel,
    Integer status,
    String effectiveDate,
    String expiryDate,
    String approveBy,
    String approveTime,
    Integer version,
    String createBy,
    String createTime,
    String updateBy,
    String updateTime,
    String remark,
    List<BomItemVO> items
) {
}
