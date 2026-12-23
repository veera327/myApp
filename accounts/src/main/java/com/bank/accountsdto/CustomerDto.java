package com.bank.accountsdto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CustomerDto {
	
	@NotBlank(message = "Name cannot be blank")
	private String name;
	
	@Email(message = "Invalid email")
	@NotEmpty(message = "Email cannot be empty")
	private String email;
	
	@NotEmpty(message = "Mobile number cannot be empty")
	@Pattern(regexp = "(^$|[0-9]{10})", message = "Mobile number must be 10 digits")
	private String mobileNumber;

}
