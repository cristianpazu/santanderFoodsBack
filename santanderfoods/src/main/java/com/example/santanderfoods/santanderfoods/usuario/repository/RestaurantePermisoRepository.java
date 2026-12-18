package com.example.santanderfoods.santanderfoods.usuario.repository;

import com.example.santanderfoods.santanderfoods.usuario.entidades.RestaurantePermiso;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RestaurantePermisoRepository extends JpaRepository<RestaurantePermiso, Integer> {
    @EntityGraph(attributePaths = "permiso")
    List<RestaurantePermiso> findByRestaurante_IdRestaurante(Integer idRestaurante);

    void deleteByRestaurante_IdRestaurante(Integer idRestaurante);
}
