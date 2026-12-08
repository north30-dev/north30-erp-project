package me.north30.erp.base.warehouse.service;

import java.util.List;

import me.north30.erp.base.warehouse.dto.WarehouseCreateDTO;
import me.north30.erp.base.warehouse.dto.WarehouseQueryDTO;
import me.north30.erp.base.warehouse.dto.WarehouseUpdateDTO;
import me.north30.erp.base.warehouse.vo.WarehouseMutationVO;
import me.north30.erp.base.warehouse.vo.WarehouseVO;

/**
 * 仓库应用服务接口：事务编排层（写操作事务边界 + 跨层/跨域调用编排），
 * 不写业务规则、不注入 Mapper。方法与 Controller 接口一一对应。
 * <p>业务约定：仓库编码全局唯一；修改携带乐观锁 version，不一致返回 409/10601；
 * 删除前库存引用校验为 D4 预留桩（引用计数未落地前恒为 0）。</p>
 */
public interface WarehouseApplicationService {

    /**
     * 仓库列表查询（不翻页，仓库数量有限；创建时间倒序）。
     *
     * @param query 查询参数
     * @return 仓库列表 VO
     */
    List<WarehouseVO> list(WarehouseQueryDTO query);

    /**
     * 新增仓库：仓库编码唯一，默认仓互斥，初始状态 1-启用。
     *
     * @param dto 创建参数
     * @return 新仓库 ID、编码与乐观锁版本号
     */
    WarehouseMutationVO create(WarehouseCreateDTO dto);

    /**
     * 修改仓库（部分更新 + 乐观锁，编码不可修改）。
     *
     * @param id  仓库 ID
     * @param dto 修改参数
     * @return 仓库 ID、编码与最新乐观锁版本号
     */
    WarehouseMutationVO update(Long id, WarehouseUpdateDTO dto);

    /**
     * 删除仓库（逻辑删除）：删除前校验仓库下无库位、无库存引用（D4 预留桩）。
     *
     * @param id 仓库 ID
     */
    void delete(Long id);
}
