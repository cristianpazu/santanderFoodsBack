package com.example.santanderfoods.santanderfoods.Restaurantes.service;

import com.example.santanderfoods.santanderfoods.Restaurantes.entidades.Restaurantes;
import com.example.santanderfoods.santanderfoods.Restaurantes.entidades.dto.RegistroRestauranteRequestDTO;
import com.example.santanderfoods.santanderfoods.Restaurantes.entidades.dto.RegistroRestauranteResponseDTO;
import com.example.santanderfoods.santanderfoods.Restaurantes.entidades.dto.RestaurantesResponseDTO;
import com.example.santanderfoods.santanderfoods.Restaurantes.repositorty.RestauranteRepository;
import com.example.santanderfoods.santanderfoods.usuario.entidades.Rol;
import com.example.santanderfoods.santanderfoods.usuario.entidades.Usuario;
import com.example.santanderfoods.santanderfoods.usuario.repository.RolRepository;
import com.example.santanderfoods.santanderfoods.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminRestauranteService {

    private static final String ROL_ADMIN_RESTAURANTE = "ADMIN_RESTAURANTE";

    private final RestauranteRepository restauranteRepository;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<RestaurantesResponseDTO> listarRestaurantesParaAdministracion() {
        return restauranteRepository.listarTodosParaAdministracion();
    }

    @Transactional
    public RegistroRestauranteResponseDTO registrarRestauranteConAdministrador(
            RegistroRestauranteRequestDTO request
    ) {
        validar(request);
        String username = request.getUsername().trim();

        if (usuarioRepository.existsByUser(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El username ya está registrado");
        }

        Rol rolAdminRestaurante = rolRepository.findByNombre(ROL_ADMIN_RESTAURANTE)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "No está configurado el rol ADMIN_RESTAURANTE"));

        Restaurantes restaurante = new Restaurantes();
        restaurante.setNombre(request.getNombreRestaurante().trim());
        restaurante.setDireccion(request.getDireccion().trim());
        restaurante.setDescripcion(request.getDescripcion().trim());
        restaurante.setTelefono(request.getTelefono().trim());
        restaurante.setActivo(true);
        Restaurantes restauranteGuardado = restauranteRepository.save(restaurante);

        Usuario administrador = new Usuario();
        administrador.setNombre(request.getNombreAdministrador().trim());
        administrador.setUser(username);
        administrador.setPassword(passwordEncoder.encode(request.getPassword()));
        administrador.setActivo(true);
        administrador.setRestaurante(restauranteGuardado);
        administrador.setRol(rolAdminRestaurante);
        Usuario administradorGuardado = usuarioRepository.save(administrador);

        return new RegistroRestauranteResponseDTO(
                restauranteGuardado.getIdRestaurante(),
                restauranteGuardado.getNombre(),
                administradorGuardado.getIdUsuario(),
                administradorGuardado.getNombre(),
                administradorGuardado.getUser(),
                rolAdminRestaurante.getNombre()
        );
    }

    private void validar(RegistroRestauranteRequestDTO request) {
        if (request == null
                || estaVacio(request.getNombreRestaurante())
                || estaVacio(request.getDireccion())
                || estaVacio(request.getDescripcion())
                || estaVacio(request.getTelefono())
                || estaVacio(request.getNombreAdministrador())
                || estaVacio(request.getUsername())
                || estaVacio(request.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Completa los datos del restaurante y de su administrador");
        }
    }

    private boolean estaVacio(String valor) {
        return valor == null || valor.isBlank();
    }
}
