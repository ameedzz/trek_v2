package com.trek.service.impl;

import com.trek.dto.request.LoginRequest;
import com.trek.dto.request.RegisterRequest;
import com.trek.dto.response.AuthResponse;
import com.trek.entity.RefreshToken;
import com.trek.entity.Role;
import com.trek.entity.User;
import com.trek.exception.InvalidTokenException;
import com.trek.repository.RefreshTokenRepository;
import com.trek.repository.RoleRepository;
import com.trek.repository.UserRepository;
import com.trek.security.JwtUtils;
import com.trek.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Value("${app.jwt.refresh-expiration}")
    private long refreshExpirationMs;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username is already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already in use");
        }

        Role userRole = roleRepository.findByName(Role.ERole.ROLE_USER)
            .orElseThrow(() -> new RuntimeException("Role not found. Run DB seed first."));

        User user = User.builder()
            .username(request.getUsername())
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            .roles(Set.of(userRole))
            .build();

        userRepository.save(user);
        log.info("[Auth] Registered new user: {}", user.getUsername());

        return login(new LoginRequest() {{
            setUsername(request.getUsername());
            setPassword(request.getPassword());
        }});
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        String accessToken  = jwtUtils.generateToken(authentication);
        String refreshToken = createRefreshToken(userDetails.getId());

        List<String> roles = userDetails.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.toList());

        log.info("[Auth] Login successful: {}", userDetails.getUsername());

        return AuthResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .userId(userDetails.getId())
            .username(userDetails.getUsername())
            .email(userDetails.getEmail())
            .roles(roles)
            .build();
    }

    @Transactional
    public AuthResponse refreshToken(String requestRefreshToken) {
        RefreshToken token = refreshTokenRepository.findByToken(requestRefreshToken)
            .orElseThrow(() -> new InvalidTokenException("Refresh token not found"));

        if (token.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            throw new InvalidTokenException("Refresh token has expired. Please log in again.");
        }

        String newAccessToken = jwtUtils.generateTokenFromUsername(token.getUser().getUsername());
        log.info("[Auth] Token refreshed for user: {}", token.getUser().getUsername());

        return AuthResponse.builder()
            .accessToken(newAccessToken)
            .refreshToken(requestRefreshToken)
            .username(token.getUser().getUsername())
            .build();
    }

    @Transactional
    public void logout(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        refreshTokenRepository.deleteByUser(user);
        log.info("[Auth] Logged out user id={}", userId);
    }

    private String createRefreshToken(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        // Delete existing refresh token
        refreshTokenRepository.deleteByUser(user);

        RefreshToken token = RefreshToken.builder()
            .user(user)
            .token(UUID.randomUUID().toString())
            .expiryDate(Instant.now().plusMillis(refreshExpirationMs))
            .build();

        return refreshTokenRepository.save(token).getToken();
    }
}
