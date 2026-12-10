package io.github.luizfernandofonseca.igadvocacia.web.controllers;

import io.github.luizfernandofonseca.igadvocacia.entities.Processes;
import io.github.luizfernandofonseca.igadvocacia.repository.projection.process.ProcessProjection;
import io.github.luizfernandofonseca.igadvocacia.services.ProcessServiceInterface;
import io.github.luizfernandofonseca.igadvocacia.web.dtos.processe.ProcessCreateDTO;
import io.github.luizfernandofonseca.igadvocacia.web.dtos.processe.ProcessReponseDTO;
import io.github.luizfernandofonseca.igadvocacia.web.dtos.processe.mapper.ProcessMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/processes")
public class ProcessController {
    private final ProcessServiceInterface processeService;

    @PostMapping("/create-processe")
    @PreAuthorize("hasAnyRole('ADV', 'SEC')")
    public ResponseEntity<ProcessReponseDTO> createProcesse(@RequestBody @Valid ProcessCreateDTO processeCreateDTO){
        Processes processe = processeService.saveProcess(processeCreateDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(ProcessMapper.toDTO(processe));
    }

    @GetMapping("/get-all-process/{advocateId}")
    @PreAuthorize("hasAnyRole('ADV', 'SEC')")
    public ResponseEntity<Page<ProcessProjection>> getAllProcess(@PathVariable Long advocateId, Pageable pageable){
        Page<ProcessProjection> processes = processeService.getAllProcessForAdvocate(advocateId, pageable);

        return ResponseEntity.ok(processes);
    }
}
