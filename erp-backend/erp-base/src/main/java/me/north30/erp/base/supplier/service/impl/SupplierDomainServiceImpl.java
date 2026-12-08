package me.north30.erp.base.supplier.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.north30.erp.base.supplier.dto.SupplierQueryDTO;
import me.north30.erp.base.supplier.entity.BaseSupplier;
import me.north30.erp.base.supplier.mapper.BaseSupplierMapper;
import me.north30.erp.base.supplier.service.SupplierDomainService;
import org.springframework.stereotype.Service;

/**
 * 供应商领域服务实现（骨架）：承载本域业务规则（编码唯一、状态流转、删除守卫）
 * 与本域 Mapper 网关（base_supplier）。
 * <p>领域服务只依赖本域 Mapper，不注入任何跨域服务；
 * 跨域数据由应用服务层编排后作参数传入。业务实现待 D3 W5 落地。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierDomainServiceImpl implements SupplierDomainService {

    private final BaseSupplierMapper baseSupplierMapper;

    /**
     * 校验供应商存在（不存在抛 11250 号段占位错误）。
     */
    @Override
    public BaseSupplier requireSupplier(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * 编码唯一性守卫（11250 号段占位）。
     */
    @Override
    public void requireCodeAvailable(String supplierCode, Long excludeId) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * 新增供应商落库（主键回填）。
     */
    @Override
    public BaseSupplier insert(BaseSupplier supplier) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * 更新供应商行（更新 0 行视为乐观锁冲突 10601/409）。
     */
    @Override
    public void updateRow(BaseSupplier supplier) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * 按 ID 逻辑删除供应商。
     */
    @Override
    public void deleteById(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * 供应商分页查询（创建时间倒序）。
     */
    @Override
    public Page<BaseSupplier> pageSuppliers(SupplierQueryDTO query) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }
}
