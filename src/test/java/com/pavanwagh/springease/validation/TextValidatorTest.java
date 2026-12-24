package com.pavanwagh.springease.validation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

public class TextValidatorTest {
    private TextValidator textValidator;

    @BeforeEach
    void setup() {
        initValidator(1, 255, false, false);
    }

    private void initValidator(int min, int max, boolean allowNumbers, boolean allowSpecialCharacters) {
        ValidText validText = mock(ValidText.class);
        when(validText.min()).thenReturn(min);
        when(validText.max()).thenReturn(max);
        when(validText.allowNumbers()).thenReturn(allowNumbers);
        when(validText.allowSpecialCharacters()).thenReturn(allowSpecialCharacters);

        textValidator = new TextValidator();
        textValidator.initialize(validText);
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
            "A",
            "Pavan",
            "Pavan Wagh",
            "Mary-Jane",
            "  Pavan  ",
            "José"
        }
    )
    void shouldAcceptValidDefaultText(String text) {
        assertThat(textValidator.isValid(text, null)).as("text=%s", text).isTrue();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(
        strings = {
            "   ",
            "\t\n",
            "Pavan123",
            "1",
            "0wagh",
            "#$%^Pavan",
            "Pavan@Wagh",
            "underscore_name",
            "&*()"
        }
    )
    void shouldRejectTextWhenNumbersAndSpecialCharactersAreNotAllowed(String text) {
        assertThat(textValidator.isValid(text, null)).as("text=%s", text).isFalse();
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
            "Pavan123",
            "1",
            "0wagh",
            "#$%^Pavan",
            "Pavan@123!",
            "  123!@#  ",
            "&*()"
        }
    )
    void shouldAcceptTextWhenNumbersAndSpecialCharactersAreAllowed(String text) {
        initValidator(1, 255, true, true);
        assertThat(textValidator.isValid(text, null)).as("text=%s", text).isTrue();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "   ", "\t\n" })
    void shouldRejectNullOrBlankEvenWhenNumbersAndSpecialCharactersAreAllowed(String text) {
        initValidator(1, 255, true, true);
        assertThat(textValidator.isValid(text, null)).as("text=%s", text).isFalse();
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
            "Pavan123",
            "1",
            "0wagh",
            "123456",
            "Room 101",
            "Item-42",
            "I am testing"
        }
    )
    void shouldAcceptTextWhenNumbersAreAllowedButSpecialCharactersAreNot(String text) {
        initValidator(1, 255, true, false);
        assertThat(textValidator.isValid(text, null)).as("text=%s", text).isTrue();
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
            "Pavan@123",
            "hello!",
            "user_1",
            "12.34"
        }
    )
    void shouldRejectSpecialCharactersWhenOnlyNumbersAreAllowed(String text) {
        initValidator(1, 255, true, false);
        assertThat(textValidator.isValid(text, null)).as("text=%s", text).isFalse();
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
            "Pavan",
            "I am testing",
            "!@#$%^Pavan",
            "{}><?Navap"
        }
    )
    void shouldAcceptTextWhenNumbersAreNotAllowedButSpecialCharactersAre(String text) {
        initValidator(1, 255, false, true);
        assertThat(textValidator.isValid(text, null)).as("text=%s", text).isTrue();
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
            "Pavan123",
            "1",
            "@user9",
            "0!@#"
        }
    )
    void shouldRejectNumbersEvenWhenSpecialCharactersAreAllowed(String text) {
        initValidator(1, 255, false, true);
        assertThat(textValidator.isValid(text, null)).as("text=%s", text).isFalse();
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
            "abc",
            "  abc  ",
            "abcdefghij",
            "  abcdefghij  "
        }
    )
    void shouldAcceptTextWithinMinAndMaxBoundsAfterTrimming(String text) {
        initValidator(3, 10, false, false);
        assertThat(textValidator.isValid(text, null)).as("text=%s", text).isTrue();
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
            "a",
            "ab",
            "  ab  ",
            "abcdefghijk"
        }
    )
    void shouldRejectTextOutsideMinAndMaxBoundsAfterTrimming(String text) {
        initValidator(3, 10, false, false);
        assertThat(textValidator.isValid(text, null)).as("text=%s", text).isFalse();
    }

    @Test
    void shouldEnforceDefaultMaxLengthOf255() {
        String exactly255 = "a".repeat(255);
        String length256 = "a".repeat(256);

        assertThat(textValidator.isValid(exactly255, null)).isTrue();
        assertThat(textValidator.isValid(length256, null)).isFalse();
    }
}
