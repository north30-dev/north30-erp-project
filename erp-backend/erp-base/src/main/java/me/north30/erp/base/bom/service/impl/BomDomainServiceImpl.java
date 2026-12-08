package me.north30.erp.base.bom.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.north30.erp.base.bom.dto.BomQueryDTO;
import me.north30.erp.base.bom.entity.BaseBom;
import me.north30.erp.base.bom.entity.BaseBomItem;
import me.north30.erp.base.bom.mapper.BaseBomItemMapper;
import me.north30.erp.base.bom.mapper.BaseBomMapper;
import me.north30.erp.base.bom.service.BomDomainService;

/**
 * BOM 领域服务实现：承载本域业务规则（编号/版本唯一、同父件唯一生效版本、状态机流转、删除守卫）
 * 与本域 Mapper 网关（base_bom / base_bom_item）。
 * <p>领域服务只依赖本域 Mapper，不注入任何跨域服务；
 * 跨域数据（父件/子件物料编码、名称、类型校验）由应用服务层编排后作参数传入。</p>
 * <p>骨架阶段所有方法体统一抛出 UnsupportedOperationException，D3 W5 落业务实现。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BomDomainServiceImpl implements BomDomainService {

    private final BaseBomMapper baseBomMapper;
    private final BaseBomItemMapper baseBomItemMapper;

    @Override
    @Transactional(readOnly = true)
    public BaseBom requireBom(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BaseBom> pageBoms(BomQueryDTO query) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(readOnly = true)
    public List<BaseBom> listBoms(BomQueryDTO query) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(readOnly = true)
    public List<BaseBom> listByParentMaterialId(Long parentMaterialId) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(readOnly = true)
    public BaseBom requireActiveByParentMaterialId(Long parentMaterialId) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BaseBom insert(BaseBom bom) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertItems(List<BaseBomItem> items) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(readOnly = true)
    public List<BaseBomItem> listItemsByBomId(Long bomId) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(readOnly = true)
    public List<BaseBomItem> listItemsByChildMaterialId(Long childMaterialId) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteItemsByBomId(Long bomId) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRow(BaseBom bom) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        throw new UnsupportedOperationException("TODO: D3 W5 业务实现");
    }
}
