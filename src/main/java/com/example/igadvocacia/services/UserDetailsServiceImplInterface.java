package com.example.igadvocacia.services;

import com.example.igadvocacia.jwt.JwtToken;
import org.springframework.security.core.userdetails.UserDetails;

public interface UserDetailsServiceImplInterface {

    UserDetails loadUserByUsername(String email);

    JwtToken getTokenAuthenticated(String email);
}
