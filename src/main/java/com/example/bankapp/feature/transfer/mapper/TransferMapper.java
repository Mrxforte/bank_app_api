package com.example.bankapp.feature.transfer.mapper;

import com.example.bankapp.feature.transfer.dto.TransferResponseDto;
import com.example.bankapp.feature.transfer.entity.Transfer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TransferMapper {

    @Mapping(target = "sourceCardId", source = "sourceCard.id")
    @Mapping(target = "targetCardId", source = "targetCard.id")
    TransferResponseDto toDto(Transfer transfer);
}
