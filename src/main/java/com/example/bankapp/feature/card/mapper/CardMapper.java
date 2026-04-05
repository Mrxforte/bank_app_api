package com.example.bankapp.feature.card.mapper;

import com.example.bankapp.feature.card.dto.CardResponseDto;
import com.example.bankapp.feature.card.entity.Card;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CardMapper {

    @Mapping(target = "ownerId", source = "owner.id")
    @Mapping(target = "ownerName", source = "owner.fullName")
    CardResponseDto toDto(Card card);
}
