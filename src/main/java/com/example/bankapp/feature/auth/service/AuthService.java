package com.example.bankapp.feature.auth.service;

import com.example.bankapp.common.exception.BusinessException;
import com.example.bankapp.common.security.JwtService;
import com.example.bankapp.feature.auth.dto.AuthResponseDto;
import com.example.bankapp.feature.auth.dto.LoginRequestDto;
import com.example.bankapp.feature.auth.dto.RegisterRequestDto;
import com.example.bankapp.feature.user.entity.Role;
import com.example.bankapp.feature.user.entity.User;
import com.example.bankapp.feature.user.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            CustomUserDetailsService userDetailsService,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
    }

    public AuthResponseDto register(RegisterRequestDto request) {
        userRepository.findByEmail(request.email()).ifPresent(u -> {
            throw new BusinessException("error.auth.email-exists");
        });

        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .role(Role.ROLE_USER)
                .active(true)
                .createdAt(Instant.now())
                .build();

        userRepository.save(user);

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(userDetails);
        return new AuthResponseDto(token, "Bearer");
    }

    public AuthResponseDto login(LoginRequestDto request) {
        authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.email());
        String token = jwtService.generateToken(userDetails);
        return new AuthResponseDto(token, "Bearer");
    }
}
