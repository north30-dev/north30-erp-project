package me.north30.erp.base.supplier.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.north30.erp.base.supplier.entity.BaseSupplier;

/**
 * 供应商主数据 Mapper（base_supplier）。
 * <p>由 MapperScan 扫描 {@code **.mapper} 包装配，不加 @Mapper 注解；
 * 带 Wrapper 的取数逻辑一律收敛为本接口 default 方法，Service/Strategy 禁止构造 Wrapper。</p>
 */
public interface BaseSupplierMapper extends BaseMapper<BaseSupplier> {
}
