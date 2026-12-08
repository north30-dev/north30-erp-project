package me.north30.erp.base.supplier.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.north30.erp.base.supplier.converter.SupplierConverter;
import me.north30.erp.base.supplier.dto.SupplierCreateDTO;
import me.north30.erp.base.supplier.dto.SupplierQueryDTO;
import me.north30.erp.base.supplier.dto.SupplierStatusDTO;
import me.north30.erp.base.supplier.dto.SupplierUpdateDTO;
import me.north30.erp.base.supplier.service.SupplierApplicationService;
import me.north30.erp.base.supplier.service.SupplierDomainService;
import me.north30.erp.base.supplier.vo.SupplierDetailVO;
import me.north30.erp.base.supplier.vo.SupplierMutationVO;
import me.north30.erp.base.supplier.vo.SupplierPerformanceVO;
import me.north30.erp.base.supplier.vo.SupplierStatusVO;
import me.north30.erp.base.supplier.vo.SupplierVO;
import me.north30.erp.common.result.PageResult;
import org.springframework.stereotype.Service;

/**
 * 供应商应用服务实现（骨架，纯编排）。
 * <p>职责分工：业务规则与 Mapper 网关进 {@link SupplierDomainService}，
 * DTO/VO 转换进 {@link SupplierConverter}；本类只负责
 * "跨域校验编排 → 转换 → 持久化 → 组装响应"。业务实现待 D3 W5 落地。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierApplicationServiceImpl implements SupplierApplicationService {

    private final SupplierDomainService supplierDomainService;
    private final SupplierConverter supplierConverter;

    /**
     * 供应商分页查询。
     */
    @Override
    public PageResult<SupplierVO> page(SupplierQueryDTO query) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * 供应商详情。
     */
    @Override
    public SupplierDetailVO getDetail(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * 新增供应商。
     */
    @Override
    public SupplierMutationVO create(SupplierCreateDTO dto) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * 修改供应商（部分更新 + 乐观锁）。
     */
    @Override
    public SupplierMutationVO update(Long id, SupplierUpdateDTO dto) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * 删除供应商（逻辑删除）。
     */
    @Override
    public void delete(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * 供应商启用/停用。
     */
    @Override
    public SupplierStatusVO updateStatus(Long id, SupplierStatusDTO dto) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * 供应商绩效查询（D5 采购域 PUR-08 预留）。
     */
    @Override
    public SupplierPerformanceVO getPerformance(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }
}
