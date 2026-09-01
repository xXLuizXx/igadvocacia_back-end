package io.github.luizfernandofonseca.igadvocacia.jwt;

import io.github.luizfernandofonseca.igadvocacia.services.UserDetailsServiceImplInterface;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
@Slf4j
public class JwtAuthorizationFilter extends OncePerRequestFilter {

    private final UserDetailsServiceImplInterface userDetailsService;
    private final JwtUtils jwtUtils;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        final String token = request.getHeader(JwtUtils.JWT_AUTHORIZATION);

        if((token == null) || !(token.startsWith(JwtUtils.JWT_BEARER))){
            log.info("Jwt token está nulo, vazio ou iniciado com BEARER");
            filterChain.doFilter(request, response);

            return;
        }

        if(!jwtUtils.tokenIsValid(token)){
            log.warn("Jwt token está invalido ou expirado");
            filterChain.doFilter(request, response);

            return;
        }

        String userEmail = jwtUtils.getUserFromToken(token);

        toAuthenticated(request, userEmail);

        filterChain.doFilter(request, response);
    }

    private void toAuthenticated(HttpServletRequest request, String userEmail) {
       UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);

        UsernamePasswordAuthenticationToken authenticationToken = UsernamePasswordAuthenticationToken.authenticated(userDetails, null, userDetails.getAuthorities());

        authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
    }
}
