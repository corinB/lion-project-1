package org.example.project_jpa.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.Getter;

@Getter
public class ItemDto {
    private Long itemId;
    private String name;
    private Integer price;
    private Integer stockQuantity;
    private String itemType;

    @QueryProjection
    public ItemDto(Long itemId, String name, Integer price, Integer stockQuantity, String itemType) {
        this.itemId = itemId;
        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.itemType = itemType;
    }
}