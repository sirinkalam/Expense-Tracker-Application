package com.expense.tracker.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InputValidatorTest {
    @Test
    void validatesPositiveAmountAndDate() {
        assertDoesNotThrow(() -> InputValidator.validatePositiveAmount(new BigDecimal("1.00"), "Amount"));
        assertDoesNotThrow(() -> InputValidator.validateDate(LocalDate.now()));

        assertThrows(IllegalArgumentException.class,
            () -> InputValidator.validatePositiveAmount(BigDecimal.ZERO, "Amount"));
        assertThrows(IllegalArgumentException.class,
            () -> InputValidator.validateDate(null));
    }

    @Test
    void validatesCategoryAndCredentials() {
        assertDoesNotThrow(() -> InputValidator.validateUsername("user123"));
        assertDoesNotThrow(() -> InputValidator.validatePassword("pass123"));
        assertDoesNotThrow(() -> InputValidator.validateCategoryName("Food"));

        assertThrows(IllegalArgumentException.class, () -> InputValidator.validateUsername("ab"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validatePassword("123"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validateCategoryName("  "));
    }
}
