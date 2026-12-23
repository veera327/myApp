package com.bank.accounts.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.accounts.constants.AccountsConstants;
import com.bank.accounts.entity.AccountTransfer;
import com.bank.accounts.entity.Accounts;
import com.bank.accounts.entity.Customer;
import com.bank.accounts.exception.CustomerAlreadyExistsException;
import com.bank.accounts.exception.CustomerNotFoundException;
import com.bank.accounts.mapper.AccountsMapper;
//import com.bank.accounts.mapper.AccountsMapper;
import com.bank.accounts.mapper.CustomerMapper;
import com.bank.accounts.repository.AccountTransferRepository;
import com.bank.accounts.repository.AccountsRepository;
import com.bank.accounts.repository.CustomerRepository;
import com.bank.accountsdto.AccountsDto;
//import com.bank.accountsdto.AccountsDto;
import com.bank.accountsdto.CustomerDto;

import lombok.AllArgsConstructor;
//import lombok.Data;

@Service
@AllArgsConstructor
public class AccountService implements IAccountsService {

	private AccountsRepository accountRepository;
	private CustomerRepository customerRepository;
	private final AccountTransferRepository accountTransferRepository;
	@Override
	@Transactional
	public void createAccount(CustomerDto customerdto)  {
		String mobileNumber= customerdto.getMobileNumber();
		Optional<Customer> cust=customerRepository.findByMobileNumber(mobileNumber);
		if(cust.isPresent()) {
			 throw new CustomerAlreadyExistsException("Customer already exists");
		}
		Customer customer=CustomerMapper.mapToCustomer(customerdto,new Customer()); 
		customer.setCreatedAt(LocalDateTime.now());
		customer.setCreatedBy("ADMIN");
		customerRepository.save(customer);
		accountRepository.save(AccountService.createNewAccount(customer));
		
	}
	
	public static Accounts createNewAccount(Customer customer) {
		
		Accounts newAccount = new Accounts();
        newAccount.setCustomerId(customer.getCustomerId());
        long randomAccNumber = 1000000000L + new Random().nextInt(900000000);

        newAccount.setAccountNumber(randomAccNumber);
        newAccount.setAccountType(AccountsConstants.SAVINGS);
        newAccount.setBranchAddress(AccountsConstants.ADDRESS);
        newAccount.setCreatedAt(LocalDateTime.now());
		newAccount.setCreatedBy("ADMIN");
		newAccount.setBalance(new BigDecimal("10000.00"));
        return newAccount;

	}
	
	@Override
	@Transactional
	public void debit(Long accountNumber, BigDecimal amount) {

	    Accounts account = accountRepository.findById(accountNumber)
	            .orElseThrow(() -> new CustomerNotFoundException("Account not found"));

	    if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
	        throw new IllegalArgumentException("Amount must be greater than zero");
	    }

	    if (account.getBalance().compareTo(amount) < 0) {
	        throw new IllegalArgumentException("Insufficient balance");
	    }

	    account.setBalance(account.getBalance().subtract(amount));
	    accountRepository.save(account);
	}

	@Override
	@Transactional
	public void credit(Long accountNumber, BigDecimal amount) {

	    Accounts account = accountRepository.findById(accountNumber)
	            .orElseThrow(() -> new CustomerNotFoundException("Account not found"));

	    if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
	        throw new IllegalArgumentException("Amount must be greater than zero");
	    }

	    account.setBalance(account.getBalance().add(amount));
	    accountRepository.save(account);
	}

	
	
	//Temporary API to insert some data into database
		public void loadCustomers(int count) {

		    for (int i = 1; i <= count; i++) {

		        CustomerDto dto = new CustomerDto();

		        dto.setName("Customer" + i);
		        dto.setEmail("customer" + i + "@gmail.com");
		        dto.setMobileNumber("90000" + String.format("%05d", i));

		        createAccount(dto);

		        if (i % 1000 == 0) {
		            System.out.println(i + " records inserted");
		        }
		    }
		}

		public CustomerDto getCustomerByEmail(String email) {
			// TODO Auto-generated method stub
			Customer customer= customerRepository.findByEmail(email)
					.orElseThrow(()->new CustomerNotFoundException("Customer does not exist with this email"));
			 return CustomerMapper.mapToCustomerDto(customer, new CustomerDto());
		}

		
		public AccountsDto getAccountDetails(long accountId) {
			Accounts ac=accountRepository.findById(accountId).orElseThrow(
					()->new CustomerNotFoundException("Customer not Exist With this AccountID"));
			return AccountsMapper.mapToAccountsDto(ac, new AccountsDto());
			 
		}

		@Override
		@Transactional
		public void transfer(
		        Long fromAccount,
		        Long toAccount,
		        BigDecimal amount,
		        String transactionReference,
		        String idempotencyKey) {

		    // 1. Validate request identifiers
		    if (transactionReference == null || transactionReference.isBlank()
		            || idempotencyKey == null || idempotencyKey.isBlank()) {
		        throw new IllegalArgumentException("Transaction identifiers are required");
		    }

		    // 2. Check duplicate request
		    Optional<AccountTransfer> existing =
		            accountTransferRepository.findByIdempotencyKey(idempotencyKey);

		    if (existing.isPresent()) {
		        AccountTransfer previous = existing.get();

		        if ("SUCCESS".equals(previous.getStatus())) {
		            return;
		        }

		        throw new IllegalStateException("Transfer is already being processed");
		    }

		    // 3. Validate transfer
		    if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
		        throw new IllegalArgumentException("Invalid transfer amount");
		    }

		    if (fromAccount == null || toAccount == null
		            || fromAccount.equals(toAccount)) {
		        throw new IllegalArgumentException("Invalid account details");
		    }

		    // 4. Fetch accounts
		    Accounts sender = accountRepository.findById(fromAccount)
		            .orElseThrow(() -> new IllegalArgumentException("Sender not found"));

		    Accounts receiver = accountRepository.findById(toAccount)
		            .orElseThrow(() -> new IllegalArgumentException("Receiver not found"));

		    if (sender.getBalance().compareTo(amount) < 0) {
		        throw new IllegalArgumentException("Insufficient balance");
		    }

		    // 5. Update balances
		    sender.setBalance(sender.getBalance().subtract(amount));
		    receiver.setBalance(receiver.getBalance().add(amount));

		    accountRepository.save(sender);
		    accountRepository.save(receiver);

		    // 6. Store transfer record
		    AccountTransfer transfer = new AccountTransfer();
		    transfer.setTransactionReference(transactionReference);
		    transfer.setIdempotencyKey(idempotencyKey);
		    transfer.setFromAccount(fromAccount);
		    transfer.setToAccount(toAccount);
		    transfer.setAmount(amount);
		    transfer.setStatus("SUCCESS");

		    accountTransferRepository.save(transfer);
		}	
}
