package io.github.luizfernandofonseca.igadvocacia.web.dtos.user;

public record UserResponseDTO (
        Long idUser,
        String role,
        String nameUser,
        String sobrenomeUser,
        String emailUser,
        String avatarUser
){
}
