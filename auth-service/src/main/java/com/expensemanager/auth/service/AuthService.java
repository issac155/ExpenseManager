package com.expensemanager.auth.service;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.expensemanager.auth.common.ApiException;
import com.expensemanager.auth.entity.User;
import com.expensemanager.auth.repository.UserRepository;
import com.expensemanager.auth.web.Dtos.LoginRequest;
import com.expensemanager.auth.web.Dtos.RegisterRequest;
import com.expensemanager.auth.web.Dtos.TokenResponse;
import com.expensemanager.auth.web.Dtos.UserResponse;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwt;
    private final LoginAttempts attempts;
    private final String dummyHash;

    public AuthService(UserRepository userRepository,
            PasswordEncoder passwordEncoder, JwtUtil jwt,
            LoginAttempts attempts) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwt = jwt;
        this.attempts = attempts;

        this.dummyHash = passwordEncoder.encode(
                "dummy-" + UUID.randomUUID()
        );
    }

    public UserResponse register(RegisterRequest request) {

        String username = request.username()
                .trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByUsername(username)) {
            throw new ApiException(HttpStatus.CONFLICT, "User name not found.");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(request.email() == null || request.email().isEmpty()
                ? null
                : request.email().trim()
        );
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        User savedUser = userRepository.save(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail()
        );
    }

    public TokenResponse login(LoginRequest request) {
        String username = normalize(request.username());
        if (attempts.isBlocked(username)) {
            throw new ApiException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Too many failed attempts. Try again later."
            );
        }
        Optional<User> user
                = userRepository.findByUsername(username);

        boolean passwordOk = passwordEncoder.matches(
                request.password(),
                user.map(User::getPasswordHash)
                        .orElse(dummyHash)
        );
        if (user.isEmpty() || !passwordOk) {

            attempts.recordFailure(username);

            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid username or password."
            );
        }
        attempts.recordSuccess(username);
        return tokensFor(user.get().getId());

    }

    public TokenResponse refresh(String refreshToken) {

        Long userId = jwt.readUserId(
                refreshToken,
                "refresh"
        );

        if (userId == null || !userRepository.existsById(userId)) {

            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "Session expired. Please sign in again."
            );
        }

        return tokensFor(userId);
    }

    // GENERATE BOTH TOKENS
    private TokenResponse tokensFor(long userId) {

        return new TokenResponse(
                jwt.createAccessToken(userId),
                jwt.createRefreshToken(userId),
                jwt.accessSeconds()
        );
    }

    private String normalize(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }
}
