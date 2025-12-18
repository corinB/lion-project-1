package org.example.project_jpa.exception.member;

import org.example.project_jpa.exception.BusinessException;

/**
 * 회원을 찾을 수 없을 때 발생하는 예외
 */
public class MemberNotFoundException extends BusinessException {

    public MemberNotFoundException(Long memberId) {
        super("회원을 찾을 수 없습니다. ID: " + memberId);
    }

    public MemberNotFoundException(String message) {
        super(message);
    }
}