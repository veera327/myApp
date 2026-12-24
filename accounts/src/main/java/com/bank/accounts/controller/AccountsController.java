package com.bank.accounts.controller;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bank.accounts.constants.AccountsConstants;
import com.bank.accounts.security.JwtUtil;
//import com.bank.accounts.entity.BaseEntity;
import com.bank.accounts.service.AccountService;
import com.bank.accounts.service.NetbankingService;
import com.bank.accountsdto.AccountsDto;
import com.bank.accountsdto.CustomerDto;
import com.bank.accountsdto.LoginDto;
import com.bank.accountsdto.NetBankingDto;
import com.bank.accountsdto.ResponseDto;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;


@RestController
@RequiredArgsConstructor
@RequestMapping(path="/api", produces = MediaType.APPLICATION_JSON_VALUE)
public class AccountsController {
	
	
	private final AccountService accountService;
	private final NetbankingService netBankingService;
	private final JwtUtil jwtUtils;
	
	@Value("${server.port}")
	private String port;
	
	//public API no JWT is required for this
	@PostMapping("/Accountregister")
	public ResponseEntity<ResponseDto> create(@Valid @RequestBody CustomerDto customerDto){
		
		accountService.createAccount(customerDto);
		return ResponseEntity.
				status(HttpStatus.CREATED).
				body(new ResponseDto(AccountsConstants.STATUS_201,AccountsConstants.MESSAGE_201));
		
	}
	
	@PutMapping("/debit")
	public ResponseEntity<String> debit(
	        @RequestParam Long accountNumber,
	        @RequestParam BigDecimal amount) {

	    accountService.debit(accountNumber, amount);
	    return ResponseEntity.ok("Amount debited successfully");
	}
	
	@PutMapping("/credit")
	public ResponseEntity<String> credit(
	        @RequestParam Long accountNumber,
	        @RequestParam BigDecimal amount) {

	    accountService.credit(accountNumber, amount);
	    return ResponseEntity.ok("Amount credited successfully");
	}
	
	@PutMapping("/transfer")
	public ResponseEntity<String> transfer(
	        @RequestParam Long fromAccount,
	        @RequestParam Long toAccount,
	        @RequestParam BigDecimal amount,
	        @RequestParam String transactionReference,
	        @RequestHeader("Idempotency-Key") String idempotencyKey) {

	    accountService.transfer(fromAccount, toAccount, amount,transactionReference,idempotencyKey);

	    return ResponseEntity.ok("Amount transferred successfully"+transactionReference);
	}
	
	@PostMapping("/Createnetbanking")
	public ResponseEntity<ResponseDto> createnetBanking(@Valid @RequestBody NetBankingDto netBankingDto ){	
		netBankingService.createnetbanking(netBankingDto);
		return ResponseEntity.
				status(HttpStatus.CREATED).
				body(new ResponseDto(AccountsConstants.STATUS_201,AccountsConstants.MESSAGE_201));
		
	}
	
	
	/* to insert the records into database
	 * @PostMapping("/load") public String load(@RequestParam int count) {
	 * accountService.loadCustomers(count); return "Started"; }
	 */
	
	@GetMapping("/customers")
	public ResponseEntity<CustomerDto> getCustomerByEmail(@RequestParam String email) {
	    return ResponseEntity.ok(accountService.getCustomerByEmail(email));
	}
	
	@GetMapping("/accounts/{accountNumber}")
	public String getAccountDetails(@PathVariable long accountNumber,
			 @RequestHeader("X-Correlation-ID")
    		 String correlationId) {
		 System.out.println(
	                "[" + correlationId +
	                "] ACCOUNT REQUEST RECEIVED: "
	                + accountNumber
	        );
	   AccountsDto ac= accountService.getAccountDetails(accountNumber);
	   // return ac.getBranchAddress();
	    return "Account Service running on port: " + port;
	}
	
	@GetMapping("/balance")
	public String balance() {
		return "CI/CD Deployment Successful! Balance = ₹50000";
		}
	@PostMapping("/loginnetBanking")
	public String postMethodName(@RequestBody LoginDto dto) {
		//TODO: process POST request
		return netBankingService.getCustomer(dto);
		
	}
	
	@GetMapping("/test")
	public String test(@RequestHeader("Authorization") String header) {

	    String token = header.substring(7);

	    System.out.println(jwtUtils.extractCustomerId(token));

	    return "Valid Token";
	}
	
	@GetMapping("/validate")
	public String validate(@RequestHeader("Authorization") String header) {

	    String token = header.substring(7);

	    if (jwtUtils.validateToken(token)) {
	        return "Token Valid";
	    }

	    return "Invalid Token";
	}
	
}