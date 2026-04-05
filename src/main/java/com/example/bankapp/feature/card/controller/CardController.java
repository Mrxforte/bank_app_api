package com.example.bankapp.feature.card.controller;

import com.example.bankapp.feature.card.dto.CardCreateRequestDto;
import com.example.bankapp.feature.card.dto.CardResponseDto;
import com.example.bankapp.feature.card.dto.CardStatusUpdateRequestDto;
import com.example.bankapp.feature.card.entity.CardStatus;
import com.example.bankapp.feature.card.service.CardService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@Validated
@RequestMapping("/api/v1/cards")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CardResponseDto createCard(@Valid @RequestBody CardCreateRequestDto request) {
        return cardService.createCard(request);
    }

    @GetMapping("/me")
    public Page<CardResponseDto> getMyCards(
            @RequestParam(required = false) CardStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiryBefore,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiryAfter,
            @PageableDefault(page = 0, size = 10) Pageable pageable) {
        return cardService.getMyCards(status, expiryBefore, expiryAfter, pageable);
    }

    @GetMapping
    public Page<CardResponseDto> getAllCards(
            @RequestParam(required = false) CardStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiryBefore,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiryAfter,
            @RequestParam(required = false) @Size(max = 150) String ownerName,
            @PageableDefault(page = 0, size = 10) Pageable pageable) {
        return cardService.getAllCards(status, expiryBefore, expiryAfter, ownerName, pageable);
    }

    @PatchMapping("/{cardId}/status")
    public CardResponseDto updateStatus(@PathVariable Long cardId,
            @Valid @RequestBody CardStatusUpdateRequestDto request) {
        return cardService.updateStatus(cardId, request);
    }
}
