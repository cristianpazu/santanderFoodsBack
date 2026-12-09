package com.example.santanderfoods.santanderfoods.usuario.repository;

import com.example.santanderfoods.santanderfoods.usuario.entidades.Permiso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PermisoRepository extends JpaRepository<Permiso, Integer> {
    List<Permiso> findByModuloIdModulo(Integer idModulo);
    Optional<Permiso> findByNombre(String nombre);
}
