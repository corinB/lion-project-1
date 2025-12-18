package org.example.project_jpa.repository.item;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemSearchVo {
    private String nameContains;
    private Integer priceGoe; // >=
    private Integer priceLoe; // <=
    private Integer stockGoe;
    private Long categoryId;
    private String categoryName;
}