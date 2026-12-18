
package com.datashare.backend.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    @Mock
    private JwtEncoder jwtEncoder;

    @InjectMocks
    private JwtService jwtService;

    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        userDetails = User.withUsername("testUser")
                .password("password123")
                .authorities("ROLE_USER")
                .build();
    }

    /**
     * Crée un mock Jwt configuré.
     */
    private Jwt mockJwt() {
        Jwt jwt = mock(Jwt.class);
        when(jwt.getTokenValue()).thenReturn("fake-jwt-token");
        return jwt;
    }

    /**
     * Configure le JwtEncoder avec un Jwt déjà créé.
     */
    private void mockEncoder() {
        Jwt jwt = mockJwt();

        when(jwtEncoder.encode(any(JwtEncoderParameters.class)))
                .thenReturn(jwt);
    }

    @Test
    void shouldGenerateToken() {
        mockEncoder();

        String token = jwtService.generateToken(userDetails);

        assertNotNull(token);
        assertEquals("fake-jwt-token", token);

        verify(jwtEncoder, times(1))
                .encode(any(JwtEncoderParameters.class));
    }

    @Test
    void shouldUseUsernameAsSubject() {
        mockEncoder();

        jwtService.generateToken(userDetails);

        ArgumentCaptor<JwtEncoderParameters> captor =
                ArgumentCaptor.forClass(JwtEncoderParameters.class);

        verify(jwtEncoder).encode(captor.capture());

        assertEquals(
                "testUser",
                captor.getValue().getClaims().getSubject()
        );
    }

    @Test
    void shouldUseSelfAsIssuer() {
        mockEncoder();

        jwtService.generateToken(userDetails);

        ArgumentCaptor<JwtEncoderParameters> captor =
                ArgumentCaptor.forClass(JwtEncoderParameters.class);

        verify(jwtEncoder).encode(captor.capture());

        assertEquals(
                "self",
                captor.getValue().getClaims().getClaimAsString("iss")
        );
    }

    @Test
    void shouldSetExpirationToOneDay() {
        mockEncoder();

        Instant before = Instant.now();

        jwtService.generateToken(userDetails);

        Instant after = Instant.now();

        ArgumentCaptor<JwtEncoderParameters> captor =
                ArgumentCaptor.forClass(JwtEncoderParameters.class);

        verify(jwtEncoder).encode(captor.capture());

        Instant issuedAt =
                captor.getValue().getClaims().getIssuedAt();

        Instant expiresAt =
                captor.getValue().getClaims().getExpiresAt();

        assertNotNull(issuedAt);
        assertNotNull(expiresAt);

        assertFalse(issuedAt.isBefore(before));
        assertFalse(issuedAt.isAfter(after));

        assertEquals(
                1,
                ChronoUnit.DAYS.between(issuedAt, expiresAt)
        );
    }

    @Test
    void shouldUseHS256Algorithm() {
        mockEncoder();

        jwtService.generateToken(userDetails);

        ArgumentCaptor<JwtEncoderParameters> captor =
                ArgumentCaptor.forClass(JwtEncoderParameters.class);

        verify(jwtEncoder).encode(captor.capture());

        assertEquals(
                MacAlgorithm.HS256,
                captor.getValue().getJwsHeader().getAlgorithm()
        );
    }
}
