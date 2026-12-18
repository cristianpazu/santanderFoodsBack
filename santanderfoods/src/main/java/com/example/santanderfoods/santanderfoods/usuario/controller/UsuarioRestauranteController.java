package com.example.santanderfoods.santanderfoods.usuario.controller;

import com.example.santanderfoods.santanderfoods.usuario.entidades.dto.AsignarRolUsuarioRequestDTO;
import com.example.santanderfoods.santanderfoods.usuario.entidades.dto.CrearUsuarioRestauranteRequestDTO;
import com.example.santanderfoods.santanderfoods.usuario.entidades.dto.RolDTO;
import com.example.santanderfoods.santanderfoods.usuario.entidades.dto.UsuarioRestauranteDTO;
import com.example.santanderfoods.santanderfoods.usuario.service.UsuarioRestauranteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioRestauranteController {

    private final UsuarioRestauranteService usuarioRestauranteService;

    @GetMapping
    public ResponseEntity<List<UsuarioRestauranteDTO>> listarUsuarios() {
        return ResponseEntity.ok(usuarioRestauranteService.listarUsuariosDelRestaurante());
    }

    @GetMapping("/roles-asignables")
    public ResponseEntity<List<RolDTO>> listarRolesAsignables() {
        return ResponseEntity.ok(usuarioRestauranteService.listarRolesAsignables());
    }

    @PostMapping
    public ResponseEntity<UsuarioRestauranteDTO> crearUsuario(
            @RequestBody CrearUsuarioRestauranteRequestDTO request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(usuarioRestauranteService.crearUsuario(request));
    }

    @PatchMapping("/{idUsuario}/rol")
    public ResponseEntity<UsuarioRestauranteDTO> asignarRol(
            @PathVariable Integer idUsuario,
            @RequestBody AsignarRolUsuarioRequestDTO request
    ) {
        return ResponseEntity.ok(usuarioRestauranteService.asignarRol(idUsuario, request.getIdRol()));
    }
}
