package com.example.projecthub.security;

import com.example.projecthub.user.domain.User;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    HttpServletRequest request;

    @Mock
    HttpServletResponse response;

    @Mock
    FilterChain filterChain;

    @InjectMocks
    private JwtAuthFilter jwtAuthFilter;

    @AfterEach
    void securityContextCleanup() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("should return 401 when Authorization header contains only 'Bearer ' with no token")
    void shouldReturn401_whenAuthorizationHeaderIsEmptyBearer() throws ServletException, IOException {
        when(request.getHeader("Authorization")).thenReturn("Bearer ");
        when(jwtService.getUsername("")).thenThrow(new RuntimeException("Token is empty"));

        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        verify(response).sendError(eq(HttpServletResponse.SC_UNAUTHORIZED), anyString());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    @DisplayName("should return 401 when token is expired exactly at request time")
    void shouldReturn401_whenTokenJustExpired() throws ServletException, IOException {
        User user = new User("user@example.com", "123456789", "FirstName", "LastName", "DisplayName");

        when(request.getHeader("Authorization")).thenReturn("Bearer <expired>");
        when(jwtService.getUsername("<expired>")).thenThrow(new ExpiredJwtException(null, null, "Token expired"));

        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        verify(response).sendError(eq(HttpServletResponse.SC_UNAUTHORIZED), anyString());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain, never()).doFilter(request, response);
    }

    @Test
    @DisplayName("should set authentication for any valid token of an existing user")
    void shouldSetAuthentication_forValidTokenExistingUser() throws ServletException, IOException {
        User user = new User("user@example.com", "123456789", "FirstName", "LastName", "DisplayName");

        when(request.getHeader("Authorization")).thenReturn("Bearer <token>");
        when(jwtService.getUsername("<token>")).thenReturn("user@example.com");
        when(userDetailsService.loadUserByUsername("user@example.com")).thenReturn(
                new org.springframework.security.core.userdetails.User(
                        "user@example.com",
                        "123456789",
                        List.of()
                )
        );

        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(user.getEmail(), SecurityContextHolder.getContext().getAuthentication().getName());
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    @DisplayName("should pass request through filter chain when Authorization header is missing")
    void shouldPassFilterChain_whenAuthorizationHeaderMissing() throws ServletException, IOException {
        User user = new User("user@example.com", "123456789", "FirstName", "LastName", "DisplayName");

        when(request.getHeader("Authorization")).thenReturn("");

        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    @DisplayName("should return 401 when token is valid but username does not exist")
    void shouldReturn401_whenUsernameNotFound() throws ServletException, IOException {
        User user = new User("user@example.com", "123456789", "FirstName", "LastName", "DisplayName");

        when(request.getHeader("Authorization")).thenReturn("Bearer <token>");
        when(jwtService.getUsername("<token>")).thenReturn("user@example.com");
        when(userDetailsService.loadUserByUsername("user@example.com")).thenThrow(new UsernameNotFoundException("No such user"));

        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(response).sendError(eq(HttpServletResponse.SC_UNAUTHORIZED), anyString());
        verify(filterChain, times(0)).doFilter(request, response);
    }

    @Test
    @DisplayName("should return 401 when Authorization header contains extra text after valid token")
    void shouldReturn401_whenAuthorizationHeaderContainsExtraText() throws ServletException, IOException {
        User user = new User("user@example.com", "123456789", "FirstName", "LastName", "DisplayName");

        when(request.getHeader("Authorization")).thenReturn("Bearer <valid token> extra_stuff");
        when(jwtService.getUsername("<valid token> extra_stuff")).thenThrow(new RuntimeException("Token is not valid"));

        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(response).sendError(eq(HttpServletResponse.SC_UNAUTHORIZED), anyString());
        verify(filterChain, times(0)).doFilter(request, response);
    }
}