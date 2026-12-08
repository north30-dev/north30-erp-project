package me.north30.erp.base.customer.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import me.north30.erp.base.customer.dto.CustomerQueryDTO;
import me.north30.erp.base.customer.entity.BaseCustomer;

/**
 * 客户领域服务接口：承载本域业务规则（编码唯一、启用/停用状态机）
 * 与本域 Mapper 网关（base_customer）。
 * <p>领域服务只依赖本域 Mapper，不注入任何跨域服务；
 * 跨域数据（部门/负责人名称回显等）由应用服务层编排后作参数传入。</p>
 */
public interface CustomerDomainService {

    /**
     * 校验客户存在，不存在抛 11201 号段占位错误（@TableLogic 自动过滤已删除行）。
     *
     * @param id 客户 ID
     * @return 客户实体
     */
    BaseCustomer requireCustomer(Long id);

    /**
     * 编码唯一性守卫（11201 号段占位）。
     *
     * @param customerCode 客户编码
     * @param excludeId    排除的客户 ID（修改传自身 ID，新增传 null）
     */
    void requireCodeAvailable(String customerCode, Long excludeId);

    /**
     * 启用/停用状态机流转（0-停用/1-启用，同值流转幂等）并持久化。
     *
     * @param id           客户 ID
     * @param targetStatus 目标状态 0-停用 1-启用
     * @return 变更后状态
     */
    Integer changeStatus(Long id, Integer targetStatus);

    /**
     * 新增客户落库（主键由 MyBatis-Plus 雪花算法回填）。
     *
     * @param customer 客户实体
     * @return 客户实体（回填主键）
     */
    BaseCustomer insert(BaseCustomer customer);

    /**
     * 更新客户行，更新 0 行视为乐观锁冲突（10601，HTTP 409）。
     *
     * @param customer 客户实体（version 须携带客户端版本号）
     */
    void updateRow(BaseCustomer customer);

    /**
     * 按 ID 逻辑删除客户。
     *
     * @param id 客户 ID
     */
    void deleteById(Long id);

    /**
     * 客户分页查询（创建时间倒序，分页参数缺省兜底由应用层负责）。
     *
     * @param query 查询参数
     * @return 客户分页结果
     */
    Page<BaseCustomer> pageCustomers(CustomerQueryDTO query);
}
