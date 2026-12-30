package com.pavanwagh.springease.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pavanwagh.springease.response.ApiResponse;
import com.pavanwagh.springease.validation.StrongPassword;
import com.pavanwagh.springease.validation.ValidEmail;
import com.pavanwagh.springease.validation.ValidPhoneNumber;
import com.pavanwagh.springease.validation.ValidText;
import jakarta.validation.Valid;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        mockMvc = MockMvcBuilders
            .standaloneSetup(new DummyController())
            .setControllerAdvice(handler)
            .build();
    }

    @Test
    @DisplayName("handleGeneralException should return 500 with safe message hiding internal details")
    void shouldReturnSafe500WithoutLeakingInternalDetails() {
        Exception internalCrash = new RuntimeException("SQL syntax error near SELECT * FROM secrets");

        ApiResponse<Void> response = handler.handleGeneralException(internalCrash);

        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getStatus()).isEqualTo(500);
        assertThat(response.getMessage()).isEqualTo("An unexpected internal server error occurred.");
        assertThat(response.getData()).isNull();
    }

    @Test
    @DisplayName("handleResourceNotFoundException should return 404 with exception message")
    void shouldReturn404WithCustomExceptionMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("User not found with ID: 99");

        ApiResponse<Void> response = handler.handleResourceNotFoundException(ex);

        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getStatus()).isEqualTo(404);
        assertThat(response.getMessage()).isEqualTo("User not found with ID: 99");
        assertThat(response.getData()).isNull();
    }

    @Test
    @DisplayName("GET missing resource should return HTTP 404 ApiResponse with null data omitted")
    void shouldHandleResourceNotFoundOverHttp() throws Exception {
        mockMvc.perform(get("/test/users/99"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.message").value("User not found with ID: 99"))
            .andExpect(jsonPath("$.data").doesNotExist())
            .andExpect(jsonPath("$.timestamp").isString());
    }

    @Test
    @DisplayName("POST invalid payload should return HTTP 400 with field-to-error validation map")
    void shouldHandleValidationExceptionsOverHttp() throws Exception {
        String invalidJson = """
            {
              "name": "Pavan123",
              "email": "bad..email",
              "phone": "12345",
              "password": "weak"
            }
            """;

        mockMvc.perform(post("/test/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message").value("Validation failed"))
            .andExpect(jsonPath("$.data.name").value("Name must be valid"))
            .andExpect(jsonPath("$.data.email").value("Email must be valid"))
            .andExpect(jsonPath("$.data.phone").value("Phone must be valid"))
            .andExpect(jsonPath("$.data.password").value("Password must be strong"))
            .andExpect(jsonPath("$.timestamp").isString());
    }

    @Test
    @DisplayName("POST valid payload should pass custom validators and reach controller")
    void shouldAllowValidPayloadToReachController() throws Exception {
        String validJson = """
            {
              "name": "Pavan Wagh",
              "email": "pavan@example.com",
              "phone": "9876543210",
              "password": "Password@123"
            }
            """;

        mockMvc.perform(post("/test/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.status").value(200))
            .andExpect(jsonPath("$.message").value("Registered"))
            .andExpect(jsonPath("$.data").value("Pavan Wagh"));
    }

    @Test
    @DisplayName("Unhandled runtime crash should return HTTP 500 without leaking SQL or stack details")
    void shouldHandleUnexpectedCrashOverHttpSafely() throws Exception {
        mockMvc.perform(get("/test/crash"))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.status").value(500))
            .andExpect(jsonPath("$.message").value("An unexpected internal server error occurred."))
            .andExpect(jsonPath("$.data").doesNotExist())
            .andExpect(jsonPath("$.timestamp").isString());
    }

    @Test
    @DisplayName("GlobalExceptionHandler should have LOWEST_PRECEDENCE so host advice overrides it")
    void shouldYieldToHigherPrecedenceHostControllerAdvice() throws Exception {
        Order orderAnnotation = GlobalExceptionHandler.class.getAnnotation(Order.class);
        assertThat(orderAnnotation).isNotNull();
        assertThat(orderAnnotation.value()).isEqualTo(Ordered.LOWEST_PRECEDENCE);

        MockMvc overriddenMvc = MockMvcBuilders
            .standaloneSetup(new DummyController())
            .setControllerAdvice(handler, new HostOverrideAdvice())
            .build();

        overriddenMvc.perform(get("/test/users/99"))
            .andExpect(status().isGone())
            .andExpect(jsonPath("$.status").value(410))
            .andExpect(jsonPath("$.message").value("Handled by host advice: User not found with ID: 99"));
    }

    @RestController
    @RequestMapping("/test")
    static class DummyController {

        @GetMapping("/users/{id}")
        public ApiResponse<String> getUser(@PathVariable("id") Long id) {
            throw new ResourceNotFoundException("User not found with ID: " + id);
        }

        @GetMapping("/crash")
        public ApiResponse<String> crash() {
            throw new IllegalStateException("JDBC connection failed: jdbc:mysql://internal:3306/prod");
        }

        @PostMapping("/register")
        public ApiResponse<String> register(@Valid @RequestBody DummyRegisterRequest request) {
            return ApiResponse.success("Registered", request.getName());
        }
    }

    static class DummyRegisterRequest {

        @ValidText(min = 2, max = 50, message = "Name must be valid")
        private String name;

        @ValidEmail(message = "Email must be valid")
        private String email;

        @ValidPhoneNumber(message = "Phone must be valid")
        private String phone;

        @StrongPassword(message = "Password must be strong")
        private String password;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    @Order(Ordered.HIGHEST_PRECEDENCE)
    @RestControllerAdvice
    static class HostOverrideAdvice {

        @ExceptionHandler(ResourceNotFoundException.class)
        @ResponseStatus(HttpStatus.GONE)
        public ApiResponse<Void> handleCustomNotFound(ResourceNotFoundException ex) {
            return ApiResponse.error("Handled by host advice: " + ex.getMessage(), 410);
        }
    }
}
