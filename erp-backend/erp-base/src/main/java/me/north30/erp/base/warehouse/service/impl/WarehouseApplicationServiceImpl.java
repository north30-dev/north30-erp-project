package me.north30.erp.base.warehouse.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.north30.erp.base.warehouse.converter.WarehouseConverter;
import me.north30.erp.base.warehouse.dto.WarehouseCreateDTO;
import me.north30.erp.base.warehouse.dto.WarehouseQueryDTO;
import me.north30.erp.base.warehouse.dto.WarehouseUpdateDTO;
import me.north30.erp.base.warehouse.service.WarehouseApplicationService;
import me.north30.erp.base.warehouse.service.WarehouseDomainService;
import me.north30.erp.base.warehouse.vo.WarehouseMutationVO;
import me.north30.erp.base.warehouse.vo.WarehouseVO;

/**
 * 仓库应用服务实现（纯编排，零私有方法，对齐 MaterialApplicationServiceImpl 模板）。
 * <p>骨架阶段：全部方法体抛出 {@link UnsupportedOperationException}，
 * 业务实现（编码唯一、默认仓互斥、删除守卫等）待 D3 W5 落地。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WarehouseApplicationServiceImpl implements WarehouseApplicationService {

    private final WarehouseDomainService warehouseDomainService;
    private final WarehouseConverter warehouseConverter;

    @Override
    @Transactional(readOnly = true)
    public List<WarehouseVO> list(WarehouseQueryDTO query) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WarehouseMutationVO create(WarehouseCreateDTO dto) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WarehouseMutationVO update(Long id, WarehouseUpdateDTO dto) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }
}
