package com.example.santanderfoods.santanderfoods.usuario.repository;

import com.example.santanderfoods.santanderfoods.usuario.entidades.RolPermiso;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RolPermisoRepository extends JpaRepository<RolPermiso, Integer> {
    @EntityGraph(attributePaths = "permiso")
    List<RolPermiso> findByRolIdRol(Integer idRol);

    Optional<RolPermiso> findByRol_IdRolAndPermiso_IdPermiso(Integer idRol, Integer idPermiso);

    long deleteByRol_IdRolAndPermiso_IdPermiso(Integer idRol, Integer idPermiso);
}
