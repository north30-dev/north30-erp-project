package me.north30.erp.base.bom.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.north30.erp.base.bom.converter.BomConverter;
import me.north30.erp.base.bom.dto.BomApproveDTO;
import me.north30.erp.base.bom.dto.BomCreateDTO;
import me.north30.erp.base.bom.dto.BomCycleCheckDTO;
import me.north30.erp.base.bom.dto.BomEffectiveDTO;
import me.north30.erp.base.bom.dto.BomQueryDTO;
import me.north30.erp.base.bom.dto.BomSubmitDTO;
import me.north30.erp.base.bom.dto.BomUpdateDTO;
import me.north30.erp.base.bom.service.BomApplicationService;
import me.north30.erp.base.bom.service.BomDomainService;
import me.north30.erp.base.bom.vo.BomCycleCheckVO;
import me.north30.erp.base.bom.vo.BomDetailVO;
import me.north30.erp.base.bom.vo.BomMutationVO;
import me.north30.erp.base.bom.vo.BomTreeVO;
import me.north30.erp.base.bom.vo.BomVO;
import me.north30.erp.base.bom.vo.BomWhereUsedVO;
import me.north30.erp.common.result.PageResult;

/**
 * BOM 应用服务实现（纯编排骨架，D3 W5 落业务实现）。
 * <p>职责分工约定：状态机与删除守卫进实体/领域服务，纯规则与 Mapper 网关进
 * {@link BomDomainService}，DTO/VO 转换进 {@link BomConverter}；本类只负责
 * "跨域校验编排 → 转换 → 持久化 → 组装响应"。</p>
 * <p>骨架阶段所有方法体统一抛出 UnsupportedOperationException，
 * 业务错误码（11101-11199 号段占位）随业务实现一并落地。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BomApplicationServiceImpl implements BomApplicationService {

    private final BomDomainService bomDomainService;
    private final BomConverter bomConverter;

    /**
     * BOM 分页查询（父件编码/名称等展示字段经物料域批量接口回填，禁 N+1）。
     */
    @Override
    @Transactional(readOnly = true)
    public PageResult<BomVO> page(BomQueryDTO query) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * BOM 详情（头 + 明细集合）。
     */
    @Override
    @Transactional(readOnly = true)
    public BomDetailVO getDetail(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * BOM 多级展开树（递归构造 children，深度上限 10 层）。
     */
    @Override
    @Transactional(readOnly = true)
    public BomTreeVO getTree(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * 新增 BOM：编号服务端生成，初始 0-草稿，保存前须过环路检测。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BomMutationVO create(BomCreateDTO dto) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * 修改 BOM（仅 0-草稿可修改，部分更新 + 乐观锁，items 非 null 全量替换）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BomMutationVO update(Long id, BomUpdateDTO dto) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * 删除 BOM（仅 0-草稿可删除，头与明细一并逻辑删除）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * 提交审核（0-草稿 → 1-审核）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BomMutationVO submit(Long id, BomSubmitDTO dto) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * 审核（1-审核 → 通过进入待生效 / 驳回回 0-草稿）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BomMutationVO approve(Long id, BomApproveDTO dto) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * 生效（审核通过 → 2-生效，同父件原生效版本置 3-历史）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BomMutationVO effective(Long id, BomEffectiveDTO dto) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * 新版本（复制头与明细生成新草稿，bomVersion 递增）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BomMutationVO newVersion(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * 环路检测（parentMaterialId + items 现场校验）。
     */
    @Override
    @Transactional(readOnly = true)
    public BomCycleCheckVO cycleCheck(BomCycleCheckDTO dto) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    /**
     * BOM 反查（按子件物料 ID 反查引用它的 BOM 头集合）。
     */
    @Override
    @Transactional(readOnly = true)
    public List<BomWhereUsedVO> whereUsed(Long childMaterialId) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }
}
