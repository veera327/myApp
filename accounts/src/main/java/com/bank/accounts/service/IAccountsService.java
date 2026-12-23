package com.bank.accounts.service;

import java.math.BigDecimal;

import com.bank.accountsdto.CustomerDto;

public interface IAccountsService {

	void createAccount(CustomerDto customerdto);
	
	void debit(Long accountNumber, BigDecimal amount);

	void credit(Long accountNumber, BigDecimal amount);
	
	void transfer(Long fromAccount, Long toAccount, BigDecimal amount,String transactionReference,String idempotencyKey);
}
