package com.datashare.backend.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;

@Service
public class JwtService {
	
	private final JwtEncoder jwtEncoder;

	public JwtService(JwtEncoder jwtEncoder)
	{
		this.jwtEncoder = jwtEncoder;
	}
	
    public String generateToken(UserDetails userDetails) {
        Instant now = Instant.now();
        
        JwtClaimsSet claims = JwtClaimsSet.builder()
        		.issuer("self")
        		.issuedAt(now)
        		.expiresAt(now.plus(1, ChronoUnit.DAYS))
        		.subject(userDetails.getUsername())
        		.build();
        
        JwtEncoderParameters jwtEncoderParameters = JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),
        		claims
        		);
        
        return this.jwtEncoder.encode(jwtEncoderParameters).getTokenValue();
    }

}