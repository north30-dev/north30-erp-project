package me.north30.erp.base.integration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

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
 * 物料分类接口集成测试（/api/base/material-categories，接口文档 6.1，56-59 号 + spec 补齐的 move/启停）。
 * <p>每个用例组一个 @Nested 分组；数据自建自清：分类编码为定长数字（一级 2 位、二级 4 位）无法拼随机后缀，
 * 唯一性靠「冷门编码段候选 + 创建前查树跳过占用」保障，@AfterAll 按创建逆序兜底清理
 * （先删挂载物料再删子级最后删一级，规避 11006 删除守卫）。</p>
 * <p>HTTP 口径（GlobalExceptionHandler）：业务校验失败（BusinessException，含 10001/11006/11007）统一
 * HTTP 422、body.code 携带精确业务码；方法级越权 HTTP 403/10003；成功 HTTP 200/200。</p>
 */
@DisplayName("物料分类接口集成测试")
class BaseMaterialCategoryIntegrationTest extends ApiIntegrationTest {

    private static final String BASE_PATH = "/api/base/material-categories";
    private static final String MATERIAL_PATH = "/api/base/materials";
    private static final String DICT_UNIT_OPTIONS_PATH = "/api/system/dict-items/options";

    /** 一级分类候选编码段（81-89/91-99 冷门段，创建前查树跳过已占用编码，降低撞码概率） */
    private static final List<String> LEVEL1_CODE_CANDIDATES = List.of(
        "81", "82", "83", "84", "85", "86", "87", "88", "89",
        "91", "92", "93", "94", "95", "96", "97", "98", "99");

    /** 本轮运行已选用的一级编码（类内多用例防重复选取） */
    private static final Set<String> usedLevel1Codes = new HashSet<>();

    /** 自建资源登记：@AfterAll 兜底清理（先删物料再按创建逆序删分类） */
    private static final List<Long> createdMaterialIds = new ArrayList<>();
    private static final List<Long> createdCategoryIds = new ArrayList<>();

    /** 随机端口静态镜像：供 @AfterAll 静态清理使用（首次创建数据时捕获） */
    private static int serverPort;

    /** admin token 静态镜像：供 @AfterAll 静态清理使用（首次创建数据时捕获） */
    private static String cleanupToken;

    /** 树查询并拍平（断言树结构用） */
    private List<Map<String, Object>> flatTree() {
        Response response = given().port(port).header("Authorization", "Bearer " + adminToken())
            .when().get(BASE_PATH + "/tree")
            .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200))
            .extract().response();
        return flatten(response.jsonPath().getList("data"));
    }

    /** 树形结构拍平（递归 children，children 为 null 时无下级） */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> flatten(List<Map<String, Object>> nodes) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (nodes == null) {
            return result;
        }
        for (Map<String, Object> node : nodes) {
            result.add(node);
            result.addAll(flatten((List<Map<String, Object>>) node.get("children")));
        }
        return result;
    }

    /** 按分类编码在树中检索节点（查不到返回 null） */
    private Map<String, Object> findNodeByCode(String categoryCode) {
        return flatTree().stream()
            .filter(node -> categoryCode.equals(node.get("categoryCode")))
            .findFirst().orElse(null);
    }

    /** 节点数值字段取 int（兼容数字/字符串两种 JSON 形态） */
    private int intField(Map<String, Object> node, String field) {
        return Integer.parseInt(String.valueOf(node.get(field)));
    }

    /** ID 取 Long（雪花 ID 经 Jackson 序列化为字符串，兼容数字/字符串两种形态） */
    private long asLong(Object value) {
        return Long.parseLong(String.valueOf(value));
    }

    /** 领取一个未被占用的一级分类编码：候选段内查树跳过已占用编码与本轮已用编码 */
    private String acquireLevel1Code() {
        Set<String> occupied = flatTree().stream()
            .map(node -> String.valueOf(node.get("categoryCode")))
            .collect(Collectors.toSet());
        return LEVEL1_CODE_CANDIDATES.stream()
            .filter(code -> !occupied.contains(code) && !usedLevel1Codes.contains(code))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("候选编码段已全部占用，请扩充 LEVEL1_CODE_CANDIDATES"));
    }

    /** 新增分类（登记供 @AfterAll 清理），返回分类 ID */
    private long createCategory(String categoryCode, String categoryName, long parentId) {
        cleanupToken = adminToken();
        serverPort = port;
        Map<String, Object> body = new HashMap<>();
        body.put("categoryCode", categoryCode);
        body.put("categoryName", categoryName);
        body.put("parentId", parentId);
        long id = given().port(port).header("Authorization", "Bearer " + adminToken())
            .contentType(ContentType.JSON).body(body)
            .when().post(BASE_PATH)
            .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200))
            .extract().jsonPath().getLong("data.id");
        createdCategoryIds.add(id);
        usedLevel1Codes.add(categoryCode);
        return id;
    }

    /** 新增挂载在指定分类下的物料（unit 动态取字典 unit 首个启用项值），登记供 @AfterAll 清理，返回物料 ID */
    private long createMountedMaterial(long categoryId) {
        cleanupToken = adminToken();
        serverPort = port;
        // unit 兜底值取种子数据（01_seed.sql）字典 unit 的首个启用项 item_value（"PCS"）；
        // 选项接口异常/为空时仍可用兜底值创建，非法单位会被物料域 11016 校验拦截
        String unit = "PCS";
        Response optionsResponse = given().port(port)
            .header("Authorization", "Bearer " + adminToken())
            .queryParam("dictType", "unit")
            .when().get(DICT_UNIT_OPTIONS_PATH)
            .then().extract().response();
        List<Map<String, Object>> options = optionsResponse.statusCode() == 200
            ? optionsResponse.jsonPath().getList("data") : null;
        if (options != null && !options.isEmpty() && options.get(0).get("itemValue") != null) {
            unit = String.valueOf(options.get(0).get("itemValue"));
        }

        Map<String, Object> body = new HashMap<>();
        body.put("materialName", "集成测试挂载物料_" + suffix());
        body.put("categoryId", categoryId);
        body.put("materialType", 1);
        body.put("sourceType", 2);
        body.put("unit", unit);
        long id = given().port(port).header("Authorization", "Bearer " + adminToken())
            .contentType(ContentType.JSON).body(body)
            .when().post(MATERIAL_PATH)
            .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200))
            .extract().jsonPath().getLong("data.id");
        createdMaterialIds.add(id);
        return id;
    }

    /** 从跟踪列表移除已就地删除的分类（@AfterAll 不再重复删除） */
    private void untrackCategory(long id) {
        createdCategoryIds.remove(Long.valueOf(id));
    }

    /** 类级兜底清理：先删物料（规避挂载守卫），再按创建逆序删分类（子级先于父级）。
     *  <p>嵌套类场景下 @AfterAll 随各分组多次执行，就地清理过的资源已从跟踪列表移除，
     *  幂等不重复删；清理后回收编码占用标记。</p> */
    @AfterAll
    static void cleanupCreatedData() {
        if (cleanupToken == null) {
            return;
        }
        for (Long materialId : createdMaterialIds) {
            given().port(serverPort).header("Authorization", "Bearer " + cleanupToken)
                .when().delete(MATERIAL_PATH + "/" + materialId)
                .then().log().ifValidationFails().statusCode(200);
        }
        createdMaterialIds.clear();
        for (int i = createdCategoryIds.size() - 1; i >= 0; i--) {
            given().port(serverPort).header("Authorization", "Bearer " + cleanupToken)
                .when().delete(BASE_PATH + "/" + createdCategoryIds.get(i))
                .then().log().ifValidationFails().statusCode(200);
        }
        createdCategoryIds.clear();
        usedLevel1Codes.clear();
    }

    @Nested
    @DisplayName("树 CRUD 正向流程")
    class TreeCrudFlowTest {

        @Test
        @DisplayName("一级+二级全流程，创建、改名字排序、树结构嵌套、逐级删除后不可见")
        void shouldCreateUpdateAndDeleteTree_whenFullCrudFlow() {
            // Given：领取未占用的一级编码并创建一级分类
            String code1 = acquireLevel1Code();
            String name1 = "集成测试一级分类_" + code1;
            long id1 = createCategory(code1, name1, 0L);

            // Then：树查询可见，层级/叶子标记正确
            Map<String, Object> node1 = findNodeByCode(code1);
            assertThat(node1).as("一级分类应出现在树中").isNotNull();
            assertThat(intField(node1, "categoryLevel")).isEqualTo(1);
            assertThat(String.valueOf(node1.get("isLeaf"))).isEqualTo("true");

            // When：其下创建二级分类（4 位，以父级编码为前缀）
            String code2 = code1 + "01";
            String name2 = "集成测试二级分类_" + code2;
            long id2 = createCategory(code2, name2, asLong(node1.get("id")));

            // Then：树查询 children 嵌套正确，父级叶子标记翻转为 FALSE
            Map<String, Object> parentAfter = findNodeByCode(code1);
            Map<String, Object> childAfter = findNodeByCode(code2);
            assertThat(childAfter).as("二级分类应出现在树中").isNotNull();
            assertThat(intField(childAfter, "categoryLevel")).isEqualTo(2);
            assertThat(String.valueOf(childAfter.get("isLeaf"))).isEqualTo("true");
            assertThat(asLong(childAfter.get("parentId"))).isEqualTo(id1);
            assertThat(String.valueOf(parentAfter.get("isLeaf"))).isEqualTo("false");
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> children = (List<Map<String, Object>>) parentAfter.get("children");
            assertThat(children).isNotNull();
            List<String> childCodes = children.stream()
                .map(child -> String.valueOf(child.get("categoryCode")))
                .collect(Collectors.toList());
            assertThat(childCodes).contains(code2);

            // When：修改二级分类名称与排序（version 取自树 VO 编辑回填字段）
            String newName = "集成测试二级改名_" + suffix();
            Map<String, Object> updateBody = new HashMap<>();
            updateBody.put("categoryName", newName);
            updateBody.put("categorySort", 66);
            updateBody.put("version", intField(childAfter, "version"));
            given().port(port).header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON).body(updateBody)
                .when().put(BASE_PATH + "/" + id2)
                .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200));

            // Then：树查询名称/排序已变更
            Map<String, Object> childUpdated = findNodeByCode(code2);
            assertThat(childUpdated.get("categoryName")).isEqualTo(newName);
            assertThat(intField(childUpdated, "categorySort")).isEqualTo(66);

            // When：先删二级再删一级
            given().port(port).header("Authorization", "Bearer " + adminToken())
                .when().delete(BASE_PATH + "/" + id2)
                .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200));
            given().port(port).header("Authorization", "Bearer " + adminToken())
                .when().delete(BASE_PATH + "/" + id1)
                .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200));
            untrackCategory(id2);
            untrackCategory(id1);

            // Then：树查询均不再可见
            assertThat(findNodeByCode(code1)).as("一级分类删除后不应再可见").isNull();
            assertThat(findNodeByCode(code2)).as("二级分类删除后不应再可见").isNull();
        }
    }

    @Nested
    @DisplayName("编码联动校验")
    class CodeLinkageTest {

        @Test
        @DisplayName("一级编码非 2 位数字（ABC），返回422/10001")
        void shouldReturn422With10001_whenLevel1CodeNotTwoDigits() {
            // Given
            Map<String, Object> body = new HashMap<>();
            body.put("categoryCode", "ABC");
            body.put("categoryName", "集成测试非法编码分类_" + suffix());
            body.put("parentId", 0L);

            // When / Then（业务校验 BusinessException 统一 HTTP 422，body.code=10001）
            given().port(port).header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON).body(body)
                .when().post(BASE_PATH)
                .then().log().ifValidationFails().statusCode(422)
                .body("code", equalTo(CommonErrorCode.PARAM_ERROR.getCode()));
        }

        @Test
        @DisplayName("二级编码不带父级前缀（父 8X 子 0201），返回422/10001")
        void shouldReturn422With10001_whenChildCodeNotPrefixedByParent() {
            // Given：一级分类 + 非前缀的二级编码
            String code1 = acquireLevel1Code();
            long id1 = createCategory(code1, "集成测试前缀校验父级_" + code1, 0L);
            Map<String, Object> body = new HashMap<>();
            body.put("categoryCode", "0201");
            body.put("categoryName", "集成测试非前缀二级分类_" + suffix());
            body.put("parentId", id1);

            // When / Then
            given().port(port).header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON).body(body)
                .when().post(BASE_PATH)
                .then().log().ifValidationFails().statusCode(422)
                .body("code", equalTo(CommonErrorCode.PARAM_ERROR.getCode()));
        }
    }

    @Nested
    @DisplayName("层级上限校验")
    class LevelLimitTest {

        @Test
        @DisplayName("给二级分类再建子级，返回422/10001")
        void shouldReturn422With10001_whenCreateChildUnderLevel2() {
            // Given：一级 + 二级
            String code1 = acquireLevel1Code();
            long id1 = createCategory(code1, "集成测试层级上限父级_" + code1, 0L);
            String code2 = code1 + "01";
            long id2 = createCategory(code2, "集成测试层级上限二级_" + code2, id1);

            // When / Then：parentId 指向二级分类（第三级超限）
            Map<String, Object> body = new HashMap<>();
            body.put("categoryCode", code2 + "01");
            body.put("categoryName", "集成测试三级分类_" + suffix());
            body.put("parentId", id2);
            given().port(port).header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON).body(body)
                .when().post(BASE_PATH)
                .then().log().ifValidationFails().statusCode(422)
                .body("code", equalTo(CommonErrorCode.PARAM_ERROR.getCode()));
        }
    }

    @Nested
    @DisplayName("编码重复校验")
    class DuplicateCodeTest {

        @Test
        @DisplayName("新增重复分类编码，返回422/11007")
        void shouldReturn422With11007_whenCategoryCodeDuplicated() {
            // Given：已存在的一级分类
            String code1 = acquireLevel1Code();
            createCategory(code1, "集成测试重复编码原分类_" + code1, 0L);

            // When / Then：相同编码再次新增
            Map<String, Object> body = new HashMap<>();
            body.put("categoryCode", code1);
            body.put("categoryName", "集成测试重复编码分类_" + suffix());
            body.put("parentId", 0L);
            given().port(port).header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON).body(body)
                .when().post(BASE_PATH)
                .then().log().ifValidationFails().statusCode(422)
                .body("code", equalTo(BaseErrorCode.CATEGORY_CODE_EXISTS.getCode()));
        }
    }

    @Nested
    @DisplayName("删除守卫校验")
    class DeleteGuardTest {

        @Test
        @DisplayName("删除存在子分类的一级分类，返回422/11006")
        void shouldReturn422With11006_whenDeleteCategoryWithChild() {
            // Given：一级 + 二级
            String code1 = acquireLevel1Code();
            long id1 = createCategory(code1, "集成测试子级守卫父级_" + code1, 0L);
            createCategory(code1 + "01", "集成测试子级守卫二级_" + code1 + "01", id1);

            // When / Then：一级分类存在下级，删除被拒
            given().port(port).header("Authorization", "Bearer " + adminToken())
                .when().delete(BASE_PATH + "/" + id1)
                .then().log().ifValidationFails().statusCode(422)
                .body("code", equalTo(BaseErrorCode.CATEGORY_HAS_CHILDREN.getCode()));
        }

        @Test
        @DisplayName("删除已挂载物料的二级分类，返回422/11006")
        void shouldReturn422With11006_whenDeleteCategoryWithMountedMaterial() {
            // Given：一级 + 二级（叶子）+ 挂载物料
            String code1 = acquireLevel1Code();
            long id1 = createCategory(code1, "集成测试物料守卫父级_" + code1, 0L);
            String code2 = code1 + "01";
            long id2 = createCategory(code2, "集成测试物料守卫二级_" + code2, id1);
            createMountedMaterial(id2);

            // When / Then：分类已挂载物料，删除被拒
            given().port(port).header("Authorization", "Bearer " + adminToken())
                .when().delete(BASE_PATH + "/" + id2)
                .then().log().ifValidationFails().statusCode(422)
                .body("code", equalTo(BaseErrorCode.CATEGORY_HAS_CHILDREN.getCode()));
        }
    }

    @Nested
    @DisplayName("同级上移/下移")
    class MoveTest {

        @Test
        @DisplayName("第二个一级分类上移，categorySort 交换")
        void shouldSwapCategorySort_whenMoveSecondLevel1Up() {
            // Given：同父（0）下先后创建两个一级分类（后建者 sort 更大、排在后面）
            String codeA = acquireLevel1Code();
            long idA = createCategory(codeA, "集成测试上移A_" + codeA, 0L);
            String codeB = acquireLevel1Code();
            long idB = createCategory(codeB, "集成测试上移B_" + codeB, 0L);
            int sortABefore = intField(findNodeByCode(codeA), "categorySort");
            int sortBBefore = intField(findNodeByCode(codeB), "categorySort");
            assertThat(sortABefore).as("先建者排序值应更小").isLessThan(sortBBefore);

            // When：B 上移
            given().port(port).header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON)
                .body(Map.of("direction", "up"))
                .when().post(BASE_PATH + "/" + idB + "/move")
                .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200));

            // Then：树查询排序值交换（A 由小变大、B 由大变小）
            int sortAAfter = intField(findNodeByCode(codeA), "categorySort");
            int sortBAfter = intField(findNodeByCode(codeB), "categorySort");
            assertThat(sortAAfter).as("上移后 A 排序值应变大").isGreaterThan(sortBAfter);
            assertThat(sortBAfter).as("上移后 B 排序值应变小").isLessThan(sortAAfter);
        }

        @Test
        @DisplayName("同级唯一分类上移，返回422/10001")
        void shouldReturn422With10001_whenMoveUpOnlySibling() {
            // Given：一级分类下仅一个二级分类（同级唯一，规避种子/他类数据干扰）
            String code1 = acquireLevel1Code();
            long id1 = createCategory(code1, "集成测试唯一上移父级_" + code1, 0L);
            String code2 = code1 + "01";
            long id2 = createCategory(code2, "集成测试唯一上移二级_" + code2, id1);

            // When / Then：唯一同级上移（已处于顶部）
            given().port(port).header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON)
                .body(Map.of("direction", "up"))
                .when().post(BASE_PATH + "/" + id2 + "/move")
                .then().log().ifValidationFails().statusCode(422)
                .body("code", equalTo(CommonErrorCode.PARAM_ERROR.getCode()));
        }
    }

    @Nested
    @DisplayName("启用/停用")
    class ChangeStatusTest {

        @Test
        @DisplayName("停用一级分类后状态为 0，再启用恢复为 1")
        void shouldDisableThenEnableCategory_whenChangeStatus() {
            // Given：新建一级分类（未更新过，version=0；树 VO 提供编辑回填 version）
            String code1 = acquireLevel1Code();
            long id1 = createCategory(code1, "集成测试启停分类_" + code1, 0L);
            int freshVersion = intField(findNodeByCode(code1), "version");

            // When / Then：停用
            given().port(port).header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON)
                .body(Map.of("status", 0, "version", freshVersion))
                .when().post(BASE_PATH + "/" + id1 + "/status")
                .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200))
                .body("data.status", equalTo(0));

            // Then：树查询状态同步为停用
            assertThat(intField(findNodeByCode(code1), "status")).isEqualTo(0);

            // When / Then：重新启用（version 随停用自增，取树 VO 最新值）
            int versionAfterDisable = intField(findNodeByCode(code1), "version");
            given().port(port).header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON)
                .body(Map.of("status", 1, "version", versionAfterDisable))
                .when().post(BASE_PATH + "/" + id1 + "/status")
                .then().log().ifValidationFails().statusCode(200).body("code", equalTo(200))
                .body("data.status", equalTo(1));
            assertThat(intField(findNodeByCode(code1), "status")).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("鉴权校验")
    class AuthRoundTest {

        @Test
        @DisplayName("低权限用户访问分类树，返回403禁止访问")
        void shouldReturn403Forbidden_whenLimitedUserAccessTree() {
            // When / Then（方法级越权 AccessDeniedException：HTTP 403，body.code=10003）
            given().port(port)
                .header("Authorization", "Bearer " + limitedToken())
                .when().get(BASE_PATH + "/tree")
                .then().log().ifValidationFails().statusCode(403)
                .body("code", equalTo(CommonErrorCode.FORBIDDEN.getCode()));
        }
    }
}
