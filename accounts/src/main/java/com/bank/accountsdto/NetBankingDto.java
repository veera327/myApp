package com.bank.accountsdto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class NetBankingDto {
	
	//@Email
	private String email;
	
	//@NotBlank
	private String name;
	
	@NotBlank
	private String password;
	
	@NotNull(message = "Customer Id is mandatory")
	private Long CustomerId;

}
