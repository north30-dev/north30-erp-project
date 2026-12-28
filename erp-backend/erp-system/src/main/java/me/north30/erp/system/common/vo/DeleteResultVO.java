package me.north30.erp.system.common.vo;

/**
 * 逻辑删除结果响应 VO（接口文档 5.2.4/5.3.4，返回主键与删除标记）。
 *
 * @param id        记录 ID
 * @param isDeleted 逻辑删除标记
 */
public record DeleteResultVO(
    Long id,
    Integer isDeleted
) {

    /** 逻辑删除标记 */
    public static final int DELETED = 1;

    /**
     * 构造逻辑删除结果（删除标记统一收口为 {@link #DELETED}）。
     *
     * @param id 被删除记录 ID
     * @return 逻辑删除结果
     */
    public static DeleteResultVO deleted(Long id) {
        return new DeleteResultVO(id, DELETED);
    }
}
