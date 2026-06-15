package com.example.innowisefourthprojectonspring.dto;

import com.example.innowisefourthprojectonspring.entity.Item;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class ItemResponse {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;

    public static ItemResponse from(Item item) {
        return ItemResponse.builder()
                .id(item.getId())
                .name(item.getName())
                .description(item.getDescription())
                .price(item.getPrice())
                .build();
    }
}