package com.example.santanderfoods.santanderfoods.usuario.service;

import com.example.santanderfoods.santanderfoods.Restaurantes.entidades.Restaurantes;
import com.example.santanderfoods.santanderfoods.usuario.entidades.Rol;
import com.example.santanderfoods.santanderfoods.usuario.entidades.Usuario;
import com.example.santanderfoods.santanderfoods.usuario.entidades.dto.CrearUsuarioRestauranteRequestDTO;
import com.example.santanderfoods.santanderfoods.usuario.entidades.dto.RolDTO;
import com.example.santanderfoods.santanderfoods.usuario.entidades.dto.UsuarioRestauranteDTO;
import com.example.santanderfoods.santanderfoods.usuario.repository.RolRepository;
import com.example.santanderfoods.santanderfoods.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UsuarioRestauranteService {

    private static final Set<String> ROLES_ASIGNABLES = Set.of("ADMIN_RESTAURANTE", "EMPLEADO");

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UsuarioRestauranteDTO> listarUsuariosDelRestaurante() {
        Usuario administrador = obtenerAdministradorRestauranteActual();
        Integer idRestaurante = administrador.getRestaurante().getIdRestaurante();

        return usuarioRepository.findByRestaurante_IdRestaurante(idRestaurante).stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RolDTO> listarRolesAsignables() {
        obtenerAdministradorRestauranteActual();
        return rolRepository.findAll().stream()
                .filter(rol -> ROLES_ASIGNABLES.contains(rol.getNombre()))
                .map(rol -> new RolDTO(rol.getIdRol(), rol.getNombre()))
                .toList();
    }

    @Transactional
    public UsuarioRestauranteDTO crearUsuario(CrearUsuarioRestauranteRequestDTO request) {
        Usuario administrador = obtenerAdministradorRestauranteActual();
        validarRequest(request);

        String username = request.getUser().trim();
        if (usuarioRepository.existsByUser(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El username ya está registrado");
        }

        Rol rol = buscarRolAsignable(request.getIdRol());
        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setNombre(request.getNombre().trim());
        nuevoUsuario.setUser(username);
        nuevoUsuario.setPassword(passwordEncoder.encode(request.getPassword()));
        nuevoUsuario.setActivo(true);
        nuevoUsuario.setRestaurante(administrador.getRestaurante());
        nuevoUsuario.setRol(rol);

        return toDTO(usuarioRepository.save(nuevoUsuario));
    }

    @Transactional
    public UsuarioRestauranteDTO asignarRol(Integer idUsuario, Integer idRol) {
        Usuario administrador = obtenerAdministradorRestauranteActual();
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        Integer idRestauranteActual = administrador.getRestaurante().getIdRestaurante();
        if (usuario.getRestaurante() == null
                || !idRestauranteActual.equals(usuario.getRestaurante().getIdRestaurante())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "El usuario no pertenece a tu restaurante");
        }
        if (usuario.getIdUsuario().equals(administrador.getIdUsuario())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "No puedes cambiar tu propio rol desde este endpoint");
        }

        usuario.setRol(buscarRolAsignable(idRol));
        return toDTO(usuarioRepository.save(usuario));
    }

    private Usuario obtenerAdministradorRestauranteActual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Debes iniciar sesión");
        }

        Usuario usuario = usuarioRepository.findByUser(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));

        if (!"ADMIN_RESTAURANTE".equals(usuario.getRol().getNombre())
                || usuario.getRestaurante() == null
                || !usuario.getRestaurante().isActivo()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Se requiere un administrador de restaurante activo");
        }
        return usuario;
    }

    private Rol buscarRolAsignable(Integer idRol) {
        if (idRol == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debes indicar el rol");
        }
        Rol rol = rolRepository.findById(idRol)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rol no encontrado"));
        if (!ROLES_ASIGNABLES.contains(rol.getNombre())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puedes asignar este rol");
        }
        return rol;
    }

    private void validarRequest(CrearUsuarioRestauranteRequestDTO request) {
        if (request == null
                || request.getNombre() == null || request.getNombre().isBlank()
                || request.getUser() == null || request.getUser().isBlank()
                || request.getPassword() == null || request.getPassword().isBlank()
                || request.getIdRol() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Completa nombre, user, password e idRol");
        }
    }

    private UsuarioRestauranteDTO toDTO(Usuario usuario) {
        Restaurantes restaurante = usuario.getRestaurante();
        Rol rol = usuario.getRol();
        return new UsuarioRestauranteDTO(
                usuario.getIdUsuario(),
                usuario.getNombre(),
                usuario.getUser(),
                usuario.isActivo(),
                restaurante == null ? null : restaurante.getIdRestaurante(),
                rol.getIdRol(),
                rol.getNombre()
        );
    }
}
