package com.zjgsu.ljt.user_service.controller;

import com.zjgsu.ljt.user_service.common.ApiResponse;
import com.zjgsu.ljt.user_service.dto.LoginRequest;
import com.zjgsu.ljt.user_service.dto.LoginResponse;
import com.zjgsu.ljt.user_service.model.User;
import com.zjgsu.ljt.user_service.repository.UserRepository;
import com.zjgsu.ljt.user_service.util.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    /**
     * User login
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest loginRequest) {
        // 1. Find user by username
        Optional<User> userOpt = userRepository.findByUsername(loginRequest.getUsername());

        if (userOpt.isEmpty()) {
            return ResponseEntity.ok(ApiResponse.error(401, "Username or password incorrect"));
        }

        User user = userOpt.get();

        // 2. Check if user is active
        if (!user.getIsActive()) {
            return ResponseEntity.ok(ApiResponse.error(403, "User account is disabled"));
        }

        // 3. Validate password
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            return ResponseEntity.ok(ApiResponse.error(401, "Username or password incorrect"));
        }

        // 4. Generate JWT Token
        String token = jwtUtil.generateToken(
                user.getId(),
                user.getName(),
                user.getUserType().toString()// Use user type as role
        );

        // 5. Build response
        LoginResponse loginResponse = new LoginResponse(
                token,
                user.getId(),
                user.getName(),
                user.getUserType(),
                jwtExpiration
        );

        return ResponseEntity.ok(ApiResponse.success(loginResponse));
    }

    /**
     * User registration
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<User>> register(@Valid @RequestBody User user) {
        // 1. Check if username already exists
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            return ResponseEntity.ok(ApiResponse.error(400, "Username already exists"));
        }

        // 2. Check if email already exists
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return ResponseEntity.ok(ApiResponse.error(400, "Email already exists"));
        }

        // 3. Set default values
        if (user.getUserType() == null) {
            user.setUserType(User.UserType.READER); // Default registration as reader
        }
        if (user.getIsActive() == null) {
            user.setIsActive(true); // Default active
        }
        if (user.getMaxBorrowLimit() == null) {
            user.setMaxBorrowLimit(5); // Default borrow limit 5 books
        }
        if (user.getCurrentBorrowed() == null) {
            user.setCurrentBorrowed(0); // Default current borrowed count is 0
        }

        // 4. Encrypt password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // 5. Save user
        User savedUser = userRepository.save(user);

        // 6. Remove password from response
        savedUser.setPassword(null);

        return ResponseEntity.ok(ApiResponse.success(savedUser));
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(ApiResponse.success("User Service is healthy"));
    }
}
