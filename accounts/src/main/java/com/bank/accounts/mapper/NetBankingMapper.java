package com.bank.accounts.mapper;


import com.bank.accounts.entity.Customer;
import com.bank.accounts.entity.NetBankingUsers;
import com.bank.accountsdto.CustomerDto;
import com.bank.accountsdto.NetBankingDto;

public class NetBankingMapper {
	public static NetBankingDto mapToUserDto(NetBankingUsers customer, NetBankingDto dto) {
		dto.setName(customer.getName());
		dto.setEmail(customer.getEmail());
		dto.setPassword(customer.getPassword());
        return dto;
    }

	public static NetBankingUsers mapToUser(Customer customer,NetBankingDto dto, NetBankingUsers user) {
		  user.setCustomerId(customer.getCustomerId());
		    user.setName(customer.getName());
		    user.setEmail(customer.getEmail());
		    user.setPassword(dto.getPassword());

		    return user;
    }

}
