package saran.spring.banking.service.impl;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import saran.spring.banking.dto.AuthResponse;
import saran.spring.banking.dto.LoginRequest;
import saran.spring.banking.dto.RegisterRequest;
import saran.spring.banking.dto.UserResponse;
import saran.spring.banking.entity.Role;
import saran.spring.banking.entity.User;
import saran.spring.banking.exception.DuplicateResourceException;
import saran.spring.banking.exception.ResourceNotFoundException;
import saran.spring.banking.repository.UserRepository;
import saran.spring.banking.security.JwtService;
import saran.spring.banking.service.AuthService;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService,
                           AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Override
    @Transactional
    public UserResponse register(RegisterRequest registerRequest) {
        String email = registerRequest.email().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already registered: " + email);
        }

        User user = new User();
        user.setFullName(registerRequest.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(registerRequest.password()));
        user.setRole(Role.USER);

        // no token here on purpose: the client registers, then calls /api/auth/login
        return UserResponse.fromUserEntity(userRepository.save(user));
    }

    @Override
    public AuthResponse login(LoginRequest loginRequest) {
        String email = loginRequest.email().trim().toLowerCase();

        // throws BadCredentialsException -> handled as 401 by GlobalExceptionHandler
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, loginRequest.password())
        );

        User user = findUserByEmail(email);

        return AuthResponse.of(
                jwtService.generateToken(user),
                jwtService.getExpirationMs(),
                UserResponse.fromUserEntity(user)
        );
    }

    @Override
    public UserResponse getCurrentUser(String email) {
        return UserResponse.fromUserEntity(findUserByEmail(email));
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }
}
