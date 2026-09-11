package io.github.luizfernandofonseca.igadvocacia.web.controllers;

import io.github.luizfernandofonseca.igadvocacia.jwt.JwtToken;
import io.github.luizfernandofonseca.igadvocacia.services.UserDetailsServiceImplInterface;
import io.github.luizfernandofonseca.igadvocacia.web.dtos.user.UserLoginDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/api/v1")
public class AuthenticatedController {

    private final UserDetailsServiceImplInterface userDetailsService;
    private final AuthenticationManager authenticationManager;

    @PostMapping("/auth")
    public ResponseEntity<?> authentication (@RequestBody @Valid UserLoginDTO userLoginDto, HttpServletRequest request){
        log.info("Autenticação solicitada para o usuário {}", userLoginDto.emailUser());
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Credenciais invalidas");

        try{
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(userLoginDto.emailUser(), userLoginDto.passwordUser());
            authenticationManager.authenticate(authenticationToken);

            JwtToken token = userDetailsService.getTokenAuthenticated(userLoginDto.emailUser());

            return ResponseEntity.ok(token);
        }catch (AuthenticationException ex){
            log.warn("Bad Credentials from user '{}'", userLoginDto.emailUser());
        }

        problem.setInstance(URI.create(request.getRequestURI()));

        return ResponseEntity.of(problem).build();
    }
}
