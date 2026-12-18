package com.example.santanderfoods.santanderfoods.usuario.entidades.dto;

import lombok.Data;

import java.util.List;

@Data
public class ActualizarPermisosRolRequestDTO {
    private List<Integer> permisosIds;
}
