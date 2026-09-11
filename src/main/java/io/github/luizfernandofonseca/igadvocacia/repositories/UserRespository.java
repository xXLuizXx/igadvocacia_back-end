package io.github.luizfernandofonseca.igadvocacia.repositories;

import io.github.luizfernandofonseca.igadvocacia.entities.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRespository extends JpaRepository<Users, Long> {

    Optional<Users> findByEmailUser(String emailUser);

    @Query("SELECT u.role FROM Users u WHERE u.emailUser = :emailUser")
    Users.Role findRoleByEmail(@Param("emailUser") String email);

}
