package az.examapp.modules.auth.controller;

import az.examapp.common.annotation.CurrentAdmin;
import az.examapp.common.annotation.Public;
import az.examapp.common.response.ApiResponse;
import az.examapp.modules.auth.dto.auth.request.LoginRequest;
import az.examapp.modules.auth.dto.auth.request.RefreshRequest;
import az.examapp.modules.auth.dto.auth.response.LoginResponse;
import az.examapp.modules.auth.service.AuthService;
import az.examapp.security.CustomAdminDetails;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Admin Auth")
@RestController
@RequestMapping("/admin/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Public
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @Public
    @PostMapping("/refresh")
    public ApiResponse<LoginResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return ApiResponse.ok(authService.refresh(request));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestBody(required = false) RefreshRequest request,
                                     @CurrentAdmin CustomAdminDetails currentAdmin) {
        authService.logout(request, currentAdmin);
        return ApiResponse.ok(null);
    }
}
