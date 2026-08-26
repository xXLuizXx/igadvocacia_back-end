package com.example.igadvocacia.web.controllers;

import com.example.igadvocacia.jwt.JwtToken;
import com.example.igadvocacia.services.UserDetailsServiceImplInterface;
import com.example.igadvocacia.web.dtos.UserLoginDTO;
import com.example.igadvocacia.web.exception.ErrorMessage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/api/v1")
public class AuthenticatedController {

    private final UserDetailsServiceImplInterface userDetailsService;
    private final AuthenticationManager authenticationManager;

    @PostMapping("/auth")
    public ResponseEntity<?> authentication (@RequestBody @Valid UserLoginDTO userLoginDto, HttpServletRequest request){
        log.info("Autenticação solicitada para o usuário {}", userLoginDto.getEmailUser());
        try{
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(userLoginDto.getEmailUser(), userLoginDto.getPasswordUser());
            authenticationManager.authenticate(authenticationToken);

            JwtToken token = userDetailsService.getTokenAuthenticated(userLoginDto.getEmailUser());

            return ResponseEntity.ok(token);
        }catch (AuthenticationException ex){
            log.warn("Bad Credentials from user '{}'", userLoginDto.getEmailUser());
        }
        return ResponseEntity.badRequest().body(new ErrorMessage(request, HttpStatus.BAD_REQUEST, "Credenciais invalidas"));
    }
}
