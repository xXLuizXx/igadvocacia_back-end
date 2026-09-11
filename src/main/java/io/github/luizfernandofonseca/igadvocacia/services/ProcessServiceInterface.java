package io.github.luizfernandofonseca.igadvocacia.services;

import io.github.luizfernandofonseca.igadvocacia.entities.Processes;
import io.github.luizfernandofonseca.igadvocacia.web.dtos.processe.ProcessCreateDTO;

public interface ProcessServiceInterface {
    Processes saveProcess(ProcessCreateDTO processCreateDTO);
}
