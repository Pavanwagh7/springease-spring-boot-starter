package com.pavanwagh.springease.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class PhoneNumberValidatorTest {

    private PhoneNumberValidator phoneNumberValidator;

    @BeforeEach
    void setUp() {
        phoneNumberValidator = new PhoneNumberValidator();
    }

    @ParameterizedTest
    @DisplayName("Should return true for valid 10-digit Indian phone numbers")
    @ValueSource(strings = { "6396235020", "7123456789", "8123456789", "9022550727", " 9022160890 " })
    void shouldReturnTrueForValidPhoneNumbers(String phoneNumber) {
        assertThat(phoneNumberValidator.isValid(phoneNumber, null)).as("phone=%s", phoneNumber).isTrue();
    }

    @ParameterizedTest
    @DisplayName("Should return false for null, empty, wrong length, or invalid characters")
    @NullAndEmptySource
    @ValueSource(strings = { "   ", "987654321", "98765432101", "5876543210", "98765a3210", "+919022160727" })
    void shouldReturnFalseForInvalidPhoneNumbers(String phoneNumber) {
        assertThat(phoneNumberValidator.isValid(phoneNumber, null)).as("phone=%s", phoneNumber).isFalse();
    }
}