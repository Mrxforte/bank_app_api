package com.example.bankapp.feature.user.service;

import com.example.bankapp.common.exception.BusinessException;
import com.example.bankapp.common.security.CurrentUserService;
import com.example.bankapp.common.util.InputSanitizer;
import com.example.bankapp.feature.user.dto.UserResponseDto;
import com.example.bankapp.feature.user.mapper.UserMapper;
import com.example.bankapp.feature.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final CurrentUserService currentUserService;

    public UserService(UserRepository userRepository, UserMapper userMapper, CurrentUserService currentUserService) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.currentUserService = currentUserService;
    }

    public UserResponseDto getCurrentUserProfile() {
        return userMapper.toDto(currentUserService.getCurrentUser());
    }

    public Page<UserResponseDto> getUsers(String fullName, Pageable pageable) {
        if (!currentUserService.isAdmin()) {
            throw new BusinessException("error.auth.forbidden");
        }
        if (fullName != null && !fullName.isBlank()) {
            String sanitized = InputSanitizer.sanitizeFreeText(fullName);
            return userRepository.findByFullNameContainingIgnoreCase(sanitized, pageable).map(userMapper::toDto);
        }
        return userRepository.findAll(pageable).map(userMapper::toDto);
    }
}
