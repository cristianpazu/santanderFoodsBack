package com.example.santanderfoods.santanderfoods.Autenticacion.entidades;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.repository.NoRepositoryBean;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {

    private String token;
    private Integer idUsuario;
    private String nombre;
    private String user;
    private String rol;
    private Integer restauranteId;

}
