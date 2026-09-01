package io.github.luizfernandofonseca.igadvocacia.services.internal;

import io.github.luizfernandofonseca.igadvocacia.entities.Users;
import io.github.luizfernandofonseca.igadvocacia.jwt.JwtToken;
import io.github.luizfernandofonseca.igadvocacia.jwt.JwtUserDetails;
import io.github.luizfernandofonseca.igadvocacia.jwt.JwtUtils;
import io.github.luizfernandofonseca.igadvocacia.services.UserDetailsServiceImplInterface;
import io.github.luizfernandofonseca.igadvocacia.services.UserServiceInterface;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


@RequiredArgsConstructor
@Service
@Slf4j
class UserDetailsServiceImpl implements UserDetailsService, UserDetailsServiceImplInterface {

    private final UserServiceInterface userService;
    private final JwtUtils jwtUtils;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Users user = userService.getUserEmail(email);

        return new JwtUserDetails(user);
    }

    @Override
    public JwtToken getTokenAuthenticated(String email){
        log.info("Procurando Role para o usuário {}", email);
        Users.Role role = userService.getRoleEmail(email);

        log.info("Role encontrada {}", role);
        return jwtUtils.createToken(email, role.name().substring("ROLE_".length()));
    }
}
