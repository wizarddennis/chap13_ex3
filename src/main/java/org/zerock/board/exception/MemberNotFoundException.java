package org.zerock.board.exception;

public class MemberNotFoundException extends RuntimeException {

    private String email;

    public MemberNotFoundException(String email) {
        super("등록된 회원이 아닙니다: " + email);
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}
