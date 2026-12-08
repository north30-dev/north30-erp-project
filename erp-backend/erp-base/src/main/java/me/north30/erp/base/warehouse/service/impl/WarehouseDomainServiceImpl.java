package me.north30.erp.base.warehouse.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.north30.erp.base.warehouse.dto.LocationQueryDTO;
import me.north30.erp.base.warehouse.dto.WarehouseQueryDTO;
import me.north30.erp.base.warehouse.entity.BaseLocation;
import me.north30.erp.base.warehouse.entity.BaseWarehouse;
import me.north30.erp.base.warehouse.mapper.BaseLocationMapper;
import me.north30.erp.base.warehouse.mapper.BaseWarehouseMapper;
import me.north30.erp.base.warehouse.service.WarehouseDomainService;

/**
 * 仓库领域服务实现：承载本域业务规则（仓库编码唯一、库位仓库内唯一 warehouse_id + location_code、
 * 删除前库存引用校验为 D4 预留桩）与本域 Mapper 网关（base_warehouse / base_location），
 * 仓库与库位共用。
 * <p>骨架阶段：全部方法体抛出 {@link UnsupportedOperationException}，业务实现待 D3 W5 落地。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WarehouseDomainServiceImpl implements WarehouseDomainService {

    private final BaseWarehouseMapper baseWarehouseMapper;
    private final BaseLocationMapper baseLocationMapper;

    @Override
    @Transactional(readOnly = true)
    public BaseWarehouse requireWarehouse(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(readOnly = true)
    public void requireWarehouseCodeAvailable(String warehouseCode, Long excludeId) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(readOnly = true)
    public BaseLocation requireLocation(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(readOnly = true)
    public void requireLocationCodeAvailable(Long warehouseId, String locationCode, Long excludeId) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(readOnly = true)
    public void requireWarehouseDeletable(BaseWarehouse warehouse, long referenceCount) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(readOnly = true)
    public void requireLocationDeletable(BaseLocation location, long referenceCount) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BaseWarehouse insert(BaseWarehouse warehouse) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRow(BaseWarehouse warehouse) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BaseLocation insertLocation(BaseLocation location) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateLocationRow(BaseLocation location) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteLocationById(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(readOnly = true)
    public List<BaseWarehouse> listWarehouses(WarehouseQueryDTO query) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BaseLocation> pageLocations(LocationQueryDTO query) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }
}
