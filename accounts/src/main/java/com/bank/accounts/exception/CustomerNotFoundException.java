package com.bank.accounts.exception;

public class CustomerNotFoundException extends RuntimeException {

	public CustomerNotFoundException(String message) {
	        super(message);
	    }
}
