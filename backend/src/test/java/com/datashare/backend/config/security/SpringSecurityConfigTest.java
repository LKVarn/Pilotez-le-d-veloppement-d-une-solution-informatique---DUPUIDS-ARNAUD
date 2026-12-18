
package com.datashare.backend.config.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.mock.web.MockHttpServletRequest;

class SpringSecurityConfigTest {

    private SpringSecurityConfig config;

    @BeforeEach
    void setUp() {
        config = new SpringSecurityConfig();
    }

    @Test
    void shouldCreatePasswordEncoder() {
        PasswordEncoder passwordEncoder = config.passwordEncoder();

        assertNotNull(passwordEncoder);
        assertInstanceOf(BCryptPasswordEncoder.class, passwordEncoder);

        String password = "password123";
        String encodedPassword = passwordEncoder.encode(password);

        assertNotEquals(password, encodedPassword);
        assertTrue(passwordEncoder.matches(password, encodedPassword));
    }

    @Test
    void shouldCreateJwtEncoder() {
        JwtEncoder jwtEncoder = config.jwtEncoder();

        assertNotNull(jwtEncoder);
        assertInstanceOf(
                org.springframework.security.oauth2.jwt.NimbusJwtEncoder.class,
                jwtEncoder
        );
    }

    @Test
    void shouldCreateJwtDecoder() {
        JwtDecoder jwtDecoder = config.jwtDecoder();

        assertNotNull(jwtDecoder);
        assertInstanceOf(
                org.springframework.security.oauth2.jwt.NimbusJwtDecoder.class,
                jwtDecoder
        );
    }

    @Test
    void shouldEncodeAndDecodeJwtToken() {
        JwtEncoder jwtEncoder = config.jwtEncoder();
        JwtDecoder jwtDecoder = config.jwtDecoder();

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject("testUser")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .build();

        JwtEncoderParameters parameters = JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                claims
        );

        String token = jwtEncoder.encode(parameters).getTokenValue();

        assertNotNull(token);
        assertFalse(token.isBlank());

        Jwt decodedJwt = jwtDecoder.decode(token);

        assertEquals("testUser", decodedJwt.getSubject());
        assertEquals(
                now.truncatedTo(ChronoUnit.SECONDS),
                decodedJwt.getIssuedAt()
        );

        assertEquals(
                now.plusSeconds(3600).truncatedTo(ChronoUnit.SECONDS),
                decodedJwt.getExpiresAt()
        );
    }

    @Test
    void shouldCreateAuthenticationManager() throws Exception {
        AuthenticationConfiguration authenticationConfiguration =
                mock(AuthenticationConfiguration.class);

        AuthenticationManager authenticationManager =
                mock(AuthenticationManager.class);

        when(authenticationConfiguration.getAuthenticationManager())
                .thenReturn(authenticationManager);

        AuthenticationManager result =
                config.authenticationManager(authenticationConfiguration);

        assertNotNull(result);
        assertSame(authenticationManager, result);

        verify(authenticationConfiguration, times(1))
                .getAuthenticationManager();
    }

    @Test
    void shouldCreateCorsConfigurationSource() {
        CorsConfigurationSource source =
                config.corsConfigurationSource();

        assertNotNull(source);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/users/login");

        CorsConfiguration corsConfiguration =
                source.getCorsConfiguration(request);

        assertNotNull(corsConfiguration);

        assertEquals(
                List.of("http://localhost:4200"),
                corsConfiguration.getAllowedOrigins()
        );

        assertEquals(
                List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"),
                corsConfiguration.getAllowedMethods()
        );

        assertEquals(
                List.of("Authorization", "Content-Type"),
                corsConfiguration.getAllowedHeaders()
        );

        assertEquals(
                List.of("Content-Disposition"),
                corsConfiguration.getExposedHeaders()
        );
    }
}