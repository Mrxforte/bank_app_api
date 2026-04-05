package com.example.bankapp.feature.card.mapper;

import com.example.bankapp.feature.card.dto.CardResponseDto;
import com.example.bankapp.feature.card.entity.Card;
import com.example.bankapp.feature.card.entity.CardStatus;
import com.example.bankapp.feature.user.entity.User;
import java.math.BigDecimal;
import java.time.LocalDate;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-05T11:52:41-0700",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.45.0.v20260224-0835, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class CardMapperImpl implements CardMapper {

    @Override
    public CardResponseDto toDto(Card card) {
        if ( card == null ) {
            return null;
        }

        Long ownerId = null;
        String ownerName = null;
        Long id = null;
        String cardNumber = null;
        BigDecimal balance = null;
        LocalDate expiryDate = null;
        CardStatus status = null;

        ownerId = cardOwnerId( card );
        ownerName = cardOwnerFullName( card );
        id = card.getId();
        cardNumber = card.getCardNumber();
        balance = card.getBalance();
        expiryDate = card.getExpiryDate();
        status = card.getStatus();

        CardResponseDto cardResponseDto = new CardResponseDto( id, cardNumber, balance, expiryDate, status, ownerId, ownerName );

        return cardResponseDto;
    }

    private Long cardOwnerId(Card card) {
        if ( card == null ) {
            return null;
        }
        User owner = card.getOwner();
        if ( owner == null ) {
            return null;
        }
        Long id = owner.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private String cardOwnerFullName(Card card) {
        if ( card == null ) {
            return null;
        }
        User owner = card.getOwner();
        if ( owner == null ) {
            return null;
        }
        String fullName = owner.getFullName();
        if ( fullName == null ) {
            return null;
        }
        return fullName;
    }
}
