package com.example.santanderfoods.santanderfoods.usuario.entidades.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioRestauranteDTO {
    private Integer idUsuario;
    private String nombre;
    private String user;
    private boolean activo;
    private Integer idRestaurante;
    private Integer idRol;
    private String nombreRol;
}
