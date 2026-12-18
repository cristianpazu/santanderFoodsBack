package com.example.santanderfoods.santanderfoods.usuario.controller;

import com.example.santanderfoods.santanderfoods.usuario.entidades.dto.ActualizarPermisosRolRequestDTO;
import com.example.santanderfoods.santanderfoods.usuario.entidades.dto.ModuloDTO;
import com.example.santanderfoods.santanderfoods.usuario.entidades.dto.PermisoDTO;
import com.example.santanderfoods.santanderfoods.usuario.entidades.dto.RestaurantePermisosDTO;
import com.example.santanderfoods.santanderfoods.usuario.entidades.dto.RolDTO;
import com.example.santanderfoods.santanderfoods.usuario.entidades.dto.RolPermisosDTO;
import com.example.santanderfoods.santanderfoods.usuario.service.PermisosService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/permisos")
@RequiredArgsConstructor
public class PermisosController {

    private final PermisosService permisosService;

    @GetMapping("/modulos")
    public ResponseEntity<List<ModuloDTO>> listarModulos() {
        return ResponseEntity.ok(permisosService.listarModulos());
    }

    @GetMapping("/modulos/{idModulo}/permisos")
    public ResponseEntity<List<PermisoDTO>> listarPermisosPorModulo(@PathVariable Integer idModulo) {
        return ResponseEntity.ok(permisosService.listarPermisosPorModulo(idModulo));
    }

    @GetMapping("/roles")
    public ResponseEntity<List<RolDTO>> listarRoles() {
        return ResponseEntity.ok(permisosService.listarRoles());
    }

    @GetMapping("/restaurantes")
    public ResponseEntity<List<RestaurantePermisosDTO>> listarRestaurantesConPermisos() {
        return ResponseEntity.ok(permisosService.listarRestaurantesConPermisos());
    }

    @GetMapping("/restaurantes/{idRestaurante}/permisos")
    public ResponseEntity<RestaurantePermisosDTO> listarPermisosDeRestaurante(
            @PathVariable Integer idRestaurante
    ) {
        return ResponseEntity.ok(permisosService.listarPermisosDeRestaurante(idRestaurante));
    }

    @PutMapping("/restaurantes/{idRestaurante}/permisos")
    public ResponseEntity<RestaurantePermisosDTO> reemplazarPermisosDeRestaurante(
            @PathVariable Integer idRestaurante,
            @RequestBody ActualizarPermisosRolRequestDTO request
    ) {
        return ResponseEntity.ok(permisosService.reemplazarPermisosDeRestaurante(
                idRestaurante, request.getPermisosIds()));
    }

    @GetMapping("/roles/{idRol}/permisos")
    public ResponseEntity<RolPermisosDTO> listarPermisosDeRol(@PathVariable Integer idRol) {
        return ResponseEntity.ok(permisosService.listarPermisosDeRol(idRol));
    }

    @PutMapping("/roles/{idRol}/permisos")
    public ResponseEntity<RolPermisosDTO> reemplazarPermisosDeRol(
            @PathVariable Integer idRol,
            @RequestBody ActualizarPermisosRolRequestDTO request
    ) {
        return ResponseEntity.ok(
                permisosService.reemplazarPermisosDeRol(idRol, request.getPermisosIds()));
    }

    @PostMapping("/roles/{idRol}/permisos/{idPermiso}")
    public ResponseEntity<RolPermisosDTO> asignarPermiso(
            @PathVariable Integer idRol,
            @PathVariable Integer idPermiso
    ) {
        return ResponseEntity.ok(permisosService.asignarPermiso(idRol, idPermiso));
    }

    @DeleteMapping("/roles/{idRol}/permisos/{idPermiso}")
    public ResponseEntity<RolPermisosDTO> quitarPermiso(
            @PathVariable Integer idRol,
            @PathVariable Integer idPermiso
    ) {
        return ResponseEntity.ok(permisosService.quitarPermiso(idRol, idPermiso));
    }
}
