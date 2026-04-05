package com.example.bankapp.feature.transfer.service;

import com.example.bankapp.common.exception.BusinessException;
import com.example.bankapp.common.security.CurrentUserService;
import com.example.bankapp.feature.card.entity.Card;
import com.example.bankapp.feature.card.entity.CardStatus;
import com.example.bankapp.feature.card.repository.CardRepository;
import com.example.bankapp.feature.transfer.dto.TransferRequestDto;
import com.example.bankapp.feature.transfer.dto.TransferResponseDto;
import com.example.bankapp.feature.transfer.entity.Transfer;
import com.example.bankapp.feature.transfer.entity.TransferStatus;
import com.example.bankapp.feature.transfer.mapper.TransferMapper;
import com.example.bankapp.feature.transfer.repository.TransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class TransferService {

    private final CardRepository cardRepository;
    private final TransferRepository transferRepository;
    private final TransferMapper transferMapper;
    private final CurrentUserService currentUserService;

    public TransferService(CardRepository cardRepository,
            TransferRepository transferRepository,
            TransferMapper transferMapper,
            CurrentUserService currentUserService) {
        this.cardRepository = cardRepository;
        this.transferRepository = transferRepository;
        this.transferMapper = transferMapper;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public TransferResponseDto transfer(TransferRequestDto request) {
        if (request.sourceCardId().equals(request.targetCardId())) {
            throw new BusinessException("error.transfer.same-card");
        }

        Card source = cardRepository.findById(request.sourceCardId())
                .orElseThrow(() -> new BusinessException("error.card.not-found"));
        Card target = cardRepository.findById(request.targetCardId())
                .orElseThrow(() -> new BusinessException("error.card.not-found"));

        Long currentUserId = currentUserService.getCurrentUser().getId();
        if (!source.getOwner().getId().equals(currentUserId)) {
            throw new BusinessException("error.transfer.source-not-owned");
        }
        if (source.getStatus() != CardStatus.ACTIVE || target.getStatus() != CardStatus.ACTIVE) {
            throw new BusinessException("error.transfer.card-not-active");
        }
        if (source.getBalance().compareTo(request.amount()) < 0) {
            throw new BusinessException("error.transfer.insufficient-funds");
        }

        source.setBalance(source.getBalance().subtract(request.amount()));
        target.setBalance(target.getBalance().add(request.amount()));

        cardRepository.save(source);
        cardRepository.save(target);

        Transfer transfer = Transfer.builder()
                .sourceCard(source)
                .targetCard(target)
                .amount(request.amount())
                .status(TransferStatus.SUCCESS)
                .createdAt(LocalDateTime.now())
                .build();

        Transfer saved = transferRepository.save(transfer);
        return transferMapper.toDto(saved);
    }
}
