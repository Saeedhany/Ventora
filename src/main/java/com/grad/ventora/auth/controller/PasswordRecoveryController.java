package com.grad.ventora.auth.controller;

import com.grad.ventora.auth.dto.ForgotPasswordRequest;
import com.grad.ventora.auth.dto.PasswordRecoveryResponse;
import com.grad.ventora.auth.service.PasswordRecoveryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class PasswordRecoveryController {

    private final PasswordRecoveryService passwordRecoveryService;

    @PostMapping("/forgot-password")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public PasswordRecoveryResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return new PasswordRecoveryResponse(
                passwordRecoveryService.requestPasswordReset(request.email())
        );
    }
}
