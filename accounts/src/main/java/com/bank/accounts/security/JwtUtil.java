package com.bank.accounts.security;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {
	    @Value("${jwt.secret}")
	    private String secret;

	    @Value("${jwt.expiration}")
	    private long expiration;
	    
	    public String generateToken(long custID) {
	    	
	    	Date now = new Date();
	    	Date expiryDate = new Date(now.getTime() + expiration);
	    	 return Jwts.builder()
	                 .subject(Long.toString(custID))
	                 .issuedAt(now)
	                 .expiration(expiryDate)
	                 .signWith(getSignKey())
	                 .compact();

	    }
	    public  Long extractCustomerId(String token) {
	        return Long.parseLong(
	                Jwts.parser()
	                    .verifyWith((javax.crypto.SecretKey) getSignKey())
	                    .build()
	                    .parseSignedClaims(token)
	                    .getPayload()
	                    .getSubject());
	    }
	    
	    public boolean validateToken(String token) {
	        try {
	            Jwts.parser()
	                .verifyWith((javax.crypto.SecretKey) getSignKey())
	                .build()
	                .parseSignedClaims(token);

	            return true;
	        } catch (Exception e) {
	            return false;
	        }
	    }

		/*
		 * private Key getSignKey() { byte[] keyBytes = Decoders.BASE64.decode(secret);
		 * return Keys.hmacShaKeyFor(keyBytes); }
		 */
		private Key getSignKey() {
		    return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		}


}
