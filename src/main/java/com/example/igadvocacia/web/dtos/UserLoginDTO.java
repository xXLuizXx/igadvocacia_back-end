package com.example.igadvocacia.web.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class UserLoginDTO {
    @NotBlank(message = "É obrigatório inserir um e-mail!")
    @Email(regexp = "^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}(\\.[a-z]{2,})?$", message = "Formato de e-mail inválido!")
    private String emailUser;
    @NotBlank(message = "É obrigatório inserir uma senha!")
    @Size(min = 6, max = 8, message = "A senha deve conter no minimo 6 e máximo 8 caracteres!")
    private String passwordUser;
}
