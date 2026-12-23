package com.teamjjang.auth;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service) { this.service = service; }
    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthDtos.Token signUp(@Valid @RequestBody AuthDtos.SignUp input) { return service.signUp(input); }
    @PostMapping("/login")
    public AuthDtos.Token login(@Valid @RequestBody AuthDtos.Login input) { return service.login(input); }
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestAttribute(LoginInterceptor.TOKEN) String token) { service.logout(token); }
}
