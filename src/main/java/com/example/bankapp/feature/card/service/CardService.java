package com.example.bankapp.feature.card.service;

import com.example.bankapp.common.exception.BusinessException;
import com.example.bankapp.common.security.CurrentUserService;
import com.example.bankapp.common.util.CardNumberHashing;
import com.example.bankapp.common.util.CardMaskingUtil;
import com.example.bankapp.feature.card.dto.CardCreateRequestDto;
import com.example.bankapp.feature.card.dto.CardResponseDto;
import com.example.bankapp.feature.card.dto.CardStatusUpdateRequestDto;
import com.example.bankapp.feature.card.entity.Card;
import com.example.bankapp.feature.card.entity.CardStatus;
import com.example.bankapp.feature.card.mapper.CardMapper;
import com.example.bankapp.feature.card.repository.CardRepository;
import com.example.bankapp.feature.user.entity.User;
import com.example.bankapp.feature.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final CardMapper cardMapper;

    public CardService(CardRepository cardRepository,
            UserRepository userRepository,
            CurrentUserService currentUserService,
            CardMapper cardMapper) {
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
        this.cardMapper = cardMapper;
    }

    public CardResponseDto createCard(CardCreateRequestDto request) {
        if (!currentUserService.isAdmin()) {
            throw new BusinessException("error.auth.forbidden");
        }

        User owner = userRepository.findById(request.ownerId())
                .orElseThrow(() -> new BusinessException("error.user.not-found"));

        String cardNumberHash = CardNumberHashing.hash(request.cardNumber());
        cardRepository.findByCardNumberHash(cardNumberHash).ifPresent(c -> {
            throw new BusinessException("error.card.number-exists");
        });

        Card card = Card.builder()
                .cardNumber(request.cardNumber())
                .cardNumberHash(cardNumberHash)
                .expiryDate(request.expiryDate())
                .balance(request.initialBalance())
                .status(CardStatus.ACTIVE)
                .owner(owner)
                .createdAt(LocalDateTime.now())
                .build();

        Card saved = cardRepository.save(card);
        return maskCard(cardMapper.toDto(saved));
    }

    public Page<CardResponseDto> getMyCards(CardStatus status,
            java.time.LocalDate expiryBefore,
            java.time.LocalDate expiryAfter,
            Pageable pageable) {
        Long userId = currentUserService.getCurrentUser().getId();

        Specification<Card> spec = Specification.where(CardSpecifications.ownerIdEquals(userId))
                .and(CardSpecifications.statusEquals(status))
                .and(CardSpecifications.expiryBefore(expiryBefore))
                .and(CardSpecifications.expiryAfter(expiryAfter));

        return cardRepository.findAll(spec, pageable).map(cardMapper::toDto).map(this::maskCard);
    }

    public Page<CardResponseDto> getAllCards(CardStatus status,
            java.time.LocalDate expiryBefore,
            java.time.LocalDate expiryAfter,
            String ownerName,
            Pageable pageable) {
        if (!currentUserService.isAdmin()) {
            throw new BusinessException("error.auth.forbidden");
        }

        Specification<Card> spec = Specification.where(CardSpecifications.statusEquals(status))
                .and(CardSpecifications.expiryBefore(expiryBefore))
                .and(CardSpecifications.expiryAfter(expiryAfter))
                .and(CardSpecifications.ownerNameContains(ownerName));

        return cardRepository.findAll(spec, pageable).map(cardMapper::toDto).map(this::maskCard);
    }

    public CardResponseDto updateStatus(Long cardId, CardStatusUpdateRequestDto request) {
        if (!currentUserService.isAdmin()) {
            throw new BusinessException("error.auth.forbidden");
        }

        Card card = cardRepository.findById(cardId).orElseThrow(() -> new BusinessException("error.card.not-found"));
        card.setStatus(request.status());
        Card saved = cardRepository.save(card);
        return maskCard(cardMapper.toDto(saved));
    }

    public Card findById(Long cardId) {
        return cardRepository.findById(cardId).orElseThrow(() -> new BusinessException("error.card.not-found"));
    }

    private CardResponseDto maskCard(CardResponseDto dto) {
        return new CardResponseDto(
                dto.id(),
                CardMaskingUtil.mask(dto.cardNumber()),
                dto.balance(),
                dto.expiryDate(),
                dto.status(),
                dto.ownerId(),
                dto.ownerName());
    }
}
