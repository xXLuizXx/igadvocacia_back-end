package io.github.luizfernandofonseca.igadvocacia.repository;

import io.github.luizfernandofonseca.igadvocacia.entities.Processes;
import io.github.luizfernandofonseca.igadvocacia.repository.projection.process.ProcessProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessRepository extends JpaRepository<Processes, Long> {
    Boolean existsByNumberProcess(String numberProcess);

    Page<ProcessProjection> findByUserAdvocate_IdUser(Long idAdvocate, Pageable pageable);
}
