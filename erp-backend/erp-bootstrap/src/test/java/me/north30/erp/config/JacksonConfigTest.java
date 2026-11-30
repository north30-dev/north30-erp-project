package me.north30.erp.config;

import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Jackson 全局序列化配置单元测试。
 * <p>验证 LocalDateTimeSerializer 统一输出 yyyy-MM-dd HH:mm:ss，
 * 以及 SafeRangeLongSerializer 按安全整数范围输出数字/字符串。</p>
 */
@DisplayName("Jackson 全局序列化配置")
class JacksonConfigTest {

    /** 通过 Customizer 构建 JsonMapper，与 Spring Boot 实际生效的配置路径一致 */
    private JsonMapper buildMapper() {
        JacksonConfig config = new JacksonConfig();
        var builder = JsonMapper.builder();
        config.longSafeRangeCustomizer().customize(builder);
        return builder.build();
    }

    @Test
    @DisplayName("LocalDateTime 序列化为 yyyy-MM-dd HH:mm:ss")
    void shouldSerializeLocalDateTimeWithPattern() {
        // Given
        JsonMapper mapper = buildMapper();
        LocalDateTime time = LocalDateTime.of(2026, 11, 30, 21, 32, 11);

        // When
        String json = mapper.writeValueAsString(time);

        // Then
        assertThat(json).isEqualTo("\"2026-11-30 21:32:11\"");
    }

    @Test
    @DisplayName("含纳秒的 LocalDateTime 序列化时丢弃纳秒部分")
    void shouldDropNano_whenLocalDateTimeHasNano() {
        // Given
        JsonMapper mapper = buildMapper();
        LocalDateTime time = LocalDateTime.of(2026, 11, 30, 21, 32, 11, 415529000);

        // When
        String json = mapper.writeValueAsString(time);

        // Then
        assertThat(json).isEqualTo("\"2026-11-30 21:32:11\"");
    }

    @Test
    @DisplayName("VO 中的 LocalDateTime 字段按统一格式序列化")
    void shouldSerializeVoFieldWithPattern() {
        // Given：模拟 VO（record 含 LocalDateTime 字段）
        record TestVO(String name, LocalDateTime loginTime) {
        }
        JsonMapper mapper = buildMapper();

        // When
        String json = mapper.writeValueAsString(new TestVO("admin", LocalDateTime.of(2026, 1, 2, 8, 5, 9)));

        // Then
        assertThat(json).isEqualTo("{\"name\":\"admin\",\"loginTime\":\"2026-01-02 08:05:09\"}");
    }

    @Test
    @DisplayName("安全范围内 Long 序列化为数字")
    void shouldSerializeLongAsNumber_withinSafeRange() {
        // Given
        JsonMapper mapper = buildMapper();

        // When
        String json = mapper.writeValueAsString(123456789L);

        // Then
        assertThat(json).isEqualTo("123456789");
    }

    @Test
    @DisplayName("超出安全范围的 Long 序列化为字符串")
    void shouldSerializeLongAsString_beyondSafeRange() {
        // Given：雪花 ID 量级的超大 Long
        JsonMapper mapper = buildMapper();
        long snowflakeId = 1_943_285_764_321_098_762L;

        // When
        String json = mapper.writeValueAsString(snowflakeId);

        // Then
        assertThat(json).isEqualTo("\"1943285764321098762\"");
    }
}
