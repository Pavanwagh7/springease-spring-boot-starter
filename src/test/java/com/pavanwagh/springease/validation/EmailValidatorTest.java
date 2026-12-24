package com.pavanwagh.springease.validation;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

public class EmailValidatorTest {
    private EmailValidator emailValidator;

    @BeforeEach
    void setUp() {
        emailValidator = new EmailValidator();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
        // Whitespace-only & internal spaces
        "   ",
        "user name@example.com",
        "user@exam ple.com",

        // Consecutive dots (caught by trimmed.contains(".."))
        "john..doe@example.com",
        "user@example..com",

        // Missing or extra '@'
        "plainaddress",
        "user@@example.com",
        "user@domain@example.com",

        // Missing local part or domain
        "@example.com",
        "user@",
        "user@.com",
        "user@localhost",

        // Leading or trailing special characters in username
        ".user@example.com",
        "user.@example.com",
        "-user@example.com",
        "user-@example.com",
        "_user@example.com",
        "user_@example.com",
        "+user@example.com",
        "user+@example.com",
        "%user@example.com",
        "user%@example.com",

        // Invalid domain formatting & hyphens
        "user@-example.com",
        "user@example-.com",
        "user@sub.-example.com",
        "user@sub-.example.com",
        "user@my_domain.com",
        "user@example.com.",
        "user@https://example.com",

        // Invalid TLDs
        "user@example.c",
        "user@example.123",
        "user@example.c-m",
        "user@example.xn--p1ai",

        // Disallowed special characters, quotes, IPs & Unicode
        "user!def@example.com",
        "user#tag@example.com",
        "user$cost@example.com",
        "user&co@example.com",
        "user'name@example.com",
        "user*star@example.com",
        "user/slash@example.com",
        "user=equals@example.com",
        "user?query@example.com",
        "user(comment)@example.com",
        "\"john..doe\"@example.com",
        "\"john doe\"@example.com",
        "user@192.168.1.1",
        "josé@example.com",
        "用户@例子.广告"
    })
    void shouldRejectAllInvalidEmails(String email) {
        boolean result = emailValidator.isValid(email, null);

        /*
            .as(...) is an AssertJ method that adds a custom failure description to your
            assertion using String.format-style placeholders (%s is replaced by email).
        */
        assertThat(result).as("email=%s", email).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {
        // Standard emails
        "user@example.com",
        "john.doe@example.com",
        "UPPERCASE@EXAMPLE.COM",
        "MixedCase.User@Example.Com",

        // Leading & trailing whitespace (handled by email.trim())
        "  user@example.com  ",
        "\tuser@example.com\n",

        // Single-character local part and domain labels
        "a@example.com",
        "a@b.io",
        "1@2.co",

        // Numbers & allowed special characters in username (., _, %, +, -)
        "user123@example.com",
        "123456@example.com",
        "first.last@example.com",
        "first_last@example.com",
        "first-last@example.com",
        "user+tag@example.com",
        "user%test@example.com",
        "user.name+tag_1-2%3@example.com",

        // Subdomains & multi-part TLDs
        "user@sub.example.com",
        "user@sub.domain.example.co.in",
        "user@a.b.c.d.org",

        // Hyphens & numbers in domain labels
        "user@my-domain.com",
        "user@my-sub.my-domain.org",
        "user@domain123.com",
        "user@123domain.net",

        // Short & long TLDs (2 or more letters)
        "user@example.in",
        "user@example.io",
        "user@example.org",
        "user@example.technology",
        "user@example.international"
    })
    void shouldAcceptAllValidEmails(String email) {
        boolean result = emailValidator.isValid(email, null);

        assertThat(result).as("email=%s", email).isTrue();
    }
}