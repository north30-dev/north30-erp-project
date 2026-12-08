package me.north30.erp.base.customer.vo;

/**
 * 客户启用/停用响应 VO。
 *
 * @param id      客户 ID
 * @param status  变更后状态 0-停用 1-启用
 * @param version 最新乐观锁版本号
 */
public record CustomerStatusVO(
    Long id,
    Integer status,
    Integer version
) {
}
