package com.bank.accounts.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "account_transfers",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_transaction_reference",
            columnNames = "transaction_reference"
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountTransfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String idempotencyKey;

    @Column(name = "transaction_reference",
            nullable = false,
            unique = true)
    private String transactionReference;

    private Long fromAccount;

    private Long toAccount;

    private BigDecimal amount;

    private String status;
}
