package io.github.luizfernandofonseca.igadvocacia.services.internal;

import io.github.luizfernandofonseca.igadvocacia.entities.Processes;
import io.github.luizfernandofonseca.igadvocacia.entities.Users;
import io.github.luizfernandofonseca.igadvocacia.exeption.EntityNotFoundException;
import io.github.luizfernandofonseca.igadvocacia.exeption.NumberProcesseUniqueViolateException;
import io.github.luizfernandofonseca.igadvocacia.repository.ProcessRepository;
import io.github.luizfernandofonseca.igadvocacia.repository.UserRespository;
import io.github.luizfernandofonseca.igadvocacia.repository.projection.process.ProcessProjection;
import io.github.luizfernandofonseca.igadvocacia.services.ProcessServiceInterface;
import io.github.luizfernandofonseca.igadvocacia.web.dtos.processe.ProcessCreateDTO;
import io.github.luizfernandofonseca.igadvocacia.web.dtos.processe.mapper.ProcessMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Service
public class ProcessService implements ProcessServiceInterface {

    private final ProcessRepository processRepository;
    private final UserRespository userRespository;

    @Transactional
    public Processes saveProcess(ProcessCreateDTO processeCreateDTO){
        Processes processes = ProcessMapper.toProcess(processeCreateDTO);
        processes.setUserAdvocate(getAdvocatesById(processeCreateDTO.userAdvocateIds()));

        if(processRepository.existsByNumberProcess(processes.getNumberProcess())){
            throw new NumberProcesseUniqueViolateException(String.format("Processo de número '%s' já cadastrado. Favor verificar!",processes.getNumberProcess()));
        }

        return processRepository.save(processes);
    }

    public List<Users> getAdvocatesById(List<Long> idsUsers){
        List<Long> idsDistintos = idsUsers.stream().distinct().toList();
        List<Users> usersEncontrados = userRespository.findAllById(idsDistintos);

        if(usersEncontrados.size() != idsDistintos.size()){
            throw new EntityNotFoundException("A quantidade de advogados encontrados não condiz com a quantidade de advogados selecionados");
        }

        return usersEncontrados;
    }

    public Page<ProcessProjection> getAllProcessForAdvocate(Long advocateId, Pageable pageable){
        log.info("Id recebido: {}", advocateId);
        var advocateExist = userRespository.findById(advocateId);

        log.info("Advogado encontrado: {}", advocateExist);
        Page<ProcessProjection> processesForAdvocate;

        if(advocateExist.isPresent()){
            processesForAdvocate = processRepository.findByUserAdvocate_IdUser(advocateId, pageable);
        }else{
            throw new EntityNotFoundException("Advogado inexistente");
        }

        return processesForAdvocate;
    }
}
