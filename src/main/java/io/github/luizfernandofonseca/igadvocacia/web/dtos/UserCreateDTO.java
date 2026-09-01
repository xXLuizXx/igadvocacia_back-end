package io.github.luizfernandofonseca.igadvocacia.web.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

public record UserCreateDTO (
        @NotBlank(message = "É obrigatório inserir o primeiro nome!")
        String nameUser,
        @NotBlank(message = "É obrigatório inserir o segundo nome!")
        String sobrenomeUser,
        @NotBlank(message = "É obrigatório inserir um e-mail!")
        @Email(regexp = "^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}(\\.[a-z]{2,})?$", message = "Formato de e-mail inválido!")
        String emailUser,
        @NotBlank(message = "É obrigatório inserir uma senha!")
        @Size(min = 6, max = 8, message = "A senha deve conter no minimo 6 e máximo 8 caracteres!")
        String passwordUser,
        String avatarUser
    )
{ }
