package io.github.luizfernandofonseca.igadvocacia.services;

import io.github.luizfernandofonseca.igadvocacia.jwt.JwtToken;
import org.springframework.security.core.userdetails.UserDetails;

public interface UserDetailsServiceImplInterface {

    UserDetails loadUserByUsername(String email);

    JwtToken getTokenAuthenticated(String email);
}
