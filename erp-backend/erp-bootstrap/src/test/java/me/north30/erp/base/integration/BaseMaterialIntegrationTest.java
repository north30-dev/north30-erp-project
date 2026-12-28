package me.north30.erp.base.integration;

import java.util.ArrayList;
import java.util.HashMap;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import me.north30.erp.base.common.enums.BaseErrorCode;
import me.north30.erp.common.exception.CommonErrorCode;
import me.north30.erp.system.integration.ApiIntegrationTest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;

/**
 * 物料主数据接口集成测试（/api/base/materials 与 /api/base/material-code-maps，接口文档 6.2，71-74 号）。
 * <p>覆盖：CRUD 全流程、编码生成联动（同分类下连续新增流水递增）、状态机全流转与非法流转负向、
 * 删除守卫与批量删除部分失败语义、校验负向（11005/11008/11016）、旧码映射唯一性冲突、导入导出、权限负向。</p>
 * <p>HTTP 状态口径（GlobalExceptionHandler 处理矩阵）：业务异常 422 + body.code 业务码；
 * 乐观锁冲突 409 + 10601；方法级越权 403 + 10003。</p>
 * <p>数据自建自清：</p>
 * <ul>
 *     <li>分类：冷门 92 段（一级 92、二级 9201/9202，避开种子分类与分类域集成测试常用段），
 *     惰性创建、树检索复用（@AfterAll 尝试删除后残留或部分残留均可自愈复用）。</li>
 *     <li>物料：名称/规格/品牌带随机后缀，创建时登记 {@code TRACKED_MATERIAL_IDS}，@AfterAll best-effort 删除。
 *     状态机约束「仅 0-新建可删」，已审核/启用/停用物料 API 不可删（11009），将随分类一起遗留（分类删除 11006），
 *     重跑不冲突（编码流水对既有前缀继续递增、四要素带后缀全局唯一）。</li>
 *     <li>旧码映射：MaterialCodeMapController 仅查询+新增、无删除接口，oldCode 唯一后缀保证重跑不冲突，不清理。</li>
 * </ul>
 */
@DisplayName("物料主数据接口集成测试")
class BaseMaterialIntegrationTest extends ApiIntegrationTest {

    private static final String MATERIAL_PATH = "/api/base/materials";
    private static final String CODE_MAP_PATH = "/api/base/material-code-maps";
    private static final String CATEGORY_PATH = "/api/base/material-categories";

    /** 冷门分类段：一级 92、二级 9201/9202（编码联动：二级 = 一级 + 2 位） */
    private static final String ROOT_CATEGORY_CODE = "92";
    private static final String LEAF_CATEGORY_CODE = "9201";
    private static final String LEAF_CATEGORY_CODE_2 = "9202";
    private static final String ROOT_CATEGORY_NAME = "集成测试一级分类_" + ROOT_CATEGORY_CODE;
    private static final String LEAF_CATEGORY_NAME = "集成测试叶子分类_" + LEAF_CATEGORY_CODE;
    private static final String LEAF_CATEGORY_NAME_2 = "集成测试叶子分类_" + LEAF_CATEGORY_CODE_2;

    /** 计量单位（字典 unit 真实 itemValue，惰性解析缓存；兜底 PCS——种子词表 value 为 PCS/SET/UNIT 等） */
    private static String unitValueCache;

    private String unitValue() {
        if (unitValueCache == null) {
            try {
                List<Map<String, Object>> options = given().port(port)
                    .header("Authorization", "Bearer " + adminToken())
                    .queryParam("dictType", "unit")
                    .when().get("/api/system/dict-items/options")
                    .then().statusCode(200)
                    .extract().jsonPath().getList("data");
                unitValueCache = (options != null && !options.isEmpty())
                    ? String.valueOf(options.get(0).get("itemValue")) : "PCS";
            } catch (Exception e) {
                unitValueCache = "PCS";
            }
        }
        return unitValueCache;
    }

    /** 标准成本（6 位小数字符串口径） */
    private static final String STANDARD_COST = "0.25";

    /** 共享分类静态态（@AfterAll 清理后置 null，下一嵌套类经树检索重建或复用） */
    private static Long rootCategoryId;
    private static Long leafCategoryId;
    private static Long leafCategoryId2;
    /** 叶子分类名称（采纳既有分类时取树中真实名称，供详情 categoryName 回填断言） */
    private static String leafCategoryName;

    /** 测试创建的物料 ID（@AfterAll best-effort 删除；非新建态物料 API 不可删，遗留见类注释） */
    private static final List<Long> TRACKED_MATERIAL_IDS = new ArrayList<>();

    /** admin token / 端口静态镜像：供 @AfterAll 静态清理使用（镜像基类 serverPort 惯例，首次建数据时捕获） */
    private static String cleanupToken;
    private static int cleanupPort;

    // ==================== 公共编排 ====================

    /** 捕获 @AfterAll 清理上下文（admin token 与端口为实例态，首次建数据时镜像为静态） */
    private void captureCleanupContext() {
        if (cleanupToken == null) {
            cleanupToken = adminToken();
            cleanupPort = port;
        }
    }

    /** 惰性准备共享分类：树检索优先复用（@AfterAll 残留场景自愈），缺失才新建 */
    private void ensureCategories() {
        captureCleanupContext();
        Map<String, Object> root = ensureCategory(ROOT_CATEGORY_CODE, ROOT_CATEGORY_NAME, 0L);
        rootCategoryId = asLong(root.get("id"));
        Map<String, Object> leaf = ensureCategory(LEAF_CATEGORY_CODE, LEAF_CATEGORY_NAME, rootCategoryId);
        leafCategoryId = asLong(leaf.get("id"));
        leafCategoryName = String.valueOf(leaf.get("categoryName"));
        Map<String, Object> leaf2 = ensureCategory(LEAF_CATEGORY_CODE_2, LEAF_CATEGORY_NAME_2, rootCategoryId);
        leafCategoryId2 = asLong(leaf2.get("id"));
    }

    /** 单个分类确保存在：树检索复用，缺失新建；返回树节点字段（id/categoryName） */
    private Map<String, Object> ensureCategory(String categoryCode, String categoryName, Long parentId) {
        Map<String, Object> found = findCategoryByCode(categoryCode);
        if (found != null) {
            return found;
        }
        Map<String, Object> body = new HashMap<>();
        body.put("categoryCode", categoryCode);
        body.put("categoryName", categoryName);
        body.put("parentId", parentId);
        body.put("status", 1);
        long id = given().port(port)
            .header("Authorization", "Bearer " + adminToken())
            .contentType(ContentType.JSON)
            .body(body)
            .when().post(CATEGORY_PATH)
            .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200))
            .extract().jsonPath().getLong("data.id");
        Map<String, Object> node = new HashMap<>();
        node.put("id", id);
        node.put("categoryName", categoryName);
        return node;
    }

    /** 经分类树按编码精确检索分类节点（两级拍平，查不到返回 null） */
    private Map<String, Object> findCategoryByCode(String categoryCode) {
        List<Map<String, Object>> roots = given().port(port)
            .header("Authorization", "Bearer " + adminToken())
            .when().get(CATEGORY_PATH + "/tree")
            .then().log().ifValidationFails().statusCode(200)
            .extract().jsonPath().getList("data");
        if (roots == null) {
            return null;
        }
        for (Map<String, Object> root : roots) {
            if (categoryCode.equals(root.get("categoryCode"))) {
                return root;
            }
            List<Map<String, Object>> children = (List<Map<String, Object>>) root.get("children");
            if (children != null) {
                for (Map<String, Object> child : children) {
                    if (categoryCode.equals(child.get("categoryCode"))) {
                        return child;
                    }
                }
            }
        }
        return null;
    }

    /** ID 取 Long（雪花 ID 经 Jackson 序列化为字符串，兼容数字/字符串两种形态） */
    private static long asLong(Object value) {
        return Long.parseLong(String.valueOf(value));
    }

    /** 新增物料请求体（materialType=1 原材料、sourceType=2 外购、金额 6 位小数字符串） */
    private Map<String, Object> materialBody(Long categoryId, String materialName, String spec, String brand,
                                             String unit) {
        Map<String, Object> body = new HashMap<>();
        body.put("materialName", materialName);
        body.put("spec", spec);
        body.put("brand", brand);
        body.put("categoryId", categoryId);
        body.put("materialType", 1);
        body.put("sourceType", 2);
        body.put("unit", unit);
        body.put("standardCost", STANDARD_COST);
        return body;
    }

    /** 新增物料（登记 @AfterAll 清理），返回完整响应（data.id/data.materialCode/data.status） */
    private Response createMaterial(Long categoryId, String materialName, String spec, String brand, String unit) {
        Response response = given().port(port)
            .header("Authorization", "Bearer " + adminToken())
            .contentType(ContentType.JSON)
            .body(materialBody(categoryId, materialName, spec, brand, unit))
            .when().post(MATERIAL_PATH)
            .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200))
            .extract().response();
        TRACKED_MATERIAL_IDS.add(response.jsonPath().getLong("data.id"));
        return response;
    }

    /** 物料详情（200 + code 200 口径） */
    private Response getMaterialDetail(long id) {
        return given().port(port)
            .header("Authorization", "Bearer " + adminToken())
            .when().get(MATERIAL_PATH + "/" + id)
            .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200))
            .extract().response();
    }

    /** 审核通过（0-新建 → 1-审核） */
    private void approveMaterial(long id) {
        given().port(port)
            .header("Authorization", "Bearer " + adminToken())
            .contentType(ContentType.JSON)
            .body(Map.of("approved", true))
            .when().post(MATERIAL_PATH + "/" + id + "/approve")
            .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200))
            .body("data.status", equalTo(1));
    }

    /** 启用（1-审核 → 2-启用） */
    private void enableMaterial(long id) {
        given().port(port)
            .header("Authorization", "Bearer " + adminToken())
            .when().post(MATERIAL_PATH + "/" + id + "/enable")
            .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200))
            .body("data.status", equalTo(2));
    }

    /** 新增物料业务负向断言（BusinessException 统一 HTTP 422 + body.code 业务码） */
    private void createMaterialExpectingBusinessError(Map<String, Object> body, int expectedErrorCode) {
        given().port(port)
            .header("Authorization", "Bearer " + adminToken())
            .contentType(ContentType.JSON)
            .body(body)
            .when().post(MATERIAL_PATH)
            .then().log().ifValidationFails().statusCode(422)
            .body("code", equalTo(expectedErrorCode));
    }

    // ==================== 类级清理 ====================

    /**
     * 类级清理（随各嵌套类多次执行，幂等 best-effort）：物料（仅 0-新建可删，其余 11009 静默忽略）
     * → 分类（先叶子后一级，挂载物料未清干净时 11006 静默忽略）；旧码映射无删除接口，跳过。
     */
    @AfterAll
    static void cleanupTestData() {
        if (cleanupToken == null) {
            return;
        }
        for (Long id : TRACKED_MATERIAL_IDS) {
            given().port(cleanupPort).header("Authorization", "Bearer " + cleanupToken)
                .when().delete(MATERIAL_PATH + "/" + id);
        }
        TRACKED_MATERIAL_IDS.clear();
        deleteCategoryQuietly(leafCategoryId2);
        deleteCategoryQuietly(leafCategoryId);
        deleteCategoryQuietly(rootCategoryId);
        leafCategoryId = null;
        leafCategoryId2 = null;
        rootCategoryId = null;
        leafCategoryName = null;
    }

    /** 静默删除分类（清理失败不阻断测试——挂载物料遗留时 11006 属预期） */
    private static void deleteCategoryQuietly(Long categoryId) {
        if (categoryId != null) {
            given().port(cleanupPort).header("Authorization", "Bearer " + cleanupToken)
                .when().delete(CATEGORY_PATH + "/" + categoryId);
        }
    }

    // ==================== 用例分组 ====================

    @Nested
    @DisplayName("新增物料与编码生成联动")
    class CreateTest {

        @Test
        @DisplayName("叶子分类+合法参数，新增成功且编码为分类前4位+6位流水、初始状态0")
        void shouldCreateMaterial_whenValidBodyWithLeafCategory() {
            // Given：共享叶子分类
            ensureCategories();
            String name = "集成测试物料_" + suffix();

            // When：新增物料
            Response response = createMaterial(leafCategoryId, name, "规格A", "品牌A", unitValue());
            String materialCode = response.jsonPath().getString("data.materialCode");

            // Then：编码 = 分类编码前 4 位 + 6 位流水；初始状态 0-新建（新增响应仅回 id/materialCode/status）
            assertThat(materialCode).matches("^" + LEAF_CATEGORY_CODE + "\\d{6}$");
            assertThat(response.jsonPath().getLong("data.id")).isPositive();
            assertThat(response.jsonPath().getInt("data.status")).isEqualTo(0);
        }

        @Test
        @DisplayName("同分类下连续新增两个物料，编码流水递增")
        void shouldIncrementSequence_whenCreateSecondMaterialInSameCategory() {
            // Given：同一叶子分类
            ensureCategories();

            // When：同分类连续新增两个物料
            String firstCode = createMaterial(leafCategoryId, "流水递增一_" + suffix(), "规格B1", "品牌B1", unitValue())
                .jsonPath().getString("data.materialCode");
            String secondCode = createMaterial(leafCategoryId, "流水递增二_" + suffix(), "规格B2", "品牌B2", unitValue())
                .jsonPath().getString("data.materialCode");

            // Then：同前缀，6 位流水 +1（编码生成联动重点用例）
            assertThat(firstCode).startsWith(LEAF_CATEGORY_CODE);
            assertThat(secondCode).startsWith(LEAF_CATEGORY_CODE);
            long firstSeq = Long.parseLong(firstCode.substring(LEAF_CATEGORY_CODE.length()));
            long secondSeq = Long.parseLong(secondCode.substring(LEAF_CATEGORY_CODE.length()));
            assertThat(secondSeq).isEqualTo(firstSeq + 1);
        }
    }

    @Nested
    @DisplayName("详情/分页/按编码查询")
    class QueryTest {

        @Test
        @DisplayName("按ID查详情，回填分类名称且金额为6位小数字符串")
        void shouldReturnDetailWithCategoryName_whenGetById() {
            // Given
            ensureCategories();
            String name = "集成测试物料_" + suffix();
            long id = createMaterial(leafCategoryId, name, "规格C", "品牌C", unitValue())
                .jsonPath().getLong("data.id");

            // When / Then：详情含 categoryName 回填、标准成本 0.25 → 6 位小数 "0.250000"、乐观锁版本初始 0
            Response detail = getMaterialDetail(id);
            assertThat(detail.jsonPath().getString("data.materialName")).isEqualTo(name);
            assertThat(detail.jsonPath().getString("data.categoryName")).isEqualTo(leafCategoryName);
            assertThat(detail.jsonPath().getString("data.standardCost")).isEqualTo("0.250000");
            assertThat(detail.jsonPath().getString("data.unit")).isEqualTo(unitValue());
            assertThat(detail.jsonPath().getInt("data.version")).isEqualTo(0);
        }

        @Test
        @DisplayName("按名称模糊过滤分页，新建物料在列表中可见")
        void shouldReturnMaterialInPage_whenFilterByMaterialName() {
            // Given
            ensureCategories();
            String name = "分页可见物料_" + suffix();
            createMaterial(leafCategoryId, name, "规格D", "品牌D", unitValue());

            // When：按名称模糊过滤分页
            Response page = given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .queryParam("materialName", name)
                .queryParam("pageNum", 1)
                .queryParam("pageSize", 20)
                .when().get(MATERIAL_PATH)
                .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200))
                .extract().response();

            // Then：列表可见
            assertThat(page.jsonPath().getLong("data.total")).isGreaterThanOrEqualTo(1);
            List<Map<String, Object>> list = page.jsonPath().getList("data.list");
            assertThat(list).anySatisfy(item -> assertThat(item.get("materialName")).isEqualTo(name));
        }

        @Test
        @DisplayName("按编码查询物料，返回详情")
        void shouldReturnDetail_whenGetByCode() {
            // Given
            ensureCategories();
            String name = "按编码查询_" + suffix();
            String materialCode = createMaterial(leafCategoryId, name, "规格E", "品牌E", unitValue())
                .jsonPath().getString("data.materialCode");

            // When / Then
            Response detail = given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .queryParam("materialCode", materialCode)
                .when().get(MATERIAL_PATH + "/by-code")
                .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200))
                .extract().response();
            assertThat(detail.jsonPath().getString("data.materialCode")).isEqualTo(materialCode);
            assertThat(detail.jsonPath().getString("data.materialName")).isEqualTo(name);
        }
    }

    @Nested
    @DisplayName("修改物料（乐观锁）")
    class UpdateTest {

        @Test
        @DisplayName("version匹配，修改名称成功且版本递增")
        void shouldUpdateName_whenVersionMatched() {
            // Given：version 经详情获取（新增响应不含 version）
            ensureCategories();
            long id = createMaterial(leafCategoryId2, "修改前物料_" + suffix(), "规格F", "品牌F", unitValue())
                .jsonPath().getLong("data.id");
            int version = getMaterialDetail(id).jsonPath().getInt("data.version");

            // When：部分更新（仅改名称）
            String newName = "修改后物料_" + suffix();
            given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON)
                .body(Map.of("materialName", newName, "version", version))
                .when().put(MATERIAL_PATH + "/" + id)
                .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200));

            // Then：名称已变更，乐观锁版本 +1
            Response detail = getMaterialDetail(id);
            assertThat(detail.jsonPath().getString("data.materialName")).isEqualTo(newName);
            assertThat(detail.jsonPath().getInt("data.version")).isEqualTo(version + 1);
        }

        @Test
        @DisplayName("旧version再次修改，返回409乐观锁冲突(10601)")
        void shouldReturn409With10601_whenVersionStale() {
            // Given：先正常修改一次，版本 0 → 1
            ensureCategories();
            long id = createMaterial(leafCategoryId2, "乐观锁物料_" + suffix(), "规格G", "品牌G", unitValue())
                .jsonPath().getLong("data.id");
            int version = getMaterialDetail(id).jsonPath().getInt("data.version");
            given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON)
                .body(Map.of("materialName", "首次改名_" + suffix(), "version", version))
                .when().put(MATERIAL_PATH + "/" + id)
                .then().log().ifValidationFails().statusCode(200);

            // When / Then：携带旧 version 再改 → 409 + 10601（GlobalExceptionHandler 乐观锁矩阵）
            given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON)
                .body(Map.of("materialName", "冲突改名_" + suffix(), "version", version))
                .when().put(MATERIAL_PATH + "/" + id)
                .then().log().ifValidationFails().statusCode(409)
                .body("code", equalTo(CommonErrorCode.OPTIMISTIC_LOCK_CONFLICT.getCode()));
        }
    }

    @Nested
    @DisplayName("状态机流转")
    class StatusFlowTest {

        @Test
        @DisplayName("审核→启用→停用全流转，状态依次 1/2/3 且停用原因落备注")
        void shouldFlowFullLifecycle_whenAuditEnableDisable() {
            // Given：新建物料（状态 0）
            ensureCategories();
            long id = createMaterial(leafCategoryId, "全流转物料_" + suffix(), "规格H", "品牌H", unitValue())
                .jsonPath().getLong("data.id");

            // When / Then：0 → 1 审核
            given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON)
                .body(Map.of("approved", true))
                .when().post(MATERIAL_PATH + "/" + id + "/approve")
                .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200))
                .body("data.status", equalTo(1));

            // 1 → 2 启用
            enableMaterial(id);
            assertThat(getMaterialDetail(id).jsonPath().getInt("data.status")).isEqualTo(2);

            // 2 → 3 停用（原因落 base_material.remark）
            given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON)
                .body(Map.of("reason", "测试停用"))
                .when().post(MATERIAL_PATH + "/" + id + "/disable")
                .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200))
                .body("data.status", equalTo(3));
            Response detail = getMaterialDetail(id);
            assertThat(detail.jsonPath().getInt("data.status")).isEqualTo(3);
            assertThat(detail.jsonPath().getString("data.remark")).isEqualTo("测试停用");
        }

        @Test
        @DisplayName("新建物料直接启用，返回422/11010未审核")
        void shouldReturn11010_whenEnableNewMaterialDirectly() {
            // Given：新建物料（状态 0）
            ensureCategories();
            long id = createMaterial(leafCategoryId, "未审先启_" + suffix(), "规格I", "品牌I", unitValue())
                .jsonPath().getLong("data.id");

            // When / Then：跳过审核直接启用 → 11010
            given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .when().post(MATERIAL_PATH + "/" + id + "/enable")
                .then().log().ifValidationFails().statusCode(422)
                .body("code", equalTo(BaseErrorCode.MATERIAL_NOT_AUDITED.getCode()));
        }

        @Test
        @DisplayName("新建物料直接停用，返回422/11010须先审核")
        void shouldReturn11010_whenDisableNewMaterialDirectly() {
            // Given：新建物料（状态 0）
            ensureCategories();
            long id = createMaterial(leafCategoryId, "未审先停_" + suffix(), "规格J", "品牌J", unitValue())
                .jsonPath().getLong("data.id");

            // When / Then：跳过审核直接停用 → 11010
            given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON)
                .body(Map.of("reason", "测试停用"))
                .when().post(MATERIAL_PATH + "/" + id + "/disable")
                .then().log().ifValidationFails().statusCode(422)
                .body("code", equalTo(BaseErrorCode.MATERIAL_NOT_AUDITED.getCode()));
        }

        @Test
        @DisplayName("已启用物料再次审核，返回422/11010非法流转")
        void shouldReturn11010_whenAuditEnabledMaterial() {
            // Given：物料推进到启用态（状态 2）
            ensureCategories();
            long id = createMaterial(leafCategoryId, "启用再审_" + suffix(), "规格K", "品牌K", unitValue())
                .jsonPath().getLong("data.id");
            approveMaterial(id);
            enableMaterial(id);

            // When / Then：已启用物料再 audit → 11010
            given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON)
                .body(Map.of("approved", true))
                .when().post(MATERIAL_PATH + "/" + id + "/approve")
                .then().log().ifValidationFails().statusCode(422)
                .body("code", equalTo(BaseErrorCode.MATERIAL_NOT_AUDITED.getCode()));
        }
    }

    @Nested
    @DisplayName("删除守卫")
    class DeleteTest {

        @Test
        @DisplayName("新建物料删除成功，返回逻辑删除标记1")
        void shouldDeleteMaterial_whenStatusNew() {
            // Given：新建物料（状态 0）
            ensureCategories();
            long id = createMaterial(leafCategoryId, "待删物料_" + suffix(), "规格L", "品牌L", unitValue())
                .jsonPath().getLong("data.id");

            // When / Then：仅 0-新建可删，逻辑删除
            given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .when().delete(MATERIAL_PATH + "/" + id)
                .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200))
                .body("data.isDeleted", equalTo(1));
        }

        @Test
        @DisplayName("启用态物料删除，返回422/11009不可删除")
        void shouldReturn11009_whenDeleteEnabledMaterial() {
            // Given：物料推进到启用态（状态 2）
            ensureCategories();
            long id = createMaterial(leafCategoryId, "启用物料_" + suffix(), "规格M", "品牌M", unitValue())
                .jsonPath().getLong("data.id");
            approveMaterial(id);
            enableMaterial(id);

            // When / Then：非新建状态不可删除 → 11009
            given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .when().delete(MATERIAL_PATH + "/" + id)
                .then().log().ifValidationFails().statusCode(422)
                .body("code", equalTo(BaseErrorCode.MATERIAL_ENABLED_UNDELETABLE.getCode()));
        }
    }

    @Nested
    @DisplayName("批量删除（部分失败语义）")
    class BatchDeleteTest {

        @Test
        @DisplayName("混合有效/启用态/不存在ID，成功1失败2且失败明细含11009与11002")
        void shouldReportPartialFailures_whenBatchDeleteMixedIds() {
            // Given：一个新建态（可删）+ 一个启用态（不可删）
            ensureCategories();
            long validId = createMaterial(leafCategoryId, "批删有效_" + suffix(), "规格N", "品牌N", unitValue())
                .jsonPath().getLong("data.id");
            long enabledId = createMaterial(leafCategoryId, "批删启用_" + suffix(), "规格O", "品牌O", unitValue())
                .jsonPath().getLong("data.id");
            approveMaterial(enabledId);
            enableMaterial(enabledId);

            // When：批量删除 [有效id, 启用态id, 不存在的999999999]
            Response response = given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON)
                .body(Map.of("ids", List.of(validId, enabledId, 999999999L)))
                .when().post(MATERIAL_PATH + "/batch-delete")
                .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200))
                .body("data.successCount", equalTo(1))
                .body("data.failCount", equalTo(2))
                .extract().response();

            // Then：失败明细逐行采集（11009 启用态不可删 / 11002 物料不存在），成功项照常删除
            List<Integer> errorCodes = response.jsonPath().getList("data.failures.errorCode");
            assertThat(errorCodes).contains(
                BaseErrorCode.MATERIAL_ENABLED_UNDELETABLE.getCode(),
                BaseErrorCode.MATERIAL_NOT_FOUND.getCode());
        }
    }

    @Nested
    @DisplayName("校验负向")
    class ValidationTest {

        @Test
        @DisplayName("categoryId指向一级分类（非叶子），返回422/11005")
        void shouldReturn11005_whenCategoryNotLeaf() {
            // Given：一级分类 92 已有下级 9201/9202，非叶子
            ensureCategories();
            Map<String, Object> body = materialBody(rootCategoryId, "挂错分类_" + suffix(), "规格P", "品牌P", unitValue());

            // When / Then
            createMaterialExpectingBusinessError(body, BaseErrorCode.MATERIAL_CATEGORY_NOT_LEAF.getCode());
        }

        @Test
        @DisplayName("unit不在字典unit取值内，返回422/11016")
        void shouldReturn11016_whenUnitNotInDict() {
            // Given：合法叶子分类 + 非法单位 xx
            ensureCategories();
            Map<String, Object> body = materialBody(leafCategoryId, "非法单位_" + suffix(), "规格Q", "品牌Q", "xx");

            // When / Then
            createMaterialExpectingBusinessError(body, BaseErrorCode.MATERIAL_UNIT_INVALID.getCode());
        }

        @Test
        @DisplayName("名称/规格/品牌/单位与既有物料完全相同，返回422/11008")
        void shouldReturn11008_whenFourElementsDuplicated() {
            // Given：既有物料（四要素：名称+规格+品牌+单位）
            ensureCategories();
            String name = "四要素重复_" + suffix();
            String spec = "四要素规格_" + suffix();
            String brand = "四要素品牌_" + suffix();
            createMaterial(leafCategoryId2, name, spec, brand, unitValue());

            // When / Then：四要素完全一致再新增 → 11008（仅提示不阻断数据合理性）
            Map<String, Object> body = materialBody(leafCategoryId2, name, spec, brand, unitValue());
            createMaterialExpectingBusinessError(body, BaseErrorCode.MATERIAL_DUPLICATED.getCode());
        }
    }

    @Nested
    @DisplayName("旧码映射")
    class CodeMapTest {

        @Test
        @DisplayName("newMaterialId指向存在物料，新增映射成功且回填新物料编码")
        void shouldCreateCodeMapWithNewMaterialCode_whenMaterialExists() {
            // Given：既有物料及其编码（新增响应不含编码，经详情回查）
            ensureCategories();
            long materialId = createMaterial(leafCategoryId, "映射物料_" + suffix(), "规格R", "品牌R", unitValue())
                .jsonPath().getLong("data.id");
            String materialCode = getMaterialDetail(materialId).jsonPath().getString("data.materialCode");
            String oldCode = "IT-OLD-" + suffix();

            // When / Then：映射新增，服务端回填 newMaterialCode
            Response response = given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON)
                .body(Map.of("oldCode", oldCode, "sourceDept", "采购部", "newMaterialId", materialId))
                .when().post(CODE_MAP_PATH)
                .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200))
                .extract().response();
            assertThat(response.jsonPath().getLong("data.id")).isPositive();
            assertThat(response.jsonPath().getString("data.newMaterialCode")).isEqualTo(materialCode);
        }

        @Test
        @DisplayName("重复提交同oldCode+sourceDept，返回422/11015")
        void shouldReturn11015_whenOldCodeAndDeptDuplicated() {
            // Given：已存在映射（oldCode 唯一后缀，映射无删除接口，重跑不冲突）
            ensureCategories();
            long materialId = createMaterial(leafCategoryId, "重复映射物料_" + suffix(), "规格S", "品牌S", unitValue())
                .jsonPath().getLong("data.id");
            String oldCode = "IT-DUP-" + suffix();
            Map<String, Object> body = Map.of("oldCode", oldCode, "sourceDept", "采购部", "newMaterialId", materialId);
            given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON)
                .body(body)
                .when().post(CODE_MAP_PATH)
                .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200));

            // When / Then：old_code + source_dept 完全相同再提交 → 11015
            given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON)
                .body(body)
                .when().post(CODE_MAP_PATH)
                .then().log().ifValidationFails().statusCode(422)
                .body("code", equalTo(BaseErrorCode.CODE_MAP_EXISTS.getCode()));
        }

        @Test
        @DisplayName("newMaterialId指向不存在物料，返回422/11002")
        void shouldReturn11002_whenNewMaterialIdNotExist() {
            // Given
            ensureCategories();
            Map<String, Object> body = Map.of("oldCode", "IT-GHOST-" + suffix(),
                "sourceDept", "采购部", "newMaterialId", 999999999L);

            // When / Then
            given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON)
                .body(body)
                .when().post(CODE_MAP_PATH)
                .then().log().ifValidationFails().statusCode(422)
                .body("code", equalTo(BaseErrorCode.MATERIAL_NOT_FOUND.getCode()));
        }

        @Test
        @DisplayName("按oldCode分页查询，映射可见且新物料编码正确")
        void shouldReturnCodeMapInPage_whenQueryByOldCode() {
            // Given
            ensureCategories();
            long materialId = createMaterial(leafCategoryId, "分页映射物料_" + suffix(), "规格T", "品牌T", unitValue())
                .jsonPath().getLong("data.id");
            String materialCode = getMaterialDetail(materialId).jsonPath().getString("data.materialCode");
            String oldCode = "IT-PAGE-" + suffix();
            given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON)
                .body(Map.of("oldCode", oldCode, "sourceDept", "采购部", "newMaterialId", materialId))
                .when().post(CODE_MAP_PATH)
                .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200));

            // When：按 oldCode 模糊分页
            Response page = given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .queryParam("oldCode", oldCode)
                .queryParam("pageNum", 1)
                .queryParam("pageSize", 20)
                .when().get(CODE_MAP_PATH)
                .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200))
                .extract().response();

            // Then：映射可见，newMaterialCode 回填正确
            assertThat(page.jsonPath().getLong("data.total")).isGreaterThanOrEqualTo(1);
            List<Map<String, Object>> list = page.jsonPath().getList("data.list");
            assertThat(list).anySatisfy(item -> {
                assertThat(item.get("oldCode")).isEqualTo(oldCode);
                assertThat(item.get("newMaterialCode")).isEqualTo(materialCode);
                assertThat(asLong(item.get("newMaterialId"))).isEqualTo(materialId);
            });
        }
    }

    @Nested
    @DisplayName("导出与模板")
    class ExportTest {

        @Test
        @DisplayName("列表导出CSV，HTTP 200且首三字节为UTF-8 BOM")
        void shouldReturnCsvWithUtf8Bom_whenExport() {
            // When / Then：CSV 文件流（UTF-8 BOM），RestAssured 字节级断言
            byte[] csv = given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .when().get(MATERIAL_PATH + "/export")
                .then().log().ifValidationFails().statusCode(200)
                .extract().response().asByteArray();
            assertThat(csv.length).isGreaterThan(3);
            assertThat(csv[0]).isEqualTo((byte) 0xEF);
            assertThat(csv[1]).isEqualTo((byte) 0xBB);
            assertThat(csv[2]).isEqualTo((byte) 0xBF);
        }

        @Test
        @DisplayName("导入模板下载，HTTP 200且首三字节为UTF-8 BOM")
        void shouldReturnTemplateWithUtf8Bom_whenDownloadImportTemplate() {
            // When / Then
            byte[] csv = given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .when().get(MATERIAL_PATH + "/import-template")
                .then().log().ifValidationFails().statusCode(200)
                .extract().response().asByteArray();
            assertThat(csv.length).isGreaterThan(3);
            assertThat(csv[0]).isEqualTo((byte) 0xEF);
            assertThat(csv[1]).isEqualTo((byte) 0xBB);
            assertThat(csv[2]).isEqualTo((byte) 0xBF);
        }
    }

    @Nested
    @DisplayName("物料导入")
    class ImportTest {

        @Test
        @DisplayName("SKIP_ERROR模式导入合法CSV行，successRows=1")
        void shouldImportOneRow_whenSkipErrorWithValidCsv() {
            // Given：23 列表头 + 单数据行（名称带后缀、叶子分类ID、类型 1、来源 2、单位个）
            ensureCategories();
            String name = "导入物料_" + suffix();
            List<String> header = List.of("物料名称*", "规格型号", "品牌", "物料分类ID*",
                "物料类型*(1原材料/2半成品/3成品/4辅料)", "来源类型*(1自制/2外购/3外协)", "计量单位*",
                "图号", "图号版本", "标准成本", "安全库存", "最大库存", "最小采购批量", "ABC分类(A/B/C)",
                "采购提前期", "生产提前期", "计价方法(0)", "是否批次管理(true/false)",
                "是否序列号管理(true/false)", "是否保质期管理(true/false)", "保质期天数", "参与MRP(0/1)", "备注");
            List<String> row = new ArrayList<>(List.of(name, "导入规格", "导入品牌",
                String.valueOf(leafCategoryId), "1", "2", unitValue()));
            while (row.size() < header.size()) {
                row.add("");
            }
            StringBuilder csv = new StringBuilder("\uFEFF");
            csv.append(String.join(",", header)).append("\r\n");
            // 字段含逗号/引号时需转义；本行字段无逗号，直接拼接
            csv.append(String.join(",", row)).append("\r\n");
            byte[] csvBytes = csv.toString().getBytes(StandardCharsets.UTF_8);

            // When：multipart 上传，SKIP_ERROR 模式
            Response response = given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .queryParam("mode", "SKIP_ERROR")
                .multiPart("file", "materials-it.csv", csvBytes, "text/csv")
                .when().post(MATERIAL_PATH + "/import")
                .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200))
                .extract().response();

            // Then：总行数/成功行/失败行
            assertThat(response.jsonPath().getInt("data.totalRows")).isEqualTo(1);
            assertThat(response.jsonPath().getInt("data.successRows")).isEqualTo(1);
            assertThat(response.jsonPath().getInt("data.failRows")).isEqualTo(0);

            // 清理：导入物料（状态 0 可删）登记后立即删除，失败留待 @AfterAll 兜底
            deleteMaterialByNameQuietly(name);
        }

        /** 按名称精确检索新建态物料并登记/删除（导入响应不含物料 ID，经分页回查） */
        private void deleteMaterialByNameQuietly(String materialName) {
            List<Map<String, Object>> list = given().port(port)
                .header("Authorization", "Bearer " + adminToken())
                .queryParam("materialName", materialName)
                .queryParam("pageNum", 1)
                .queryParam("pageSize", 10)
                .when().get(MATERIAL_PATH)
                .then().extract().jsonPath().getList("data.list");
            if (list == null) {
                return;
            }
            for (Map<String, Object> item : list) {
                if (materialName.equals(item.get("materialName"))) {
                    long id = asLong(item.get("id"));
                    TRACKED_MATERIAL_IDS.add(id);
                    given().port(port)
                        .header("Authorization", "Bearer " + adminToken())
                        .when().delete(MATERIAL_PATH + "/" + id);
                }
            }
        }
    }

    @Nested
    @DisplayName("权限负向")
    class AuthTest {

        @Test
        @DisplayName("低权限用户查询物料分页，返回403禁止访问")
        void shouldReturn403_whenLimitedUserListMaterials() {
            // When / Then：无 base:material:list 权限点 → 403 + 10003
            given().port(port)
                .header("Authorization", "Bearer " + limitedToken())
                .when().get(MATERIAL_PATH)
                .then().log().ifValidationFails().statusCode(403)
                .body("code", equalTo(CommonErrorCode.FORBIDDEN.getCode()));
        }
    }
}
