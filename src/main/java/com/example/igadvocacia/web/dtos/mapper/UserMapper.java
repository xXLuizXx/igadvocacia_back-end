package com.example.igadvocacia.web.dtos.mapper;

import com.example.igadvocacia.entities.Users;
import com.example.igadvocacia.web.dtos.UserCreateDTO;
import com.example.igadvocacia.web.dtos.UserResponseDTO;
import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;

import java.util.List;
import java.util.stream.Collectors;

public class UserMapper {

    public static Users toUser(UserCreateDTO userCreateDTO){
        return new ModelMapper().map(userCreateDTO, Users.class);
    }

    public static UserResponseDTO toDTO(Users user){
        String role = user.getRole().name().substring("ROLE_".length());
        PropertyMap<Users, UserResponseDTO> props = new PropertyMap<Users, UserResponseDTO>() {
            @Override
            protected void configure() {
                map().setRole(role);
            }
        };
        ModelMapper mapper = new ModelMapper();
        mapper.addMappings(props);

        return mapper.map(user, UserResponseDTO.class);
    }

    public static List<UserResponseDTO> toList(List<Users> users){
        return users.stream().map(user -> toDTO(user)).collect(Collectors.toList());
    }

}
