package com.bank.accounts.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.bank.accountsdto.ResponseDto;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	@ExceptionHandler(CustomerAlreadyExistsException.class)
	  public ResponseEntity<ResponseDto> handleCustomerAlreadyExistsException(
	            CustomerAlreadyExistsException ex) {

	        ResponseDto response = new ResponseDto(
	                "409",
	                ex.getMessage());

	        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
	    }
	
	@ExceptionHandler(CustomerNotFoundException.class)
	  public ResponseEntity<ResponseDto> handleCustomerNotFoundException(
			  CustomerNotFoundException ex) {

	        ResponseDto response = new ResponseDto(
	                "404",
	                ex.getMessage());

	        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
	    }
	
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ResponseDto> handleValidationException(
			MethodArgumentNotValidException ex) {

	    String errorMessage = ex.getBindingResult()
	            .getFieldError()
	            .getDefaultMessage();

	    ResponseDto response = new ResponseDto(
	            "400",
	            errorMessage);

	    return ResponseEntity
	            .status(HttpStatus.BAD_REQUEST)
	            .body(response);
	}
	 @ExceptionHandler(IllegalArgumentException.class)
	    public ResponseEntity<String> handleIllegalArgument(
	            IllegalArgumentException ex) {

	        return ResponseEntity
	                .badRequest()
	                .body(ex.getMessage());
	    }
}
