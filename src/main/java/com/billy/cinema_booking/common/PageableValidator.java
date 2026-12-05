package com.billy.cinema_booking.common;

import java.util.Set;
import java.util.TreeSet;

import org.springframework.data.domain.Sort;

import com.billy.cinema_booking.exception.BadRequestException;

public final class PageableValidator {

    private PageableValidator() {
    }

    public static void validateSort(Sort sort, Set<String> allowedFields) {
        for (Sort.Order order : sort) {
            if (!allowedFields.contains(order.getProperty())) {
                throw new BadRequestException(
                        "Không thể sắp xếp theo '" + order.getProperty()
                                + "'. Cho phép: " + new TreeSet<>(allowedFields));
            }
        }
    }
}
