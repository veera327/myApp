package com.bank.accounts.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bank.accounts.entity.AccountTransfer;

public interface AccountTransferRepository
extends JpaRepository<AccountTransfer, Long> {

Optional<AccountTransfer> findByTransactionReference(
    String transactionReference);

Optional<AccountTransfer> findByIdempotencyKey(String idempotencyKey);
}