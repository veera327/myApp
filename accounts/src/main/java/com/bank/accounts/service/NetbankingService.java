package com.bank.accounts.service;


import java.util.Optional;

import org.springframework.stereotype.Service;

import com.bank.accounts.entity.Customer;
import com.bank.accounts.entity.NetBankingUsers;
import com.bank.accounts.exception.CustomerAlreadyExistsException;
import com.bank.accounts.exception.CustomerNotFoundException;
import com.bank.accounts.exception.InvalidPasswordException;
import com.bank.accounts.mapper.NetBankingMapper;
import com.bank.accounts.repository.CustomerRepository;
import com.bank.accounts.repository.NetBankingRepository;
import com.bank.accounts.security.JwtUtil;
import com.bank.accountsdto.LoginDto;
import com.bank.accountsdto.NetBankingDto;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class NetbankingService implements INetBankingService{

	private final CustomerRepository customerRepository;
	private final NetBankingRepository netBankingRepo;
	private final JwtUtil jwtUtil;
	
	@Override
	public void createnetbanking(NetBankingDto dto) {
		long custId=dto.getCustomerId();
		Customer customer=customerRepository.findByCustomerId(custId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found"));
		Optional<NetBankingUsers> netBankingUser=netBankingRepo.findById(custId);
		   if(netBankingUser.isEmpty()) {
			NetBankingUsers user=NetBankingMapper.mapToUser(customer, dto, new NetBankingUsers());
			netBankingRepo.save(user);
			}else {
				throw new CustomerAlreadyExistsException("Net Banking User already exists");
			}
	
	}

	public String getCustomer(LoginDto dto) {
		// TODO Auto-generated method stub
		long custID=dto.getCustomerId();
		NetBankingUsers user =netBankingRepo.findById(custID)
				.orElseThrow(()->new CustomerNotFoundException("User not Found"));  
		    if (dto.getPassword().equals(user.getPassword())) {
		    	 return jwtUtil.generateToken(custID);
		    } else {
		        throw new InvalidPasswordException("Invalid password");
		    }
	}

}
