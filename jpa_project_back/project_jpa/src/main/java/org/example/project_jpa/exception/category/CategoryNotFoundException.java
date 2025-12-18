package org.example.project_jpa.exception.category;

import org.example.project_jpa.exception.BusinessException;

/**
 * 카테고리를 찾을 수 없을 때 발생하는 예외
 */
public class CategoryNotFoundException extends BusinessException {

    public CategoryNotFoundException(String message) {
        super(message);
    }

    public CategoryNotFoundException(Long id) {
        super("카테고리를 찾을 수 없습니다. ID: " + id);
    }
}