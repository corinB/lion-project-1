package org.example.project_jpa.exception.item;

import org.example.project_jpa.exception.BusinessException;

/**
 * 상품을 찾을 수 없을 때 발생하는 예외
 */
public class ItemNotFoundException extends BusinessException {

    public ItemNotFoundException(Long itemId) {
        super("상품을 찾을 수 없습니다. ID: " + itemId);
    }

    public ItemNotFoundException(String message) {
        super(message);
    }
}