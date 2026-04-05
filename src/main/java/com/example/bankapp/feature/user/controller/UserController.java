package com.example.bankapp.feature.user.controller;

import com.example.bankapp.feature.user.dto.UserResponseDto;
import com.example.bankapp.feature.user.service.UserService;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserResponseDto me() {
        return userService.getCurrentUserProfile();
    }

    @GetMapping
    public Page<UserResponseDto> getUsers(
            @RequestParam(required = false) @Size(max = 150) String fullName,
            @PageableDefault(page = 0, size = 10) Pageable pageable) {
        return userService.getUsers(fullName, pageable);
    }
}
