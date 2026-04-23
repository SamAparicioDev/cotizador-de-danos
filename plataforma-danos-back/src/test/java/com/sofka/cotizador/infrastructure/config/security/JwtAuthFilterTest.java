package com.sofka.cotizador.infrastructure.config.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para JwtAuthFilter.
 * Cubre CRITERIO-3.1, CRITERIO-3.3, CRITERIO-3.5 (HU-03).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("JwtAuthFilter")
class JwtAuthFilterTest {

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private JwtAuthFilter jwtAuthFilter;

    @Mock
    private FilterChain filterChain;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
    }

    // -------------------------------------------------------------------------
    // CRITERIO-3.1: request sin Authorization header continua sin autenticacion
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("doFilter: sin header Authorization continua la cadena sin autenticacion")
    void doFilter_sinHeader_continuaSinAuth() throws Exception {
        // GIVEN
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        // WHEN
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // THEN
        verify(filterChain).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verifyNoInteractions(jwtService);
    }

    // -------------------------------------------------------------------------
    // CRITERIO-3.1: JWT valido setea Authentication en SecurityContext
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("doFilter: token valido setea Authentication en SecurityContext")
    void doFilter_tokenValido_setAuthEnContext() throws Exception {
        // GIVEN
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token-valido");
        MockHttpServletResponse response = new MockHttpServletResponse();

        Claims claimsMock = mockClaims(UUID.randomUUID().toString(), "EJECUTIVO_CUENTA");
        when(jwtService.validateAndExtract("token-valido")).thenReturn(claimsMock);

        // WHEN
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // THEN
        verify(filterChain).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getAuthorities())
                .anyMatch(a -> a.getAuthority().equals("ROLE_EJECUTIVO_CUENTA"));
    }

    // -------------------------------------------------------------------------
    // CRITERIO-2.2 / CRITERIO-3.3: JWT expirado retorna HTTP 401
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("doFilter: token expirado retorna 401")
    void doFilter_tokenExpirado_retorna401() throws Exception {
        // GIVEN
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token-expirado");
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtService.validateAndExtract("token-expirado"))
                .thenThrow(new ExpiredJwtException(null, null, "Token expirado"));

        // WHEN
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // THEN
        assertThat(response.getStatus()).isEqualTo(HttpServletResponse.SC_UNAUTHORIZED);
        verify(filterChain, never()).doFilter(any(), any());
    }

    // -------------------------------------------------------------------------
    // CRITERIO-3.5: JWT sin claim role retorna 403
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("doFilter: JWT sin claim role retorna 403")
    void doFilter_sinClaimRole_retorna403() throws Exception {
        // GIVEN
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token-sin-role");
        MockHttpServletResponse response = new MockHttpServletResponse();

        Claims claimsSinRole = mockClaims(UUID.randomUUID().toString(), null);
        when(jwtService.validateAndExtract("token-sin-role")).thenReturn(claimsSinRole);

        // WHEN
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // THEN
        assertThat(response.getStatus()).isEqualTo(HttpServletResponse.SC_FORBIDDEN);
        verify(filterChain, never()).doFilter(any(), any());
    }

    // -------------------------------------------------------------------------
    // CRITERIO-2.3 / CRITERIO-3.3: JWT con firma invalida retorna 401
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("doFilter: firma JWT invalida retorna 401")
    void doFilter_firmaInvalida_retorna401() throws Exception {
        // GIVEN
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token-firma-invalida");
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtService.validateAndExtract("token-firma-invalida"))
                .thenThrow(new JwtException("Firma invalida"));

        // WHEN
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // THEN
        assertThat(response.getStatus()).isEqualTo(HttpServletResponse.SC_UNAUTHORIZED);
        verify(filterChain, never()).doFilter(any(), any());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private Claims mockClaims(String subject, String role) {
        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn(subject);
        when(claims.get("role", String.class)).thenReturn(role);
        return claims;
    }
}
