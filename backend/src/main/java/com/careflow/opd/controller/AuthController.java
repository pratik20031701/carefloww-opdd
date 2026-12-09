package com.careflow.opd.controller;

import com.careflow.opd.dto.AuthSessionResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @GetMapping("/session")
    public AuthSessionResponse session(Authentication authentication) {
        return new AuthSessionResponse(authentication.getName());
    }
}
