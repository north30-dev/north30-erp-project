package me.north30.erp.base.bom.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import me.north30.erp.base.bom.dto.BomQueryDTO;
import me.north30.erp.base.bom.entity.BaseBom;
import me.north30.erp.base.bom.entity.BaseBomItem;

/**
 * BOM 领域服务接口：承载本域业务规则（编号/版本唯一、同父件唯一生效版本、层级与环路约束、
 * 状态机流转、删除守卫）与本域 Mapper 网关（base_bom / base_bom_item）。
 * <p>领域服务只依赖本域 Mapper，不注入任何跨域服务；
 * 跨域数据（父件/子件物料编码、名称、类型校验）由应用服务层编排后作参数传入。</p>
 * <p>错误码约定：本域业务错误码占用 11101-11199 号段（11001-11999 物料/BOM 区间内 BOM 域占位，
 * 当前骨架不定义具体语义，D3 W5 落实现时逐项收敛到 BaseErrorCode 枚举）。</p>
 */
public interface BomDomainService {

    /**
     * 校验 BOM 头存在，不存在抛业务异常（@TableLogic 自动过滤已删除行）。
     *
     * @param id BOM 头 ID
     * @return BOM 头实体
     */
    BaseBom requireBom(Long id);

    /**
     * BOM 头分页查询（创建时间倒序，分页参数归一由应用服务兜底）。
     *
     * @param query 查询参数
     * @return BOM 头分页结果
     */
    Page<BaseBom> pageBoms(BomQueryDTO query);

    /**
     * BOM 头列表查询（导出全量，创建时间倒序）。
     *
     * @param query 查询参数
     * @return BOM 头列表
     */
    List<BaseBom> listBoms(BomQueryDTO query);

    /**
     * 同一父件下的全部 BOM 版本列表（版本号唯一性守卫与新版本复制用，创建时间倒序）。
     *
     * @param parentMaterialId 父件物料 ID
     * @return 该父件全部版本 BOM 头列表
     */
    List<BaseBom> listByParentMaterialId(Long parentMaterialId);

    /**
     * 校验父件当前生效版本存在并返回（不存在抛业务异常；同一父件至多一个生效版本）。
     *
     * @param parentMaterialId 父件物料 ID
     * @return 生效状态 BOM 头实体
     */
    BaseBom requireActiveByParentMaterialId(Long parentMaterialId);

    /**
     * 新增 BOM 头落库（主键由 MyBatis-Plus 雪花算法回填）。
     *
     * @param bom BOM 头实体
     * @return BOM 头实体（回填主键）
     */
    BaseBom insert(BaseBom bom);

    /**
     * 批量落库 BOM 明细（一次批量提交，禁循环单条插入）。
     *
     * @param items 明细实体集合
     */
    void insertItems(List<BaseBomItem> items);

    /**
     * 加载指定 BOM 头的全部明细行（seq_no 升序，@TableLogic 自动过滤已删除行）。
     *
     * @param bomId BOM 头 ID
     * @return 明细实体列表
     */
    List<BaseBomItem> listItemsByBomId(Long bomId);

    /**
     * 按子件物料 ID 加载引用它的明细行（反查场景，@TableLogic 自动过滤已删除行）。
     *
     * @param childMaterialId 子件物料 ID
     * @return 明细实体列表
     */
    List<BaseBomItem> listItemsByChildMaterialId(Long childMaterialId);

    /**
     * 删除指定 BOM 头的全部明细行（逻辑删除，修改明细全量替换前调用）。
     *
     * @param bomId BOM 头 ID
     */
    void deleteItemsByBomId(Long bomId);

    /**
     * 更新 BOM 头行，更新 0 行视为乐观锁冲突（10601，HTTP 409）。
     *
     * @param bom BOM 头实体（version 须携带客户端版本号）
     */
    void updateRow(BaseBom bom);

    /**
     * 按 ID 逻辑删除 BOM 头。
     *
     * @param id BOM 头 ID
     */
    void deleteById(Long id);
}
