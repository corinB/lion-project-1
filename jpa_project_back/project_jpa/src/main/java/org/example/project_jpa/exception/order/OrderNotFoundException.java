package org.example.project_jpa.exception.order;

import org.example.project_jpa.exception.BusinessException;

/**
 * 주문을 찾을 수 없을 때 발생하는 예외
 */
public class OrderNotFoundException extends BusinessException {

    public OrderNotFoundException(Long orderId) {
        super("주문을 찾을 수 없습니다. ID: " + orderId);
    }

    public OrderNotFoundException(String message) {
        super(message);
    }
}