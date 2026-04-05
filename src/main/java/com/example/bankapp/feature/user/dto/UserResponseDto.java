package com.example.bankapp.feature.user.dto;

import com.example.bankapp.feature.user.entity.Role;

public record UserResponseDto(Long id, String email, String fullName, Role role, Boolean active) {
}
