package com.bank.accounts.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bank.accounts.entity.Customer;
import com.bank.accounts.entity.NetBankingUsers;

public interface NetBankingRepository extends JpaRepository<NetBankingUsers,Long>{

}
