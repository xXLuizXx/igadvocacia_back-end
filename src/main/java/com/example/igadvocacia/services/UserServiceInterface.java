package com.example.igadvocacia.services;

import com.example.igadvocacia.entities.Users;

import java.util.List;

public interface UserServiceInterface {

    Users saveUser(Users user);

    Users buscarId(Long id) ;

    Users editarSenha(Long id, String passwordUser, String newPasswordUser, String confirmPasswordUser);

    List<Users> buscarTodos();

    Users getUserEmail(String email);

    Users.Role getRoleEmail(String email);
}
