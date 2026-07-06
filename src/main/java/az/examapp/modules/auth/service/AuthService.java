package az.examapp.modules.auth.service;

import az.examapp.modules.auth.dto.auth.request.LoginRequest;
import az.examapp.modules.auth.dto.auth.request.RefreshRequest;
import az.examapp.modules.auth.dto.auth.response.LoginResponse;
import az.examapp.security.CustomAdminDetails;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    LoginResponse refresh(RefreshRequest request);
    void logout(RefreshRequest request, CustomAdminDetails currentAdmin);
}
