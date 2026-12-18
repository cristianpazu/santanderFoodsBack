package com.example.santanderfoods.santanderfoods.usuario.entidades.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantePermisosDTO {
    private Integer idRestaurante;
    private String nombreRestaurante;
    private Integer idAdministrador;
    private String nombreAdministrador;
    private String usernameAdministrador;
    private String rol;
    private List<PermisoDTO> permisos;
}
