package org.musicstore.network_service.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductCreateRequestDto {
    private String name;
    private String description;
    private BigDecimal price;
    private String categoryName;
}
