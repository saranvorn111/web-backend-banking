package saran.spring.banking.service;

import saran.spring.banking.dto.AuthResponse;
import saran.spring.banking.dto.LoginRequest;
import saran.spring.banking.dto.RegisterRequest;
import saran.spring.banking.dto.UserResponse;

public interface AuthService {

    UserResponse register(RegisterRequest registerRequest);

    AuthResponse login(LoginRequest loginRequest);

    UserResponse getCurrentUser(String email);
}
