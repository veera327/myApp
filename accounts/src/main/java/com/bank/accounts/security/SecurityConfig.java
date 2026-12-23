package com.bank.accounts.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Configuration
@EnableWebSecurity
@AllArgsConstructor
public class SecurityConfig {
	
	private JwtAuthenticationFilter jwtAuthenticationFilter;
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http)
			throws Exception{
		 http.csrf(csrf -> csrf.disable());
		 http.sessionManagement(session ->
	        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
		 http.authorizeHttpRequests(
				 auth->auth.requestMatchers(
						 "/api/Accountregister",
		                 "/api/loginnetBanking",
		                 "/api/createnetbanking",
		                 "/api/accounts/**",
		                 "/api/balance")
				 .permitAll()
				 .anyRequest()
		         .authenticated());
		 
		 http.addFilterBefore(
				  jwtAuthenticationFilter,
		            UsernamePasswordAuthenticationFilter.class);

		 
		return http.build();
		
	}

}
