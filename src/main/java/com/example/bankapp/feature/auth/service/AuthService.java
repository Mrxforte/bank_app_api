package com.example.bankapp.feature.auth.service;

import com.example.bankapp.common.exception.BusinessException;
import com.example.bankapp.common.security.LoginAttemptService;
import com.example.bankapp.common.security.JwtService;
import com.example.bankapp.common.util.InputSanitizer;
import com.example.bankapp.feature.auth.dto.AuthResponseDto;
import com.example.bankapp.feature.auth.dto.LoginRequestDto;
import com.example.bankapp.feature.auth.dto.RegisterRequestDto;
import com.example.bankapp.feature.user.entity.Role;
import com.example.bankapp.feature.user.entity.User;
import com.example.bankapp.feature.user.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final LoginAttemptService loginAttemptService;

    public AuthService(UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            CustomUserDetailsService userDetailsService,
            JwtService jwtService,
            LoginAttemptService loginAttemptService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.loginAttemptService = loginAttemptService;
    }

    public AuthResponseDto register(RegisterRequestDto request) {
        String normalizedEmail = normalizeEmail(request.email());

        userRepository.findByEmailIgnoreCase(normalizedEmail).ifPresent(u -> {
            throw new BusinessException("error.auth.email-exists");
        });

        User user = User.builder()
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.password()))
                .fullName(InputSanitizer.sanitizeFreeText(request.fullName()))
                .role(Role.ROLE_USER)
                .active(true)
                .createdAt(Instant.now())
                .build();

        userRepository.save(user);

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(userDetails);
        return new AuthResponseDto(token, "Bearer");
    }

    public AuthResponseDto login(LoginRequestDto request, String clientIp) {
        String normalizedEmail = normalizeEmail(request.email());
        String attemptKey = clientIp + "|" + normalizedEmail;

        if (loginAttemptService.isBlocked(attemptKey)) {
            throw new BusinessException("error.auth.too-many-attempts", HttpStatus.TOO_MANY_REQUESTS);
        }

        try {
            authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken(normalizedEmail, request.password()));
        } catch (BadCredentialsException ex) {
            loginAttemptService.registerFailure(attemptKey);
            throw ex;
        }

        loginAttemptService.registerSuccess(attemptKey);
        UserDetails userDetails = userDetailsService.loadUserByUsername(normalizedEmail);
        String token = jwtService.generateToken(userDetails);
        return new AuthResponseDto(token, "Bearer");
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
