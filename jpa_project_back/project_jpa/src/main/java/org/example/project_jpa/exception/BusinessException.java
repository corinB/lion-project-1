package org.example.project_jpa.exception;

/**
 * 비즈니스 예외 추상 클래스
 * 모든 비즈니스 예외는 이 클래스를 상속받아 구현
 */
public abstract class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}