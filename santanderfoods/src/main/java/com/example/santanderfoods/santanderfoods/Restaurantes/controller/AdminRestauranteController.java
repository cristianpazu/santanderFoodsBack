package com.example.santanderfoods.santanderfoods.Restaurantes.controller;

import com.example.santanderfoods.santanderfoods.Restaurantes.entidades.dto.RegistroRestauranteRequestDTO;
import com.example.santanderfoods.santanderfoods.Restaurantes.entidades.dto.RegistroRestauranteResponseDTO;
import com.example.santanderfoods.santanderfoods.Restaurantes.entidades.dto.RestaurantesResponseDTO;
import com.example.santanderfoods.santanderfoods.Restaurantes.service.AdminRestauranteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/restaurantes")
public class AdminRestauranteController {

    private final AdminRestauranteService adminRestauranteService;

    @GetMapping
    public ResponseEntity<List<RestaurantesResponseDTO>> listarRestaurantes() {
        return ResponseEntity.ok(adminRestauranteService.listarRestaurantesParaAdministracion());
    }

    @PostMapping("/registrar")
    public ResponseEntity<RegistroRestauranteResponseDTO> registrarRestaurante(
            @RequestBody RegistroRestauranteRequestDTO request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminRestauranteService.registrarRestauranteConAdministrador(request));
    }
}
