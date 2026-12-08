package me.north30.erp.base.customer.vo;

/**
 * 客户新增/修改响应 VO。
 *
 * @param id           客户 ID
 * @param customerCode 客户编码
 * @param version      最新乐观锁版本号（修改响应回传，供后续编辑/启停回填）
 */
public record CustomerMutationVO(
    Long id,
    String customerCode,
    Integer version
) {
}
