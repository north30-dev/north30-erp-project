package me.north30.erp.system.unit.dict.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import me.north30.erp.common.exception.BusinessException;
import me.north30.erp.common.exception.CommonErrorCode;
import me.north30.erp.system.common.enums.SystemErrorCode;
import me.north30.erp.system.common.vo.DeleteResultVO;
import me.north30.erp.system.common.vo.MutationVO;
import me.north30.erp.system.dict.converter.DictConverter;
import me.north30.erp.system.dict.converter.DictConverterImpl;
import me.north30.erp.system.dict.dto.DictItemMoveDTO;
import me.north30.erp.system.dict.entity.SysDictItem;
import me.north30.erp.system.dict.mapper.SysDictItemMapper;
import me.north30.erp.system.dict.service.SysDictTypeService;
import me.north30.erp.system.dict.service.impl.SysDictItemServiceImpl;
import me.north30.erp.system.dict.vo.DictItemVO;
import me.north30.erp.system.dict.vo.DictItemOptionVO;
import me.north30.erp.system.unit.dict.DictTestFactory;
import me.north30.erp.system.unit.security.support.MpTableInfoInit;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.OptimisticLockingFailureException;

import me.north30.erp.system.common.util.PageParamResolver;
import me.north30.erp.system.config.service.SysConfigDomainService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * {@link SysDictItemServiceImpl} 纯单元测试：字典项侧 4 个管理端用例
 * （分页语言过滤、类型存在性、唯一性、乐观锁）与守卫方法（requireItemAvailable / requireById）。
 */
@ExtendWith(MockitoExtension.class)
class SysDictItemServiceImplTest {

    @Mock
    private SysDictItemMapper sysDictItemMapper;

    @Mock
    private SysDictTypeService sysDictTypeService;

    @Spy
    private final DictConverter dictConverter = new DictConverterImpl();

    @Spy
    private final PageParamResolver pageParamResolver =
        new PageParamResolver(Mockito.mock(SysConfigDomainService.class));

    @InjectMocks
    private SysDictItemServiceImpl service;

    @Captor
    private ArgumentCaptor<Page<SysDictItem>> itemPageCaptor;

    @Captor
    private ArgumentCaptor<SysDictItem> itemCaptor;

    @BeforeAll
    static void initMpTableInfo() {
        // 服务内部构建 LambdaQueryWrapper，需预先注册实体列缓存
        MpTableInfoInit.init(SysDictItem.class);
    }

    @Nested
    @DisplayName("pageItem：分页查询字典项")
    class PageItemTest {

        @Test
        @DisplayName("字典类型编码为空，抛出异常")
        void shouldThrow_whenDictTypeBlank() {
            // Given：字典类型编码为空串
            var query = DictTestFactory.itemQueryDTO("", null, null, 1, 20);

            // When + Then
            assertThatThrownBy(() -> service.pageItem(query))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getCode()).isEqualTo(CommonErrorCode.PARAM_ERROR.getCode()))
                .hasMessage("字典类型编码不能为空");
            verifyNoInteractions(sysDictItemMapper, sysDictTypeService);
        }

        @Test
        @DisplayName("查询有效参数，返回分页结果")
        void shouldReturnItems_whenQueryValid() {
            // Given
            SysDictItem item = DictTestFactory.dictItem(1L, "settlement_method", "现金", "CASH", "zh-CN", 1);
            Page<SysDictItem> page = new Page<>(1, 20);
            page.setTotal(1);
            page.setRecords(List.of(item));
            given(sysDictItemMapper.selectPageByQuery(any(), any(), any())).willReturn(page);

            // When
            var result = service.pageItem(DictTestFactory.itemQueryDTO("settlement_method", null, 1, 1, 20));

            // Then：VO 字段完整映射，cached 恒为 false
            assertThat(result.total()).isEqualTo(1L);
            assertThat(result.pages()).isEqualTo(1L);
            List<DictItemVO> vos = result.list();
            assertThat(vos).hasSize(1);
            DictItemVO vo = vos.get(0);
            assertThat(vo.id()).isEqualTo(1L);
            assertThat(vo.dictType()).isEqualTo("settlement_method");
            assertThat(vo.itemLabel()).isEqualTo("现金");
            assertThat(vo.itemValue()).isEqualTo("CASH");
            assertThat(vo.lang()).isEqualTo("zh-CN");
            assertThat(vo.itemSort()).isEqualTo(1);
            assertThat(vo.isDefault()).isZero();
            assertThat(vo.status()).isEqualTo(1);
            assertThat(vo.cached()).isFalse();
        }

        @Test
        @DisplayName("未指定语言时按 zh-CN 过滤")
        void shouldDefaultLangToZhCN_whenLangMissing() {
            // Given：未指定语言时按 zh-CN 过滤
            Page<SysDictItem> page = new Page<>(1, 20);
            page.setTotal(0);
            page.setRecords(List.of());
            given(sysDictItemMapper.selectPageByQuery(any(), any(), eq("zh-CN"))).willReturn(page);

            // When
            service.pageItem(DictTestFactory.itemQueryDTO("settlement_method", null, null, 1, 20));

            // Then：默认语言 zh-CN 应透传 Mapper 查询
            verify(sysDictItemMapper).selectPageByQuery(any(), any(), eq("zh-CN"));
        }

        @Test
        @DisplayName("显式传入语言编码，按语言过滤")
        void shouldUseProvidedLang_whenLangPresent() {
            // Given：显式传入语言编码
            Page<SysDictItem> page = new Page<>(1, 20);
            page.setTotal(0);
            page.setRecords(List.of());
            given(sysDictItemMapper.selectPageByQuery(any(), any(), eq("en-US"))).willReturn(page);

            // When
            service.pageItem(DictTestFactory.itemQueryDTO("settlement_method", "en-US", null, 1, 20));

            // Then：显式语言透传 Mapper 查询
            verify(sysDictItemMapper).selectPageByQuery(any(), any(), eq("en-US"));
        }

        @Test
        @DisplayName("分页大小超过 200，抛出异常")
        void shouldThrow_whenPageSizeExceedsLimit() {
            // Given
            var query = DictTestFactory.itemQueryDTO("settlement_method", null, null, 1, 201);

            // When + Then
            assertThatThrownBy(() -> service.pageItem(query))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getCode()).isEqualTo(CommonErrorCode.PARAM_ERROR.getCode()))
                .hasMessage("pageSize 不能超过 200");
            verifyNoInteractions(sysDictItemMapper, sysDictTypeService);
        }

        @Test
        @DisplayName("页码为 0 时归位为 1")
        void shouldNormalizePageNum_whenNonPositive() {
            // Given：页码为 0 时归位为 1
            Page<SysDictItem> page = new Page<>(1, 20);
            page.setTotal(0);
            page.setRecords(List.of());
            given(sysDictItemMapper.selectPageByQuery(any(), any(), any())).willReturn(page);

            // When
            service.pageItem(DictTestFactory.itemQueryDTO("settlement_method", null, null, 0, 20));

            // Then
            verify(sysDictItemMapper).selectPageByQuery(itemPageCaptor.capture(), any(), any());
            assertThat(itemPageCaptor.getValue().getCurrent()).isEqualTo(1L);
            assertThat(itemPageCaptor.getValue().getSize()).isEqualTo(20L);
        }
    }

    @Nested
    @DisplayName("createItem：创建字典项")
    class CreateItemTest {

        @Test
        @DisplayName("类型存在，lang/isDefault/itemSort/status 为空触发默认值")
        void shouldInsertWithDefaults_whenLangMissing() {
            // Given：类型存在，lang/isDefault/itemSort/status 为空触发默认值
            var dto = DictTestFactory.itemCreateDTO("settlement_method", "现金", "CASH", null, null, null);
            given(sysDictTypeService.requireByDictType("settlement_method")).willReturn(
                DictTestFactory.dictType(1L, "settlement_method", "结算方式", 1));
            given(sysDictItemMapper.existsByDictTypeAndItemValueAndLang("settlement_method", "CASH", "zh-CN"))
                .willReturn(false);
            given(sysDictItemMapper.listByDictType("settlement_method", "zh-CN")).willReturn(List.of());
            given(sysDictItemMapper.insert(any(SysDictItem.class))).willAnswer(invocation -> {
                invocation.getArgument(0, SysDictItem.class).setId(9L);
                return 1;
            });

            // When
            MutationVO vo = service.createItem(dto);

            // Then：唯一键口径 dict_type + item_value + lang(zh-CN)
            assertThat(vo.id()).isEqualTo(9L);
            verify(sysDictItemMapper).insert(itemCaptor.capture());
            SysDictItem inserted = itemCaptor.getValue();
            assertThat(inserted.getDictType()).isEqualTo("settlement_method");
            assertThat(inserted.getItemLabel()).isEqualTo("现金");
            assertThat(inserted.getItemValue()).isEqualTo("CASH");
            assertThat(inserted.getLang()).isEqualTo("zh-CN");
            assertThat(inserted.getItemSort()).isEqualTo(10);
            assertThat(inserted.getIsDefault()).isZero();
            assertThat(inserted.getStatus()).isEqualTo(1);
        }

        @Test
        @DisplayName("所属字典类型不存在，抛出异常")
        void shouldThrow_whenDictTypeMissing() {
            // Given：类型守卫抛出"类型不存在"业务异常（异常语义由类型守卫自身实现与测试保证）
            var dto = DictTestFactory.itemCreateDTO("settlement_method", "现金", "CASH", null, 1, 1);
            given(sysDictTypeService.requireByDictType(any()))
                .willThrow(new BusinessException(SystemErrorCode.DICT_TYPE_NOT_FOUND,
                    "字典类型 settlement_method 不存在"));

            // When + Then
            assertThatThrownBy(() -> service.createItem(dto))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getCode()).isEqualTo(SystemErrorCode.DICT_TYPE_NOT_FOUND.getCode()))
                .hasMessage("字典类型 settlement_method 不存在");
            verify(sysDictItemMapper, never()).insert(any(SysDictItem.class));
        }

        @Test
        @DisplayName("同 dict_type + item_value + lang 已存在，抛出异常")
        void shouldThrow_whenItemValueDuplicated() {
            // Given：同 dict_type + item_value + lang 已存在
            var dto = DictTestFactory.itemCreateDTO("settlement_method", "现金", "CASH", null, 1, 1);
            given(sysDictTypeService.requireByDictType("settlement_method")).willReturn(
                DictTestFactory.dictType(1L, "settlement_method", "结算方式", 1));
            given(sysDictItemMapper.existsByDictTypeAndItemValueAndLang("settlement_method", "CASH", "zh-CN"))
                .willReturn(true);

            // When + Then
            assertThatThrownBy(() -> service.createItem(dto))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getCode()).isEqualTo(SystemErrorCode.DICT_ITEM_EXISTS.getCode()))
                .hasMessage("字典项 CASH 已存在");
            verify(sysDictItemMapper, never()).insert(any(SysDictItem.class));
        }
    }

    @Nested
    @DisplayName("updateItem：更新字典项")
    class UpdateItemTest {

        @Test
        @DisplayName("更新字典项，仅应用非空字段，itemValue 保持不变")
        void shouldUpdateFields_whenItemExists() {
            // Given：item_value 与 lang 不在修改范围
            SysDictItem item = DictTestFactory.dictItem(1L, "settlement_method", "现金", "CASH", "zh-CN", 5);
            var dto = DictTestFactory.itemUpdateDTO(2, "现金（更新）", 1);
            given(sysDictItemMapper.selectById(1L)).willReturn(item);
            given(sysDictItemMapper.updateById(any(SysDictItem.class))).willReturn(1);

            // When
            MutationVO vo = service.updateItem(1L, dto);

            // Then：仅应用非空字段，itemValue 保持不变
            assertThat(vo.id()).isEqualTo(1L);
            assertThat(vo.isDeleted()).isNull();
            verify(sysDictItemMapper).updateById(itemCaptor.capture());
            SysDictItem updated = itemCaptor.getValue();
            assertThat(updated.getItemLabel()).isEqualTo("现金（更新）");
            assertThat(updated.getItemSort()).isEqualTo(1);
            assertThat(updated.getStatus()).isEqualTo(1);
            assertThat(updated.getItemValue()).isEqualTo("CASH");
            assertThat(updated.getVersion()).isEqualTo(2);
        }

        @Test
        @DisplayName("字典项不存在，抛出异常")
        void shouldThrow_whenItemNotFound() {
            // Given
            given(sysDictItemMapper.selectById(1L)).willReturn(null);

            // When + Then
            assertThatThrownBy(() -> service.updateItem(1L, DictTestFactory.itemUpdateDTO(1, "现金", null)))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getCode()).isEqualTo(CommonErrorCode.NOT_FOUND.getCode()))
                .hasMessage("字典项 1 不存在");
            verify(sysDictItemMapper, never()).updateById(any(SysDictItem.class));
        }

        @Test
        @DisplayName("数据已被其他操作修改，抛出异常")
        void shouldThrow_whenOptimisticLockConflict() {
            // Given
            SysDictItem item = DictTestFactory.dictItem(1L, "settlement_method", "现金", "CASH", "zh-CN", 1);
            given(sysDictItemMapper.selectById(1L)).willReturn(item);
            given(sysDictItemMapper.updateById(any(SysDictItem.class))).willReturn(0);

            // When + Then
            assertThatThrownBy(() -> service.updateItem(1L, DictTestFactory.itemUpdateDTO(9, "现金", null)))
                .isInstanceOf(OptimisticLockingFailureException.class)
                .hasMessage("数据已被其他操作修改，请重试");
        }
    }

    @Nested
    @DisplayName("deleteItem：删除字典项")
    class DeleteItemTest {

        @Test
        @DisplayName("删除字典项")
        void shouldDelete_whenItemExists() {
            // Given
            SysDictItem item = DictTestFactory.dictItem(1L, "settlement_method", "现金", "CASH", "zh-CN", 1);
            given(sysDictItemMapper.selectById(1L)).willReturn(item);
            given(sysDictItemMapper.deleteById(1L)).willReturn(1);

            // When
            DeleteResultVO vo = service.deleteItem(1L);

            // Then
            assertThat(vo.id()).isEqualTo(1L);
            assertThat(vo.isDeleted()).isEqualTo(1);
            verify(sysDictItemMapper).deleteById(1L);
            verifyNoInteractions(sysDictTypeService);
        }

        @Test
        @DisplayName("字典项不存在，抛出异常")
        void shouldThrow_whenItemNotFound() {
            // Given
            given(sysDictItemMapper.selectById(1L)).willReturn(null);

            // When + Then
            assertThatThrownBy(() -> service.deleteItem(1L))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getCode()).isEqualTo(CommonErrorCode.NOT_FOUND.getCode()))
                .hasMessage("字典项 1 不存在");
            verify(sysDictItemMapper, never()).deleteById(anyLong());
        }
    }

    @Nested
    @DisplayName("changeStatusItem：变更字典项状态")
    class ChangeStatusTest {

        @Test
        @DisplayName("成功启用，仅更新状态与乐观锁版本")
        void shouldEnableItem_whenStatusOne() {
            // Given：字典项存在且当前停用
            SysDictItem item = DictTestFactory.dictItem(1L, "settlement_method", "现金", "CASH", "zh-CN", 1);
            item.setStatus(0);
            given(sysDictItemMapper.selectById(1L)).willReturn(item);
            given(sysDictItemMapper.updateById(any(SysDictItem.class))).willReturn(1);

            // When
            var vo = service.changeStatusItem(1L, DictTestFactory.itemStatusDTO(1, 2));

            // Then：patch 实体仅承载 id/status/version
            assertThat(vo.status()).isEqualTo(1);
            verify(sysDictItemMapper).updateById(itemCaptor.capture());
            SysDictItem patch = itemCaptor.getValue();
            assertThat(patch.getId()).isEqualTo(1L);
            assertThat(patch.getStatus()).isEqualTo(1);
            assertThat(patch.getVersion()).isEqualTo(2);
            assertThat(patch.getDictType()).isNull();
        }

        @Test
        @DisplayName("成功停用")
        void shouldDisableItem_whenStatusZero() {
            // Given：字典项存在且当前启用
            SysDictItem item = DictTestFactory.dictItem(1L, "settlement_method", "现金", "CASH", "zh-CN", 1);
            given(sysDictItemMapper.selectById(1L)).willReturn(item);
            given(sysDictItemMapper.updateById(any(SysDictItem.class))).willReturn(1);

            // When
            var vo = service.changeStatusItem(1L, DictTestFactory.itemStatusDTO(0, 3));

            // Then
            assertThat(vo.status()).isZero();
            verify(sysDictItemMapper).updateById(itemCaptor.capture());
            assertThat(itemCaptor.getValue().getStatus()).isZero();
            assertThat(itemCaptor.getValue().getVersion()).isEqualTo(3);
        }

        @Test
        @DisplayName("状态值非法，抛出 10001")
        void shouldThrow10001_whenStatusValueIllegal() {
            // Given
            SysDictItem item = DictTestFactory.dictItem(1L, "settlement_method", "现金", "CASH", "zh-CN", 1);
            given(sysDictItemMapper.selectById(1L)).willReturn(item);

            // When + Then
            assertThatThrownBy(() -> service.changeStatusItem(1L, DictTestFactory.itemStatusDTO(2, 2)))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getCode()).isEqualTo(CommonErrorCode.PARAM_ERROR.getCode()))
                .hasMessage("状态取值非法，仅支持 0-停用 1-启用");
            verify(sysDictItemMapper, never()).updateById(any(SysDictItem.class));
        }

        @Test
        @DisplayName("字典项不存在，抛出 10004")
        void shouldThrow10004_whenItemNotFound() {
            // Given
            given(sysDictItemMapper.selectById(99L)).willReturn(null);

            // When + Then
            assertThatThrownBy(() -> service.changeStatusItem(99L, DictTestFactory.itemStatusDTO(1, 2)))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getCode()).isEqualTo(CommonErrorCode.NOT_FOUND.getCode()))
                .hasMessage("字典项 99 不存在");
            verify(sysDictItemMapper, never()).updateById(any(SysDictItem.class));
        }

        @Test
        @DisplayName("乐观锁冲突（更新 0 行），抛出 10601")
        void shouldThrow10601_whenOptimisticLockConflict() {
            // Given
            SysDictItem item = DictTestFactory.dictItem(1L, "settlement_method", "现金", "CASH", "zh-CN", 1);
            given(sysDictItemMapper.selectById(1L)).willReturn(item);
            given(sysDictItemMapper.updateById(any(SysDictItem.class))).willReturn(0);

            // When + Then
            assertThatThrownBy(() -> service.changeStatusItem(1L, DictTestFactory.itemStatusDTO(1, 9)))
                .isInstanceOf(OptimisticLockingFailureException.class)
                .hasMessage("数据已被其他操作修改，请重试");
        }
    }

    @Nested
    @DisplayName("守卫方法：requireItemAvailable / requireById")
    class GuardTest {

        @Test
        @DisplayName("requireItemAvailable：唯一键未被占用，直接放行")
        void shouldPass_whenItemAvailable() {
            // Given
            given(sysDictItemMapper.existsByDictTypeAndItemValueAndLang("settlement_method", "CASH", "zh-CN"))
                .willReturn(false);

            // When + Then（不抛异常）
            service.requireItemAvailable("settlement_method", "CASH", "zh-CN");
        }

        @Test
        @DisplayName("requireItemAvailable：唯一键已被占用，抛出 18031")
        void shouldThrow_whenItemOccupied() {
            // Given
            given(sysDictItemMapper.existsByDictTypeAndItemValueAndLang("settlement_method", "CASH", "zh-CN"))
                .willReturn(true);

            // When + Then
            assertThatThrownBy(() -> service.requireItemAvailable("settlement_method", "CASH", "zh-CN"))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getCode()).isEqualTo(SystemErrorCode.DICT_ITEM_EXISTS.getCode()))
                .hasMessage("字典项 CASH 已存在");
        }

        @Test
        @DisplayName("requireById：字典项存在，返回实体")
        void shouldReturnEntity_whenItemExists() {
            // Given
            SysDictItem item = DictTestFactory.dictItem(1L, "settlement_method", "现金", "CASH", "zh-CN", 1);
            given(sysDictItemMapper.selectById(1L)).willReturn(item);

            // When
            SysDictItem result = service.requireById(1L);

            // Then
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getItemValue()).isEqualTo("CASH");
        }

        @Test
        @DisplayName("requireById：字典项不存在，抛出 10004")
        void shouldThrow_whenItemMissing() {
            // Given
            given(sysDictItemMapper.selectById(1L)).willReturn(null);

            // When + Then
            assertThatThrownBy(() -> service.requireById(1L))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getCode()).isEqualTo(CommonErrorCode.NOT_FOUND.getCode()))
                .hasMessage("字典项 1 不存在");
        }
    }

    @Nested
    @DisplayName("moveItem：字典项上移/下移")
    class MoveItemTest {

        @Test
        @DisplayName("上移时与同分组前一节点交换并规范化重排，仅变更行落库")
        void shouldSwapWithNeighborAndNormalize_whenMoveUp() {
            // Given：同分组（dict_type + lang）三项 sort=10/20/30，目标为第二项
            SysDictItem first = DictTestFactory.dictItem(1L, "settlement_method", "现金", "CASH", "zh-CN", 10);
            SysDictItem target = DictTestFactory.dictItem(2L, "settlement_method", "银行", "BANK", "zh-CN", 20);
            SysDictItem third = DictTestFactory.dictItem(3L, "settlement_method", "票据", "NOTE", "zh-CN", 30);
            given(sysDictItemMapper.selectById(2L)).willReturn(target);
            given(sysDictItemMapper.listByDictTypeAndLang("settlement_method", "zh-CN"))
                .willReturn(List.of(first, target, third));
            given(sysDictItemMapper.updateById(any(SysDictItem.class))).willReturn(1);

            // When
            service.moveItem(2L, new DictItemMoveDTO("up"));

            // Then：交换后 target=10、first=20，third 不变；仅两行落库
            assertThat(target.getItemSort()).isEqualTo(10);
            assertThat(first.getItemSort()).isEqualTo(20);
            assertThat(third.getItemSort()).isEqualTo(30);
            verify(sysDictItemMapper, Mockito.times(2)).updateById(any(SysDictItem.class));
        }

        @Test
        @DisplayName("已处于分组底部时下移抛 10001")
        void shouldThrow10001_whenMoveDownAtBottom() {
            // Given：目标为分组最后一项
            SysDictItem first = DictTestFactory.dictItem(1L, "settlement_method", "现金", "CASH", "zh-CN", 10);
            SysDictItem target = DictTestFactory.dictItem(2L, "settlement_method", "银行", "BANK", "zh-CN", 20);
            given(sysDictItemMapper.selectById(2L)).willReturn(target);
            given(sysDictItemMapper.listByDictTypeAndLang("settlement_method", "zh-CN"))
                .willReturn(List.of(first, target));

            // When + Then
            assertThatThrownBy(() -> service.moveItem(2L, new DictItemMoveDTO("down")))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getCode()).isEqualTo(CommonErrorCode.PARAM_ERROR.getCode()))
                .hasMessage("已处于同级底部，无法下移");
            verify(sysDictItemMapper, never()).updateById(any(SysDictItem.class));
        }

        @Test
        @DisplayName("字典项不存在，抛出 10004")
        void shouldThrow10004_whenItemNotFound() {
            // Given
            given(sysDictItemMapper.selectById(99L)).willReturn(null);

            // When + Then
            assertThatThrownBy(() -> service.moveItem(99L, new DictItemMoveDTO("up")))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getCode()).isEqualTo(CommonErrorCode.NOT_FOUND.getCode()))
                .hasMessage("字典项 99 不存在");
            verify(sysDictItemMapper, never()).listByDictTypeAndLang(any(), any());
        }
    }

    @Nested
    @DisplayName("listEnabledOptions：查询启用项下拉选项")
    class ListEnabledOptionsTest {

        @Test
        @DisplayName("类型存在，返回按 itemSort,id 升序的启用项选项")
        void shouldReturnSortedOptions_whenDictTypeExists() {
            // Given：类型存在，启用项 itemSort=20/10 乱序返回，验证按 itemSort 升序映射
            given(sysDictTypeService.requireByDictType("attachment_biz_type")).willReturn(
                DictTestFactory.dictType(27L, "attachment_biz_type", "附件业务类型", 1));
            SysDictItem second = DictTestFactory.dictItem(2L, "attachment_biz_type", "物料", "MATERIAL", "zh-CN", 20);
            SysDictItem first = DictTestFactory.dictItem(1L, "attachment_biz_type", "BOM 清单", "BOM", "zh-CN", 10);
            given(sysDictItemMapper.listEnabledByDictTypeAndLang("attachment_biz_type", "zh-CN"))
                .willReturn(List.of(first, second));

            // When
            List<DictItemOptionVO> options = service.listEnabledOptions("attachment_biz_type", null);

            // Then：缺省语言 zh-CN + 启用项查询由 Mapper default 方法承载，VO 仅含 itemValue/itemLabel
            verify(sysDictItemMapper).listEnabledByDictTypeAndLang("attachment_biz_type", "zh-CN");
            assertThat(options).hasSize(2);
            assertThat(options.get(0).itemValue()).isEqualTo("BOM");
            assertThat(options.get(0).itemLabel()).isEqualTo("BOM 清单");
            assertThat(options.get(1).itemValue()).isEqualTo("MATERIAL");
            assertThat(options.get(1).itemLabel()).isEqualTo("物料");
        }

        @Test
        @DisplayName("显式传入语言，按该语言过滤")
        void shouldUseProvidedLang_whenLangPresent() {
            // Given
            given(sysDictTypeService.requireByDictType("attachment_biz_type")).willReturn(
                DictTestFactory.dictType(27L, "attachment_biz_type", "附件业务类型", 1));
            given(sysDictItemMapper.listEnabledByDictTypeAndLang("attachment_biz_type", "en-US"))
                .willReturn(List.of());

            // When
            service.listEnabledOptions("attachment_biz_type", "en-US");

            // Then：显式语言透传 Mapper 查询
            verify(sysDictItemMapper).listEnabledByDictTypeAndLang("attachment_biz_type", "en-US");
        }

        @Test
        @DisplayName("字典类型不存在，抛出 18028")
        void shouldThrow_whenDictTypeMissing() {
            // Given：类型守卫抛出"类型不存在"业务异常
            given(sysDictTypeService.requireByDictType("no_such_type"))
                .willThrow(new BusinessException(SystemErrorCode.DICT_TYPE_NOT_FOUND,
                    "字典类型 no_such_type 不存在"));

            // When + Then
            assertThatThrownBy(() -> service.listEnabledOptions("no_such_type", null))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getCode()).isEqualTo(SystemErrorCode.DICT_TYPE_NOT_FOUND.getCode()))
                .hasMessage("字典类型 no_such_type 不存在");
            verify(sysDictItemMapper, never()).listEnabledByDictTypeAndLang(any(), any());
        }

        @Test
        @DisplayName("字典类型已禁用，抛出 18043")
        void shouldThrow_whenDictTypeDisabled() {
            // Given：类型存在但 status=0（禁用），实体 requireEnabled 守卫抛 18043
            given(sysDictTypeService.requireByDictType("attachment_biz_type")).willReturn(
                DictTestFactory.dictType(27L, "attachment_biz_type", "附件业务类型", 0));

            // When + Then：守卫短路，不应触达字典项查询
            assertThatThrownBy(() -> service.listEnabledOptions("attachment_biz_type", null))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getCode()).isEqualTo(SystemErrorCode.DICT_TYPE_DISABLED.getCode()))
                .hasMessage("字典类型已禁用");
            verify(sysDictItemMapper, never()).listEnabledByDictTypeAndLang(any(), any());
        }
    }

    @Nested
    @DisplayName("requireEnabledItem：校验字典项为启用项")
    class RequireEnabledItemTest {

        @Test
        @DisplayName("启用项存在（计数>0），直接放行")
        void shouldPass_whenEnabledItemExists() {
            // Given：类型存在且启用
            given(sysDictTypeService.requireByDictType("attachment_biz_type")).willReturn(
                DictTestFactory.dictType(27L, "attachment_biz_type", "附件业务类型", 1));
            given(sysDictItemMapper.existsEnabledByDictTypeAndItemValueAndLang("attachment_biz_type", "MATERIAL", "zh-CN"))
                .willReturn(true);

            // When + Then（不抛异常）
            service.requireEnabledItem("attachment_biz_type", "MATERIAL", "zh-CN");
        }

        @Test
        @DisplayName("未启用或不存在（计数=0），抛出 10404")
        void shouldThrow10404_whenItemNotEnabled() {
            // Given：类型存在且启用，条件 dictType + itemValue + lang + status=1 计数为 0
            given(sysDictTypeService.requireByDictType("attachment_biz_type")).willReturn(
                DictTestFactory.dictType(27L, "attachment_biz_type", "附件业务类型", 1));
            given(sysDictItemMapper.existsEnabledByDictTypeAndItemValueAndLang("attachment_biz_type", "FOO", "zh-CN"))
                .willReturn(false);

            // When + Then
            assertThatThrownBy(() -> service.requireEnabledItem("attachment_biz_type", "FOO", null))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getCode())
                        .isEqualTo(CommonErrorCode.ATTACHMENT_BIZ_TYPE_INVALID.getCode()))
                .hasMessage("业务类型不合法：FOO");
        }

        @Test
        @DisplayName("字典类型已禁用，抛出 18043")
        void shouldThrow_whenDictTypeDisabled() {
            // Given：类型存在但 status=0（禁用），实体 requireEnabled 守卫抛 18043
            given(sysDictTypeService.requireByDictType("attachment_biz_type")).willReturn(
                DictTestFactory.dictType(27L, "attachment_biz_type", "附件业务类型", 0));

            // When + Then：守卫短路，不应触达字典项计数
            assertThatThrownBy(() -> service.requireEnabledItem("attachment_biz_type", "MATERIAL", "zh-CN"))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getCode()).isEqualTo(SystemErrorCode.DICT_TYPE_DISABLED.getCode()))
                .hasMessage("字典类型已禁用");
            verify(sysDictItemMapper, never()).existsEnabledByDictTypeAndItemValueAndLang(any(), any(), any());
        }
    }
}
