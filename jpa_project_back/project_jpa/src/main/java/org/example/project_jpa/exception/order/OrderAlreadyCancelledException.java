package org.example.project_jpa.exception.order;

import org.example.project_jpa.exception.BusinessException;

/**
 * 이미 취소된 주문을 다시 취소하려고 할 때 발생하는 예외
 */
public class OrderAlreadyCancelledException extends BusinessException {

    public OrderAlreadyCancelledException(Long orderId) {
        super("이미 취소된 주문입니다. ID: " + orderId);
    }

    public OrderAlreadyCancelledException(String message) {
        super(message);
    }
}