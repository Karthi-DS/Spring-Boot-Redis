
package com.karthi.product.dto;

import java.math.BigDecimal;

public record ProductResponseDto(
        Integer id,
        String name,
        String description,
        Integer quantity,
        BigDecimal price
) {
}
