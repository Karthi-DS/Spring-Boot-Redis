
package com.karthi.product.dto;

import java.math.BigDecimal;

public record ProductRequestDto(
        String name,
        String description,
        Integer quantity,
        BigDecimal price
) {
}
