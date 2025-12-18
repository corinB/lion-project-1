package org.example.project_jpa.domain;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.example.project_jpa.exception.item.NotEnoughStockException;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "items")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "item_type")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private Long id;

    private String name;

    private Integer price;

    @Column(name = "stock_quantity")
    private Integer stockQuantity;

    @Builder.Default
    @OneToMany(mappedBy = "item", orphanRemoval = true)
    private List<CategoryMap> categoryMaps = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public void addCategoryMap(CategoryMap categoryMap) {
        this.categoryMaps.add(categoryMap);
        categoryMap.setItem(this);
    }

    // 비즈니스 로직: 재고 증가
    public void addStock(int quantity) {
        this.stockQuantity += quantity;
    }

    // 비즈니스 로직: 재고 감소
    public void removeStock(int quantity) {
        int restStock = this.stockQuantity - quantity;
        if (restStock < 0) {
            throw new NotEnoughStockException(this.name, this.stockQuantity, quantity);
        }
        this.stockQuantity = restStock;
    }
}