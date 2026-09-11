package io.github.luizfernandofonseca.igadvocacia.repositories;

import io.github.luizfernandofonseca.igadvocacia.entities.Processes;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessRepository extends JpaRepository<Processes, Long> {
    Boolean existsByNumberProcess(String numberProcess);
}
