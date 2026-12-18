package com.example.santanderfoods.santanderfoods.Restaurantes.entidades.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegistroRestauranteResponseDTO {
    private Integer idRestaurante;
    private String nombreRestaurante;
    private Integer idAdministrador;
    private String nombreAdministrador;
    private String username;
    private String rol;
}
