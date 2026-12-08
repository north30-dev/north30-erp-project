package me.north30.erp.base.customer.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.north30.erp.base.customer.converter.CustomerConverter;
import me.north30.erp.base.customer.dto.CustomerCreateDTO;
import me.north30.erp.base.customer.dto.CustomerQueryDTO;
import me.north30.erp.base.customer.dto.CustomerStatusDTO;
import me.north30.erp.base.customer.dto.CustomerUpdateDTO;
import me.north30.erp.base.customer.service.CustomerApplicationService;
import me.north30.erp.base.customer.service.CustomerDomainService;
import me.north30.erp.base.customer.vo.CustomerCreditVO;
import me.north30.erp.base.customer.vo.CustomerDetailVO;
import me.north30.erp.base.customer.vo.CustomerMutationVO;
import me.north30.erp.base.customer.vo.CustomerStatusVO;
import me.north30.erp.base.customer.vo.CustomerVO;
import me.north30.erp.common.result.PageResult;
import org.springframework.stereotype.Service;

/**
 * 客户应用服务实现（纯编排，零私有方法）：职责分工为
 * "跨域校验编排 → 转换 → 持久化 → 组装响应"，规则与 Mapper 网关收敛于
 * {@link CustomerDomainService}，DTO/VO 转换收敛于 {@link CustomerConverter}。
 * <p>骨架期仅保留方法签名，业务实现 D3 W5 落地。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerApplicationServiceImpl implements CustomerApplicationService {

    private final CustomerDomainService customerDomainService;

    private final CustomerConverter customerConverter;

    @Override
    public PageResult<CustomerVO> page(CustomerQueryDTO query) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    public CustomerDetailVO getDetail(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    public CustomerMutationVO create(CustomerCreateDTO dto) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    public CustomerMutationVO update(Long id, CustomerUpdateDTO dto) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    public void delete(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    public CustomerStatusVO updateStatus(Long id, CustomerStatusDTO dto) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    public CustomerCreditVO getCredit(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }
}
