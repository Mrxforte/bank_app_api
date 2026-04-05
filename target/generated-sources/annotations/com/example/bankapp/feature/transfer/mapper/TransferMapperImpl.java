package com.example.bankapp.feature.transfer.mapper;

import com.example.bankapp.feature.card.entity.Card;
import com.example.bankapp.feature.transfer.dto.TransferResponseDto;
import com.example.bankapp.feature.transfer.entity.Transfer;
import com.example.bankapp.feature.transfer.entity.TransferStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-05T11:52:41-0700",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.45.0.v20260224-0835, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class TransferMapperImpl implements TransferMapper {

    @Override
    public TransferResponseDto toDto(Transfer transfer) {
        if ( transfer == null ) {
            return null;
        }

        Long sourceCardId = null;
        Long targetCardId = null;
        Long id = null;
        BigDecimal amount = null;
        TransferStatus status = null;
        LocalDateTime createdAt = null;

        sourceCardId = transferSourceCardId( transfer );
        targetCardId = transferTargetCardId( transfer );
        id = transfer.getId();
        amount = transfer.getAmount();
        status = transfer.getStatus();
        createdAt = transfer.getCreatedAt();

        TransferResponseDto transferResponseDto = new TransferResponseDto( id, sourceCardId, targetCardId, amount, status, createdAt );

        return transferResponseDto;
    }

    private Long transferSourceCardId(Transfer transfer) {
        if ( transfer == null ) {
            return null;
        }
        Card sourceCard = transfer.getSourceCard();
        if ( sourceCard == null ) {
            return null;
        }
        Long id = sourceCard.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private Long transferTargetCardId(Transfer transfer) {
        if ( transfer == null ) {
            return null;
        }
        Card targetCard = transfer.getTargetCard();
        if ( targetCard == null ) {
            return null;
        }
        Long id = targetCard.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
