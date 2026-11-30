package me.north30.erp.system.attachment.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.north30.erp.system.attachment.entity.SysAttachment;

/**
 * 附件表 Mapper。
 */
public interface SysAttachmentMapper extends BaseMapper<SysAttachment> {

    /**
     * 按业务对象（bizType + bizId）查询附件列表，按 ID 倒序（最新上传在前）。
     */
    default List<SysAttachment> listByBiz(String bizType, Long bizId) {
        return selectList(new LambdaQueryWrapper<SysAttachment>()
            .eq(SysAttachment::getBizType, bizType)
            .eq(SysAttachment::getBizId, bizId)
            .orderByDesc(SysAttachment::getId));
    }

    /**
     * 统计业务对象（bizType + bizId）当前有效附件数（逻辑删除记录不计入）。
     */
    default Long countByBiz(String bizType, Long bizId) {
        return selectCount(new LambdaQueryWrapper<SysAttachment>()
            .eq(SysAttachment::getBizType, bizType)
            .eq(SysAttachment::getBizId, bizId));
    }
}
