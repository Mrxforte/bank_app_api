package com.example.bankapp.feature.user.mapper;

import com.example.bankapp.feature.user.dto.UserResponseDto;
import com.example.bankapp.feature.user.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponseDto toDto(User user);
}
