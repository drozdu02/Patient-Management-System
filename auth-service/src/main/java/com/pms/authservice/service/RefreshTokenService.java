package com.pms.authservice.service;

import com.pms.authservice.entity.RefreshToken;
import com.pms.authservice.repository.RefreshTokenRepository;
import com.pms.authservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class RefreshTokenService {
    @Value("${jwt.expiration}")
    private Long refreshTokenExpiration;

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, UserRepository userRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
    }

    public RefreshToken createRefreshToken(String email) {
        var token = new RefreshToken();
        token.setUser(userRepository.findByEmail(email));
        token.setExpirationDate(Instant.now().plusMillis(refreshTokenExpiration));
        token.setRefreshToken(UUID.randomUUID().toString());
        return refreshTokenRepository.save(token);
    }
    public boolean isTokenValid(RefreshToken token){
        return token.getExpirationDate().isBefore(Instant.now());
    }


}
