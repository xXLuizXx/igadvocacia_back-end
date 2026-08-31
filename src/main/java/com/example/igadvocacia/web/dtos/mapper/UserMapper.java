package com.example.igadvocacia.web.dtos.mapper;

import com.example.igadvocacia.entities.Users;
import com.example.igadvocacia.web.dtos.UserCreateDTO;
import com.example.igadvocacia.web.dtos.UserResponseDTO;

import java.util.List;

public class UserMapper {

    public static Users toUser(UserCreateDTO userCreateDTO){
        return Users.builder()
                .nameUser(userCreateDTO.nameUser())
                .sobrenomeUser(userCreateDTO.sobrenomeUser())
                .emailUser(userCreateDTO.emailUser())
                .passwordUser(userCreateDTO.passwordUser())
                .avatarUser(userCreateDTO.avatarUser())
                .build();
    }

    public static UserResponseDTO toDTO(Users user){
        String role = user.getRole().name().substring("ROLE_".length());
        return new UserResponseDTO(
                user.getIdUser(),
                role,
                user.getNameUser(),
                user.getSobrenomeUser(),
                user.getEmailUser(),
                user.getAvatarUser()
        );
    }

    public static List<UserResponseDTO> toList(List<Users> users){
        return users.stream().map(UserMapper::toDTO).toList();
    }

}
