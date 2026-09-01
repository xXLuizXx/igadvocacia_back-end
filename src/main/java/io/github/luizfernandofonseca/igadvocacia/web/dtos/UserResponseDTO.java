package io.github.luizfernandofonseca.igadvocacia.web.dtos;

import lombok.*;

public record UserResponseDTO (
        Long idUser,
        String role,
        String nameUser,
        String sobrenomeUser,
        String emailUser,
        String avatarUser
){
}
