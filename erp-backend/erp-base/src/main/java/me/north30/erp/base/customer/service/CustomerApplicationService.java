package me.north30.erp.base.customer.service;

import me.north30.erp.base.customer.dto.CustomerCreateDTO;
import me.north30.erp.base.customer.dto.CustomerQueryDTO;
import me.north30.erp.base.customer.dto.CustomerStatusDTO;
import me.north30.erp.base.customer.dto.CustomerUpdateDTO;
import me.north30.erp.base.customer.vo.CustomerCreditVO;
import me.north30.erp.base.customer.vo.CustomerDetailVO;
import me.north30.erp.base.customer.vo.CustomerMutationVO;
import me.north30.erp.base.customer.vo.CustomerStatusVO;
import me.north30.erp.base.customer.vo.CustomerVO;
import me.north30.erp.common.result.PageResult;

/**
 * 客户应用服务接口：事务编排层（写操作事务边界 + 跨层/跨域调用编排），
 * 不写业务规则、不注入 Mapper。方法与 Controller 接口一一对应。
 * <p>业务约定（骨架期仅声明契约，D3 W5 落地实现）：客户编码全库唯一
 * （错误码 11201 号段占位）；状态机 0-停用/1-启用（同值流转幂等）；
 * 修改走部分更新语义 + 乐观锁（version 不一致返回 409/10601）；
 * 删除为逻辑删除；新增默认初始状态 1-启用、信用额度缺省 0、信用期限缺省 60。</p>
 */
public interface CustomerApplicationService {

    /**
     * 客户分页查询（编码/名称模糊，状态/地区/客户等级精确）。
     *
     * @param query 查询参数
     * @return 客户分页结果
     */
    PageResult<CustomerVO> page(CustomerQueryDTO query);

    /**
     * 客户详情（全字段 + 乐观锁版本号 + 审计时间字符串口径）。
     *
     * @param id 客户 ID
     * @return 客户详情 VO
     */
    CustomerDetailVO getDetail(Long id);

    /**
     * 新增客户：编码唯一守卫（11201 号段占位），初始状态 1-启用，
     * 信用额度缺省 0、信用期限缺省 60。
     *
     * @param dto 创建参数
     * @return 新客户 ID、编码与乐观锁版本号
     */
    CustomerMutationVO create(CustomerCreateDTO dto);

    /**
     * 修改客户（部分更新 + 乐观锁，编码不可修改；version 不一致返回 409/10601）。
     *
     * @param id  客户 ID
     * @param dto 修改参数
     * @return 客户 ID、编码与最新乐观锁版本号
     */
    CustomerMutationVO update(Long id, CustomerUpdateDTO dto);

    /**
     * 删除客户（逻辑删除）。
     *
     * @param id 客户 ID
     */
    void delete(Long id);

    /**
     * 客户启用/停用（状态机 0-停用/1-启用，同值流转幂等；乐观锁 version 不一致
     * 返回 409/10601）。
     *
     * @param id  客户 ID
     * @param dto 状态变更参数
     * @return 变更后状态与最新乐观锁版本号
     */
    CustomerStatusVO updateStatus(Long id, CustomerStatusDTO dto);

    /**
     * 客户信用信息（授信口径，CS-03 与销售信用管控用）。
     *
     * @param id 客户 ID
     * @return 信用额度/期限 VO
     */
    CustomerCreditVO getCredit(Long id);
}
