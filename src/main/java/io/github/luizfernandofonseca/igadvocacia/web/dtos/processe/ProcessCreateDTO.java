package io.github.luizfernandofonseca.igadvocacia.web.dtos.processe;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ProcessCreateDTO(
        @NotNull
        @Size(min = 20, max = 20)
        String numberProcess,
        String customer,
        List<String> opposingParty,
        @NotNull
        List<Long> userAdvocateIds,
        String vara,
        String description_process
) {
}
