package com.campolead.web.auth;

import com.campolead.security.AccessContext;
import com.campolead.security.AccessContextService;
import com.campolead.web.auth.dto.AuthLoginRequest;
import com.campolead.web.auth.dto.AuthRegisterRequest;
import com.campolead.web.auth.dto.AuthSessionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final AccessContextService accessContextService;

    @PostMapping("/register")
    public AuthSessionResponse register(@Valid @RequestBody AuthRegisterRequest body) {
        return authService.register(body);
    }

    @PostMapping("/login")
    public AuthSessionResponse login(@Valid @RequestBody AuthLoginRequest body) {
        return authService.login(body);
    }

    @GetMapping("/me")
    public AuthSessionResponse me() {
        AccessContext ctx = accessContextService.require();
        return authService.me(ctx.getUserId());
    }
}
