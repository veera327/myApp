package com.bank.accountsdto;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;

import lombok.Data;

@Data
public class ErrorResponseDto {
	
	
	
	
	

	
	private String apiPath;
	
	private String errorMsg;
	
	private HttpStatus errorCode;
	
	private LocalDateTime errorTime;
	

}
