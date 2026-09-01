package io.github.luizfernandofonseca.igadvocacia.services.internal;

import io.github.luizfernandofonseca.igadvocacia.entities.Users;
import io.github.luizfernandofonseca.igadvocacia.exeption.EntityNotFoundException;
import io.github.luizfernandofonseca.igadvocacia.exeption.InvalidPasswordException;
import io.github.luizfernandofonseca.igadvocacia.exeption.UserUniqueViolationExeption;
import io.github.luizfernandofonseca.igadvocacia.repositories.UserRespository;
import io.github.luizfernandofonseca.igadvocacia.services.UserServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@RequiredArgsConstructor
@Service
class UserService implements UserServiceInterface {

    private final UserRespository userRespository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public Users saveUser(Users user) {
        try {
            user.setPasswordUser(passwordEncoder.encode(user.getPasswordUser()));
            return userRespository.save(user);
        }catch (org.springframework.dao.DataIntegrityViolationException ex){
            throw new UserUniqueViolationExeption(String.format("O usuário %s já está cadastrado", user.getEmailUser()));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Users buscarId(Long id) {
        return userRespository.findById(id).orElseThrow(
                () -> new EntityNotFoundException(String.format("Usuário não encontrado."))
        );
    }

    @Override
    @Transactional
    public Users editarSenha(Long id, String passwordUser, String newPasswordUser, String confirmPasswordUser) {

        if(!newPasswordUser.equals(confirmPasswordUser)){
            throw new InvalidPasswordException("Nova senha não confere com a senha de confirmação, favor verificar.");
        }

        Users user = buscarId(id);

        if(!passwordEncoder.matches(passwordUser, user.getPasswordUser())){
            throw new InvalidPasswordException("Senha incorreta.");
        }

        user.setPasswordUser(passwordEncoder.encode(newPasswordUser));

        return user;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Users> buscarTodos() {
        return userRespository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Users getUserEmail(String email){
        return userRespository.findByEmailUser(email).orElseThrow(
                () -> new EntityNotFoundException(String.format("Usuário como o e-mail %s não encontrado.", email))
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Users.Role getRoleEmail(String email){
        return userRespository.findRoleByEmail(email);
    }
}
