package com.payment.google.json;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;

import java.io.IOException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.format.DateTimeParseException;

/** Google API 响应解析，独立于宿主应用的 JSON 配置。 */
public final class GoogleJson {
    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .addModule(new SimpleModule().addDeserializer(Timestamp.class, new GoogleTimestampDeserializer()))
            .build();

    private GoogleJson() {
    }

    public static JsonNode readTree(String json) throws IOException {
        return MAPPER.readTree(json);
    }

    public static <T> T readValue(String json, Class<T> type) throws IOException {
        return MAPPER.readValue(json, type);
    }

    private static final class GoogleTimestampDeserializer extends StdDeserializer<Timestamp> {
        private GoogleTimestampDeserializer() {
            super(Timestamp.class);
        }

        @Override
        public Timestamp deserialize(JsonParser parser, DeserializationContext context) throws IOException {
            if (parser.hasToken(JsonToken.VALUE_NUMBER_INT)) {
                return new Timestamp(parser.getLongValue());
            }
            if (parser.hasToken(JsonToken.VALUE_STRING)) {
                String value = parser.getText();
                try {
                    // Google 的 *TimeMillis 字段使用字符串毫秒，其他时间使用 RFC 3339。
                    if (value.matches("-?\\d+")) {
                        return new Timestamp(Long.parseLong(value));
                    }
                    return Timestamp.from(Instant.parse(value));
                } catch (NumberFormatException | DateTimeParseException e) {
                    return (Timestamp) context.handleWeirdStringValue(Timestamp.class, value,
                            "Expected epoch milliseconds or an RFC 3339 timestamp");
                }
            }
            return (Timestamp) context.handleUnexpectedToken(Timestamp.class, parser);
        }
    }
}
