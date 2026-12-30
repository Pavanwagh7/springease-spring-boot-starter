package com.pavanwagh.springease.response;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ApiResponseTest {

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        // Keep default WRITE_DATES_AS_TIMESTAMPS behavior to prove @JsonFormat enforces ISO string formatting
        objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    }

    @Test
    @DisplayName("No-arg constructor should initialize timestamp and setters should update all fields")
    void shouldInitializeTimestampInNoArgConstructorAndUpdateViaSetters() {
        ApiResponse<String> response = new ApiResponse<>();
        assertThat(response.getTimestamp()).isNotNull();

        LocalDateTime fixedTime = LocalDateTime.of(2026, 12, 30, 12, 45, 9);
        response.setSuccess(true);
        response.setStatus(202);
        response.setMessage("Accepted");
        response.setData("queued");
        response.setTimestamp(fixedTime);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getStatus()).isEqualTo(202);
        assertThat(response.getMessage()).isEqualTo("Accepted");
        assertThat(response.getData()).isEqualTo("queued");
        assertThat(response.getTimestamp()).isEqualTo(fixedTime);
    }

    @Test
    @DisplayName("4-arg constructor should set all fields and auto-generate timestamp")
    void shouldPopulateAllFieldsInParameterizedConstructor() {
        LocalDateTime before = LocalDateTime.now().minusSeconds(1);
        ApiResponse<String> response = new ApiResponse<>(true, 201, "Created", "payload");
        LocalDateTime after = LocalDateTime.now().plusSeconds(1);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getStatus()).isEqualTo(201);
        assertThat(response.getMessage()).isEqualTo("Created");
        assertThat(response.getData()).isEqualTo("payload");
        assertThat(response.getTimestamp())
            .isNotNull()
            .isAfterOrEqualTo(before)
            .isBeforeOrEqualTo(after);
    }

    @Test
    @DisplayName("success(data) should return 200 OK with default 'Success' message")
    void shouldCreateSuccessResponseWithDefaultMessage() {
        ApiResponse<String> response = ApiResponse.success("hello");

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getMessage()).isEqualTo("Success");
        assertThat(response.getData()).isEqualTo("hello");
        assertThat(response.getTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("success(message, data) should return 200 OK with custom message and payload")
    void shouldCreateSuccessResponseWithCustomMessage() {
        List<Integer> payload = List.of(1, 2, 3);
        ApiResponse<List<Integer>> response = ApiResponse.success("Fetched", payload);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getMessage()).isEqualTo("Fetched");
        assertThat(response.getData()).containsExactly(1, 2, 3);
        assertThat(response.getTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("error(message, status) should return failure response with null data")
    void shouldCreateErrorResponseWithoutData() {
        ApiResponse<Void> response = ApiResponse.error("User not found", 404);

        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getStatus()).isEqualTo(404);
        assertThat(response.getMessage()).isEqualTo("User not found");
        assertThat(response.getData()).isNull();
        assertThat(response.getTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("error(message, status, data) should preserve structured error payload")
    void shouldCreateErrorResponseWithStructuredData() {
        Map<String, String> validationErrors = Map.of("email", "Invalid email format");
        ApiResponse<Map<String, String>> response =
            ApiResponse.error("Validation failed", 400, validationErrors);

        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getStatus()).isEqualTo(400);
        assertThat(response.getMessage()).isEqualTo("Validation failed");
        assertThat(response.getData()).containsEntry("email", "Invalid email format");
        assertThat(response.getTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("@JsonInclude(NON_NULL) should omit 'data' key from JSON when data is null")
    void shouldOmitNullDataFromJson() throws Exception {
        ApiResponse<Void> response = ApiResponse.error("User not found", 404);

        String json = objectMapper.writeValueAsString(response);
        JsonNode node = objectMapper.readTree(json);

        assertThat(node.has("data")).isFalse();
        assertThat(node.get("success").asBoolean()).isFalse();
        assertThat(node.get("status").asInt()).isEqualTo(404);
        assertThat(node.get("message").asText()).isEqualTo("User not found");
        assertThat(node.has("timestamp")).isTrue();
    }

    @Test
    @DisplayName("JSON should include 'data' key when payload is non-null for success and error")
    void shouldIncludeDataInJsonWhenPresent() throws Exception {
        ApiResponse<Map<String, Integer>> successResp = ApiResponse.success("OK", Map.of("id", 1));
        JsonNode successNode = objectMapper.readTree(objectMapper.writeValueAsString(successResp));

        assertThat(successNode.has("data")).isTrue();
        assertThat(successNode.get("data").get("id").asInt()).isEqualTo(1);

        ApiResponse<Map<String, String>> errorResp =
            ApiResponse.error("Validation failed", 400, Map.of("phone", "Invalid"));
        JsonNode errorNode = objectMapper.readTree(objectMapper.writeValueAsString(errorResp));

        assertThat(errorNode.has("data")).isTrue();
        assertThat(errorNode.get("data").get("phone").asText()).isEqualTo("Invalid");
    }

    @Test
    @DisplayName("@JsonFormat should serialize timestamp as yyyy-MM-dd'T'HH:mm:ss string")
    void shouldSerializeTimestampAsFormattedIsoString() throws Exception {
        ApiResponse<String> response = ApiResponse.success("ok");
        response.setTimestamp(LocalDateTime.of(2026, 12, 30, 12, 45, 9));

        JsonNode node = objectMapper.readTree(objectMapper.writeValueAsString(response));

        assertThat(node.get("timestamp").isTextual()).isTrue();
        assertThat(node.get("timestamp").asText()).isEqualTo("2026-12-30T12:45:09");
    }
}
