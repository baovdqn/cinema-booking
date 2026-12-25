package com.billy.cinema_booking.common;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import com.billy.cinema_booking.exception.BadRequestException;

class PageableValidatorTest {
    private static final Set<String> ALLOWED = Set.of("name", "id");

    @Test
    void allowedFieldsOrNoSort_pass() {
        assertThatCode(() -> PageableValidator.validateSort(Sort.by("id", "name"), ALLOWED)).doesNotThrowAnyException();
        assertThatCode(() -> PageableValidator.validateSort(Sort.unsorted(), ALLOWED)).doesNotThrowAnyException();
    }

    @Test
    void oneUnknownField_isRejected_andMessageListsAllowedFields() {
        assertThatThrownBy(() -> PageableValidator.validateSort(Sort.by("id", "password"), ALLOWED))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Không thể sắp xếp theo 'password'. Cho phép: [id, name]");
    }
}
