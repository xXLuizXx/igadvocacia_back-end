package com.example.igadvocacia.web.controllers;

import com.example.igadvocacia.entities.Users;
import com.example.igadvocacia.services.UserServiceInterface;
import com.example.igadvocacia.web.dtos.UserCreateDTO;
import com.example.igadvocacia.web.dtos.UserPasswordDTO;
import com.example.igadvocacia.web.dtos.UserResponseDTO;
import com.example.igadvocacia.web.dtos.mapper.UserMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("api/v1/users")
public class UserController {

    private final UserServiceInterface userService;

    @PostMapping("/create-acount")
    public ResponseEntity<UserResponseDTO> create(@Valid @RequestBody UserCreateDTO userCreateDTO){
        Users criarUsuario = userService.saveUser(UserMapper.toUser(userCreateDTO));

        return ResponseEntity.status(HttpStatus.CREATED).body(UserMapper.toDTO(criarUsuario));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getById(@PathVariable Long id){
        Users buscarUsuario= userService.buscarId(id);

        return ResponseEntity.ok().body(UserMapper.toDTO(buscarUsuario));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Void> updatePassword(@PathVariable Long id, @Valid @RequestBody UserPasswordDTO dto){
        log.info("Iniciando processo de alteração senha para o usuário de id {}", id);
        Users userUpdadePassword= userService.editarSenha(id, dto.getPasswordUser(), dto.getNewPasswordUser(), dto.getConfirmPasswordUser());

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/all-user")
    public ResponseEntity<List<UserResponseDTO>> getAll(){
        log.info("Iniciando busca de usuários");
        List<Users> users = userService.buscarTodos();

        return ResponseEntity.ok(UserMapper.toList(users));
    }
}
