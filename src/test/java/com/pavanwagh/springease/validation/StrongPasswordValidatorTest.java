package com.pavanwagh.springease.validation;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class StrongPasswordValidatorTest {

    private StrongPasswordValidator strongPasswordValidator;

    @BeforeEach
    void setUp() {
        strongPasswordValidator = new StrongPasswordValidator();
    }

    @ParameterizedTest
    @DisplayName("Should accept strong passwords with >= 8 chars and all 4 character classes")
    @ValueSource(
        strings = {
            "Ab1@efgh",
            "Pavan@123",
            "Az0~9!@#",
            "1a@Bxxxx",
            "xxxx1a@B",
            "Test_1234",
            "My-Pass1!",
            "Sec#98765"
        }
    )
    void shouldAcceptValidStrongPasswords(String password) {
        assertThat(strongPasswordValidator.isValid(password, null))
            .as("password=%s", password)
            .isTrue();
    }

    @ParameterizedTest
    @DisplayName("Should reject null, empty, and passwords shorter than 8 characters")
    @NullAndEmptySource
    @ValueSource(
        strings = {
            "A",
            "Ab1@",
            "Ab1@efg",
            "Aa1!567"
        }
    )
    void shouldRejectNullEmptyAndShortPasswords(String password) {
        assertThat(strongPasswordValidator.isValid(password, null))
            .as("password=%s", password)
            .isFalse();
    }

    @ParameterizedTest
    @DisplayName("Should reject passwords missing uppercase, lowercase, digit, or special char")
    @ValueSource(
        strings = {
            // Missing uppercase
            "pavan@123",
            "abcd1234!",
            // Missing lowercase
            "PAVAN@123",
            "ABCD1234!",
            // Missing digit
            "Pavan@abc",
            "Strong!Pass",
            // Missing special character
            "Pavan1234",
            "StrongPass9"
        }
    )
    void shouldRejectPasswordsMissingRequiredCharacterType(String password) {
        assertThat(strongPasswordValidator.isValid(password, null))
            .as("password=%s", password)
            .isFalse();
    }

    @ParameterizedTest
    @DisplayName("Should reject passwords containing any whitespace character")
    @ValueSource(
        strings = {
            "        ",
            " Pavan@123",
            "Pavan@123 ",
            "Pavan @123",
            "Ab1@ efgh",
            "Pavan\t@123",
            "Pavan\n@123"
        }
    )
    void shouldRejectPasswordsContainingWhitespace(String password) {
        assertThat(strongPasswordValidator.isValid(password, null))
            .as("password=%s", password)
            .isFalse();
    }
}
