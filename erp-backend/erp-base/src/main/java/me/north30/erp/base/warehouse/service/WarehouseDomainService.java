package me.north30.erp.base.warehouse.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import me.north30.erp.base.warehouse.dto.LocationQueryDTO;
import me.north30.erp.base.warehouse.dto.WarehouseQueryDTO;
import me.north30.erp.base.warehouse.entity.BaseLocation;
import me.north30.erp.base.warehouse.entity.BaseWarehouse;

/**
 * 仓库领域服务接口：承载本域业务规则（仓库编码唯一、库位仓库内唯一 warehouse_id + location_code、
 * 删除前库存引用校验为 D4 预留桩）与本域 Mapper 网关（base_warehouse / base_location），
 * 仓库与库位共用。
 * <p>领域服务只依赖本域 Mapper，不注入任何跨域服务；
 * 跨域数据由应用服务层编排后作参数传入。</p>
 */
public interface WarehouseDomainService {

    /**
     * 校验仓库存在，不存在抛业务异常（@TableLogic 自动过滤已删除行）。
     *
     * @param id 仓库 ID
     * @return 仓库实体
     */
    BaseWarehouse requireWarehouse(Long id);

    /**
     * 仓库编码唯一性守卫（新增/修改场景，修改时排除自身 ID）。
     *
     * @param warehouseCode 仓库编码
     * @param excludeId     排除的仓库 ID（修改传自身 ID，新增传 null）
     */
    void requireWarehouseCodeAvailable(String warehouseCode, Long excludeId);

    /**
     * 校验库位存在，不存在抛业务异常（@TableLogic 自动过滤已删除行）。
     *
     * @param id 库位 ID
     * @return 库位实体
     */
    BaseLocation requireLocation(Long id);

    /**
     * 库位编码仓库内唯一性守卫（warehouse_id + location_code，修改时排除自身 ID）。
     *
     * @param warehouseId  所属仓库 ID
     * @param locationCode 库位编码
     * @param excludeId    排除的库位 ID（修改传自身 ID，新增传 null）
     */
    void requireLocationCodeAvailable(Long warehouseId, String locationCode, Long excludeId);

    /**
     * 仓库删除前置守卫：库存引用校验为 D4 预留桩（引用计数未落地前恒为 0）。
     *
     * @param warehouse      仓库实体
     * @param referenceCount 库存引用计数
     */
    void requireWarehouseDeletable(BaseWarehouse warehouse, long referenceCount);

    /**
     * 库位删除前置守卫：库存引用校验为 D4 预留桩（引用计数未落地前恒为 0）。
     *
     * @param location       库位实体
     * @param referenceCount 库存引用计数
     */
    void requireLocationDeletable(BaseLocation location, long referenceCount);

    /**
     * 新增仓库落库（主键由 MyBatis-Plus 雪花算法回填）。
     *
     * @param warehouse 仓库实体
     * @return 仓库实体（回填主键）
     */
    BaseWarehouse insert(BaseWarehouse warehouse);

    /**
     * 更新仓库行，更新 0 行视为乐观锁冲突（10601，HTTP 409）。
     *
     * @param warehouse 仓库实体（version 须携带客户端版本号）
     */
    void updateRow(BaseWarehouse warehouse);

    /**
     * 按 ID 逻辑删除仓库。
     *
     * @param id 仓库 ID
     */
    void deleteById(Long id);

    /**
     * 新增库位落库（主键由 MyBatis-Plus 雪花算法回填）。
     *
     * @param location 库位实体
     * @return 库位实体（回填主键）
     */
    BaseLocation insertLocation(BaseLocation location);

    /**
     * 更新库位行，更新 0 行视为乐观锁冲突（10601，HTTP 409）。
     *
     * @param location 库位实体（version 须携带客户端版本号）
     */
    void updateLocationRow(BaseLocation location);

    /**
     * 按 ID 逻辑删除库位。
     *
     * @param id 库位 ID
     */
    void deleteLocationById(Long id);

    /**
     * 仓库列表查询（不翻页，编码/名称模糊、类型/状态精确，创建时间倒序）。
     *
     * @param query 查询参数
     * @return 仓库列表
     */
    List<BaseWarehouse> listWarehouses(WarehouseQueryDTO query);

    /**
     * 库位分页查询（仓库/编码/名称/状态条件筛选，创建时间倒序，分页参数归一）。
     *
     * @param query 查询参数
     * @return 库位分页结果
     */
    Page<BaseLocation> pageLocations(LocationQueryDTO query);
}
