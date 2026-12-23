package com.teamjjang.auth;

import jakarta.validation.constraints.*;

public final class AuthDtos {
    private AuthDtos() {}
    public record SignUp(
            @NotNull(message = "아이디를 입력해 주세요.") @Pattern(regexp = "[A-Za-z0-9_]{4,20}", message = "아이디는 영문, 숫자, 밑줄(_)로 4~20자여야 합니다.") String username,
            @NotNull(message = "비밀번호를 입력해 주세요.") @Size(min = 8, max = 64, message = "비밀번호는 8~64자여야 합니다.") String password) {}
    public record Login(@NotBlank(message = "아이디를 입력해 주세요.") String username, @NotBlank(message = "비밀번호를 입력해 주세요.") String password) {}
    public record Token(String token, String username) {}
}
