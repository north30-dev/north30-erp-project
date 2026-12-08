package me.north30.erp.base.warehouse.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.north30.erp.base.warehouse.converter.WarehouseConverter;
import me.north30.erp.base.warehouse.dto.LocationCreateDTO;
import me.north30.erp.base.warehouse.dto.LocationQueryDTO;
import me.north30.erp.base.warehouse.dto.LocationUpdateDTO;
import me.north30.erp.base.warehouse.service.LocationApplicationService;
import me.north30.erp.base.warehouse.service.WarehouseDomainService;
import me.north30.erp.base.warehouse.vo.LocationMutationVO;
import me.north30.erp.base.warehouse.vo.LocationVO;
import me.north30.erp.common.result.PageResult;

/**
 * 库位应用服务实现（纯编排，零私有方法，对齐 MaterialApplicationServiceImpl 模板）。
 * <p>骨架阶段：全部方法体抛出 {@link UnsupportedOperationException}，
 * 业务实现（所属仓库存在校验、库位编码仓库内唯一、删除守卫等）待 D3 W5 落地。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LocationApplicationServiceImpl implements LocationApplicationService {

    private final WarehouseDomainService warehouseDomainService;
    private final WarehouseConverter warehouseConverter;

    @Override
    @Transactional(readOnly = true)
    public PageResult<LocationVO> page(LocationQueryDTO query) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LocationMutationVO create(LocationCreateDTO dto) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LocationMutationVO update(Long id, LocationUpdateDTO dto) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }
}
