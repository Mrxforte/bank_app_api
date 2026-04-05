package com.example.bankapp.feature.user.mapper;

import com.example.bankapp.feature.user.dto.UserResponseDto;
import com.example.bankapp.feature.user.entity.Role;
import com.example.bankapp.feature.user.entity.User;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-05T11:52:41-0700",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.45.0.v20260224-0835, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public UserResponseDto toDto(User user) {
        if ( user == null ) {
            return null;
        }

        Long id = null;
        String email = null;
        String fullName = null;
        Role role = null;
        Boolean active = null;

        id = user.getId();
        email = user.getEmail();
        fullName = user.getFullName();
        role = user.getRole();
        active = user.getActive();

        UserResponseDto userResponseDto = new UserResponseDto( id, email, fullName, role, active );

        return userResponseDto;
    }
}
