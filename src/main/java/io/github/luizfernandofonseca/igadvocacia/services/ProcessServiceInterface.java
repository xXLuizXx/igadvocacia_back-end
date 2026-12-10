package io.github.luizfernandofonseca.igadvocacia.services;

import io.github.luizfernandofonseca.igadvocacia.entities.Processes;
import io.github.luizfernandofonseca.igadvocacia.repository.projection.process.ProcessProjection;
import io.github.luizfernandofonseca.igadvocacia.web.dtos.processe.ProcessCreateDTO;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProcessServiceInterface {
    Processes saveProcess(ProcessCreateDTO processCreateDTO);

    Page<ProcessProjection> getAllProcessForAdvocate(@Valid Long advocateId, Pageable pageable);
}
