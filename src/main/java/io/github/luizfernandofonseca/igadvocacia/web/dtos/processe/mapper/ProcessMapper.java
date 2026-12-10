package io.github.luizfernandofonseca.igadvocacia.web.dtos.processe.mapper;

import io.github.luizfernandofonseca.igadvocacia.entities.Processes;
import io.github.luizfernandofonseca.igadvocacia.web.dtos.processe.ProcessCreateDTO;
import io.github.luizfernandofonseca.igadvocacia.web.dtos.processe.ProcessReponseDTO;
import io.github.luizfernandofonseca.igadvocacia.web.dtos.user.mapper.UserMapper;


import java.util.List;

public class ProcessMapper {
    public static Processes toProcess (ProcessCreateDTO processCreateDTO){
        return Processes.builder()
                .numberProcess(processCreateDTO.numberProcess())
                .customer(processCreateDTO.customer())
                .opposingParty(processCreateDTO.opposingParty())
                .vara(processCreateDTO.vara())
                .description_process(processCreateDTO.description_process())
                .build();
    }

    public static ProcessReponseDTO toDTO(Processes processes){
        return new ProcessReponseDTO(
                processes.getNumberProcess(),
                processes.getCustomer(),
                processes.getOpposingParty(),
                UserMapper.toList(processes.getUserAdvocate()),
                processes.getVara(),
                processes.getDescription_process()
        );
    }

    public static List<ProcessReponseDTO> toList(List<Processes> processes){
        return processes.stream().map(ProcessMapper::toDTO).toList();
    }
}
