package com.example.santanderfoods.santanderfoods.Restaurantes.entidades.dto;

import lombok.Data;

@Data
public class RegistroRestauranteRequestDTO {
    private String nombreRestaurante;
    private String direccion;
    private String descripcion;
    private String telefono;
    private String nombreAdministrador;
    private String username;
    private String password;
}
