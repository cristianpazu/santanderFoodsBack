package com.example.santanderfoods.santanderfoods.usuario.entidades.dto;

import lombok.Data;

@Data
public class CrearUsuarioRestauranteRequestDTO {
    private String nombre;
    private String user;
    private String password;
    private Integer idRol;
}
