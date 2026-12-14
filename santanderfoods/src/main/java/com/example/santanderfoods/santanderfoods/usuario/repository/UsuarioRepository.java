package com.example.santanderfoods.santanderfoods.usuario.repository;

import com.example.santanderfoods.santanderfoods.usuario.entidades.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository  extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByUser(String user);

    boolean existsByUser(String user);
}
