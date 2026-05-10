package com.shortener.service;

import com.shortener.dto.request.LoginRequest;
import com.shortener.dto.request.SignupRequest;
import com.shortener.dto.response.JwtResponse;
import com.shortener.entity.RefreshToken;
import com.shortener.entity.Role;
import com.shortener.entity.User;
import com.shortener.exception.BadRequestException;
import com.shortener.repository.RefreshTokenRepository;
import com.shortener.repository.RoleRepository;
import com.shortener.repository.UserRepository;
import com.shortener.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void registerUser(SignupRequest request) {
        if (userRepository.existsByEmail(request.getEmail()))
            throw new BadRequestException("Email already in use");
        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .isActive(true)
                .isEmailVerified(false)
                .build();
        Role userRole = roleRepository.findByName("ROLE_USER").orElseThrow(() -> new RuntimeException("Role not found"));
        user.setRoles(Set.of(userRole));
        userRepository.save(user);
    }

    public JwtResponse authenticateUser(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String accessToken = tokenProvider.generateAccessToken(authentication);
        Long userId = ((com.shortener.security.UserPrincipal) authentication.getPrincipal()).getId();
        String refreshToken = tokenProvider.generateRefreshToken(userId);
        saveRefreshToken(userId, refreshToken);
        return JwtResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(900L)
                .userId(userId)
                .email(request.getEmail())
                .build();
    }

    private void saveRefreshToken(Long userId, String token) {
        RefreshToken rt = RefreshToken.builder()
                .token(token)
                .user(userRepository.getReferenceById(userId))
                .expiresAt(LocalDateTime.now().plusDays(7))
                .revoked(false)
                .build();
        refreshTokenRepository.save(rt);
    }

    @Transactional
    public JwtResponse refreshAccessToken(String refreshToken) {
        String token = refreshToken.substring(7);
        RefreshToken stored = refreshTokenRepository.findByTokenAndRevokedFalse(token)
                .orElseThrow(() -> new BadRequestException("Invalid refresh token"));
        if (stored.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new BadRequestException("Refresh token expired");
        Long userId = stored.getUser().getId();
        String newAccessToken = tokenProvider.generateAccessToken(
                new UsernamePasswordAuthenticationToken(userId.toString(), null)
        );
        return JwtResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(token)
                .expiresIn(900L)
                .userId(userId)
                .build();
    }

    @Transactional
    public void logout(String refreshToken) {
        String token = refreshToken.substring(7);
        refreshTokenRepository.findByTokenAndRevokedFalse(token).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
        });
    }
}
