package com.example.bankapp.feature.transfer.repository;

import com.example.bankapp.feature.transfer.entity.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferRepository extends JpaRepository<Transfer, Long> {
}
