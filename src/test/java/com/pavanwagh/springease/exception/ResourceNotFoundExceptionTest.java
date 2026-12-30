package com.pavanwagh.springease.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ResourceNotFoundExceptionTest {

    @Test
    @DisplayName("ResourceNotFoundException should be unchecked and preserve error message")
    void shouldExtendRuntimeExceptionAndPreserveMessage() {
        String expectedMessage = "User not found with ID: 42";
        ResourceNotFoundException exception = new ResourceNotFoundException(expectedMessage);

        assertThat(exception)
            .isInstanceOf(RuntimeException.class)
            .hasMessage(expectedMessage);
    }
}
