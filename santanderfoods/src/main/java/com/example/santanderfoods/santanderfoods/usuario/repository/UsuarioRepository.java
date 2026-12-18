package com.example.santanderfoods.santanderfoods.usuario.repository;

import com.example.santanderfoods.santanderfoods.usuario.entidades.Usuario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface UsuarioRepository  extends JpaRepository<Usuario, Integer> {

    @EntityGraph(attributePaths = {"restaurante", "rol"})
    Optional<Usuario> findByUser(String user);

    boolean existsByUser(String user);

    List<Usuario> findByRestaurante_IdRestaurante(Integer idRestaurante);
}
