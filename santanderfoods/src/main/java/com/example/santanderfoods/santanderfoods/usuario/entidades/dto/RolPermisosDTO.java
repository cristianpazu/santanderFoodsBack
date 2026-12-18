package com.example.santanderfoods.santanderfoods.usuario.entidades.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolPermisosDTO {
    private Integer idRol;
    private String nombreRol;
    private List<PermisoDTO> permisos;
}
