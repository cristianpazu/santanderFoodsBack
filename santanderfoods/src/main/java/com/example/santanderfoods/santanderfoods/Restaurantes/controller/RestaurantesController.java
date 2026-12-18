package com.example.santanderfoods.santanderfoods.Restaurantes.controller;

import com.example.santanderfoods.santanderfoods.Restaurantes.entidades.dto.RestauranteCompletoResponseDTO;
import com.example.santanderfoods.santanderfoods.Restaurantes.entidades.dto.RestaurantesRequestDTO;
import com.example.santanderfoods.santanderfoods.Restaurantes.entidades.dto.RestaurantesResponseDTO;
import com.example.santanderfoods.santanderfoods.Restaurantes.service.RestaurateService;
import com.example.santanderfoods.santanderfoods.Restaurantes.entidades.Restaurantes;

import com.example.santanderfoods.santanderfoods.restaurantes.entidades.dto.RestautateInformacionResponseDTO;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin("*")
@RestController
@AllArgsConstructor
@RequestMapping("/restaurantes")
public class RestaurantesController {


    RestaurateService restaurateService;



    @PostMapping("/registrar/restaurantes")
    public ResponseEntity<RestaurantesResponseDTO> registrarRestaurantes(@RequestBody RestaurantesRequestDTO restaurantesRequestDTO){

        return ResponseEntity.ok(restaurateService.registrarRestaurantes(restaurantesRequestDTO));

    }

    @PutMapping("/actualizar/restaurantes")
    public ResponseEntity<RestaurantesResponseDTO> actualizarRestaurantes(@PathVariable Integer idRestaurante, @RequestBody RestaurantesRequestDTO restaurantesRequestDTO){

        return ResponseEntity.ok(restaurateService.actualizarRestaurantes(idRestaurante, restaurantesRequestDTO));

    }

    @PatchMapping("/{id}/inactivar")
    public ResponseEntity<RestaurantesResponseDTO> inactivarRestaurante(@PathVariable Integer id) {
        return ResponseEntity.ok(restaurateService.inactivarRestaurante(id));
    }

    @PatchMapping("/{id}/activar")
    public ResponseEntity<RestaurantesResponseDTO> activarRestaurante(@PathVariable Integer id) {
        return ResponseEntity.ok(restaurateService.activarRestaurante(id));
    }

    @GetMapping("/listar/restaurantes")
    public ResponseEntity<List<RestaurantesResponseDTO>> listarRestaurantes(){

        return ResponseEntity.ok(restaurateService.listarRestaurantes());

    }


    @GetMapping("/consultar/restaurantes/{id}")
    public ResponseEntity<RestauranteCompletoResponseDTO> listarRestaurantesId(@PathVariable("id") Integer id){

        return ResponseEntity.ok(restaurateService.traerRestauratesId(id));

    }

    @GetMapping("/consultar/restaurantesInformacion/{id}")
    public ResponseEntity<RestautateInformacionResponseDTO> consultarInformacionRestaurante(@PathVariable("id") Integer id){

        return ResponseEntity.ok(restaurateService.consultarInformacionRestaurante(id));

    }


}
