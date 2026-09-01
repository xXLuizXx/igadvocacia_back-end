package io.github.luizfernandofonseca.igadvocacia.jwt;

import io.github.luizfernandofonseca.igadvocacia.entities.Users;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;

public class JwtUserDetails extends User {

    private Users user;

    public JwtUserDetails(Users user) {
        super(user.getEmailUser(), user.getPasswordUser(), AuthorityUtils.createAuthorityList(user.getRole().name()));
        this.user = user;
    }

    public Long getId(){
        return this.user.getIdUser();
    }

    public String getRole(){
        return this.user.getRole().name();
    }
}
