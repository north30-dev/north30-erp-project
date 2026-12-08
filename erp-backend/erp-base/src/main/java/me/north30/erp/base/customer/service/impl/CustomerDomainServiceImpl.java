package me.north30.erp.base.customer.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.north30.erp.base.customer.dto.CustomerQueryDTO;
import me.north30.erp.base.customer.entity.BaseCustomer;
import me.north30.erp.base.customer.mapper.BaseCustomerMapper;
import me.north30.erp.base.customer.service.CustomerDomainService;
import org.springframework.stereotype.Service;

/**
 * 客户领域服务实现：承载编码唯一守卫（11201 号段占位）、启用/停用状态机规则
 * 与 base_customer Mapper 网关；只依赖本域 Mapper，不注入任何跨域服务。
 * <p>骨架期仅保留方法签名，业务实现 D3 W5 落地。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerDomainServiceImpl implements CustomerDomainService {

    private final BaseCustomerMapper baseCustomerMapper;

    @Override
    public BaseCustomer requireCustomer(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    public void requireCodeAvailable(String customerCode, Long excludeId) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    public Integer changeStatus(Long id, Integer targetStatus) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    public BaseCustomer insert(BaseCustomer customer) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    public void updateRow(BaseCustomer customer) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    public void deleteById(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    public Page<BaseCustomer> pageCustomers(CustomerQueryDTO query) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }
}
