package me.north30.erp.base.bom.vo;

import java.util.List;

/**
 * BOM 环路检测结果 VO。
 *
 * @param valid     是否通过检测（true-无环路）
 * @param cyclePath 环路物料编码链（按 父件编码→子件编码→…→回到父件编码 顺序；无环路时为空列表）
 */
public record BomCycleCheckVO(
    Boolean valid,
    List<String> cyclePath
) {
}
