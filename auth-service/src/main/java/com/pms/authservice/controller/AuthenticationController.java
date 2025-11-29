package com.pms.authservice.controller;

import com.pms.authservice.dto.*;
import com.pms.authservice.entity.User;
import com.pms.authservice.repository.RefreshTokenRepository;
import com.pms.authservice.repository.UserRepository;
import com.pms.authservice.security.JwtUtil;
import com.pms.authservice.service.AuthenticationService;
import com.pms.authservice.service.RefreshTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "auth", description = "API for managing users")
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenService refreshTokenService;
    private final JwtUtil jwtUtil;

    public AuthenticationController(AuthenticationService authenticationService, UserRepository userRepository, PasswordEncoder passwordEncoder, RefreshTokenRepository refreshTokenRepository, RefreshTokenService refreshTokenService, JwtUtil jwtUtil) {
        this.authenticationService = authenticationService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenService = refreshTokenService;
        this.jwtUtil = jwtUtil;
    }


    @PostMapping("/login")
    @Operation(description = "User login")
    public ResponseEntity<LoginResponseDto> loginUser(@RequestBody LoginRequestDto request) {
        Optional<String> tokenOptional = authenticationService.authenticate(request);
        if (tokenOptional.isEmpty()){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String token = tokenOptional.get();
        return ResponseEntity.ok(new LoginResponseDto(token));
    }

    @GetMapping("/validate")
    @Operation(summary = "Validate token")
    public ResponseEntity<Void> validateToken(@RequestHeader("Authorization") String authHeader){
        if (authHeader == null || !authHeader.startsWith("Bearer ")){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return authenticationService.validateToken(authHeader.substring(7))
                ? ResponseEntity.ok().build()
                : ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @PostMapping("/register")
    @Operation(description = "Register user")
    public ResponseEntity<RegisterResponseDto> registerUser(@RequestBody RegisterRequestDto request) {
        if (userRepository.existsByEmail(request.getEmail())){
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        final User user = new User(
                null,
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                request.getRole()
        );
        userRepository.save(user);
        String message = "User registered successfully";
        return ResponseEntity.ok(new RegisterResponseDto(message));
    }

    public ResponseEntity<RefreshTokenResponseDto> refreshToken(@RequestBody RefreshTokenRequestDto request) {
        String requestToken = request.getPayload().get("refreshToken");
        return refreshTokenRepository.findByRefreshToken(requestToken)
                .map(token -> {
                    if (!refreshTokenService.isTokenValid(token)){
                        refreshTokenRepository.delete(token);
                        return ResponseEntity
                                .badRequest()
                                .body(new RefreshTokenResponseDto(Map.of("error", "Refresh token expired. Please log in again.")));
                    }
                    String newToken = jwtUtil.generateToken(
                            token.getUser().getEmail(),
                            token.getUser().getRole()
                    );
                    return ResponseEntity.ok(new RefreshTokenResponseDto(Map.of("token", newToken)));
                })
                .orElse(ResponseEntity
                        .badRequest()
                        .body(new RefreshTokenResponseDto(Map.of("error", "Invalid refresh token"))));
    }
}
