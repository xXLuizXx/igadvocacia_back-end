package io.github.luizfernandofonseca.igadvocacia.web.dtos.processe;

import io.github.luizfernandofonseca.igadvocacia.web.dtos.user.UserResponseDTO;

import java.util.List;

public record ProcessReponseDTO(
        String numberProcess,
        String customer,
        List<String> opposingParty,
        List<UserResponseDTO> userAdvocate,
        String vara,
        String description_process
) {
}
