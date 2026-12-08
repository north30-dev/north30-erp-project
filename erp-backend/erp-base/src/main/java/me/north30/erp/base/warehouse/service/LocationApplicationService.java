package me.north30.erp.base.warehouse.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import me.north30.erp.base.warehouse.dto.LocationCreateDTO;
import me.north30.erp.base.warehouse.dto.LocationQueryDTO;
import me.north30.erp.base.warehouse.dto.LocationUpdateDTO;
import me.north30.erp.base.warehouse.vo.LocationMutationVO;
import me.north30.erp.base.warehouse.vo.LocationVO;
import me.north30.erp.common.result.PageResult;

/**
 * 库位应用服务接口：事务编排层（写操作事务边界 + 跨层/跨域调用编排），
 * 不写业务规则、不注入 Mapper。方法与 Controller 接口一一对应。
 * <p>业务约定：库位编码仓库内唯一（warehouse_id + location_code）；所属仓库须已存在；
 * 修改携带乐观锁 version，不一致返回 409/10601；
 * 删除前库存引用校验为 D4 预留桩（引用计数未落地前恒为 0）。</p>
 */
public interface LocationApplicationService {

    /**
     * 库位分页查询（创建时间倒序，分页参数归一）。
     *
     * @param query 查询参数
     * @return 库位分页结果
     */
    PageResult<LocationVO> page(LocationQueryDTO query);

    /**
     * 新增库位：所属仓库须存在，库位编码仓库内唯一，初始状态 1-启用。
     *
     * @param dto 创建参数
     * @return 新库位 ID、编码、所属仓库 ID 与乐观锁版本号
     */
    LocationMutationVO create(LocationCreateDTO dto);

    /**
     * 修改库位（部分更新 + 乐观锁，库位编码不可修改）。
     *
     * @param id  库位 ID
     * @param dto 修改参数
     * @return 库位 ID、编码、所属仓库 ID 与最新乐观锁版本号
     */
    LocationMutationVO update(Long id, LocationUpdateDTO dto);

    /**
     * 删除库位（逻辑删除）：删除前校验库存引用（D4 预留桩）。
     *
     * @param id 库位 ID
     */
    void delete(Long id);
}
