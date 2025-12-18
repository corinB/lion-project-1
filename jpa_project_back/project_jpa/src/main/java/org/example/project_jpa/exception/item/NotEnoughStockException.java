package org.example.project_jpa.exception.item;

import org.example.project_jpa.exception.BusinessException;

/**
 * 재고가 부족할 때 발생하는 예외
 */
public class NotEnoughStockException extends BusinessException {

    public NotEnoughStockException(String message) {
        super(message);
    }

    public NotEnoughStockException(String itemName, int currentStock, int requestedQuantity) {
        super(String.format("재고가 부족합니다. 상품명: %s, 현재 재고: %d, 요청 수량: %d",
                itemName, currentStock, requestedQuantity));
    }
}