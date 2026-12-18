package com.example.santanderfoods.santanderfoods.usuario.service;

import com.example.santanderfoods.santanderfoods.Restaurantes.entidades.Restaurantes;
import com.example.santanderfoods.santanderfoods.Restaurantes.repositorty.RestauranteRepository;
import com.example.santanderfoods.santanderfoods.usuario.entidades.Modulo;
import com.example.santanderfoods.santanderfoods.usuario.entidades.Permiso;
import com.example.santanderfoods.santanderfoods.usuario.entidades.Rol;
import com.example.santanderfoods.santanderfoods.usuario.entidades.RolPermiso;
import com.example.santanderfoods.santanderfoods.usuario.entidades.RestaurantePermiso;
import com.example.santanderfoods.santanderfoods.usuario.entidades.Usuario;
import com.example.santanderfoods.santanderfoods.usuario.entidades.dto.ModuloDTO;
import com.example.santanderfoods.santanderfoods.usuario.entidades.dto.PermisoDTO;
import com.example.santanderfoods.santanderfoods.usuario.entidades.dto.RestaurantePermisosDTO;
import com.example.santanderfoods.santanderfoods.usuario.entidades.dto.RolDTO;
import com.example.santanderfoods.santanderfoods.usuario.entidades.dto.RolPermisosDTO;
import com.example.santanderfoods.santanderfoods.usuario.repository.ModuloRepository;
import com.example.santanderfoods.santanderfoods.usuario.repository.PermisoRepository;
import com.example.santanderfoods.santanderfoods.usuario.repository.RestaurantePermisoRepository;
import com.example.santanderfoods.santanderfoods.usuario.repository.RolPermisoRepository;
import com.example.santanderfoods.santanderfoods.usuario.repository.RolRepository;
import com.example.santanderfoods.santanderfoods.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PermisosService {

    private final ModuloRepository moduloRepository;
    private final PermisoRepository permisoRepository;
    private final RolRepository rolRepository;
    private final RolPermisoRepository rolPermisoRepository;
    private final RestauranteRepository restauranteRepository;
    private final RestaurantePermisoRepository restaurantePermisoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public List<ModuloDTO> listarModulos() {
        return moduloRepository.findAll().stream()
                .map(this::toModuloDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PermisoDTO> listarPermisosPorModulo(Integer idModulo) {
        moduloRepository.findById(idModulo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Módulo no encontrado"));

        return permisoRepository.findByModuloIdModulo(idModulo).stream()
                .map(this::toPermisoDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RolDTO> listarRoles() {
        return rolRepository.findAll().stream()
                .map(rol -> new RolDTO(rol.getIdRol(), rol.getNombre()))
                .toList();
    }

    @Transactional(readOnly = true)
    public RolPermisosDTO listarPermisosDeRol(Integer idRol) {
        Rol rol = buscarRol(idRol);
        List<PermisoDTO> permisos = rolPermisoRepository.findByRolIdRol(idRol).stream()
                .map(RolPermiso::getPermiso)
                .map(this::toPermisoDTO)
                .toList();
        return new RolPermisosDTO(rol.getIdRol(), rol.getNombre(), permisos);
    }

    @Transactional
    public RolPermisosDTO reemplazarPermisosDeRol(Integer idRol, List<Integer> idsPermisos) {
        Rol rol = buscarRol(idRol);
        Set<Integer> idsUnicos = idsPermisos == null
                ? Set.of()
                : new LinkedHashSet<>(idsPermisos);
        List<Permiso> permisos = permisoRepository.findAllById(idsUnicos);

        if (permisos.size() != idsUnicos.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Uno o más permisos no existen");
        }
        if (permisos.stream().anyMatch(permiso -> !permiso.isActivo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pueden asignar permisos inactivos");
        }

        rolPermisoRepository.deleteAll(rolPermisoRepository.findByRolIdRol(idRol));
        rolPermisoRepository.flush();
        List<RolPermiso> asignaciones = permisos.stream()
                .map(permiso -> new RolPermiso(null, rol, permiso))
                .toList();
        rolPermisoRepository.saveAll(asignaciones);

        return listarPermisosDeRol(idRol);
    }

    @Transactional
    public RolPermisosDTO asignarPermiso(Integer idRol, Integer idPermiso) {
        Rol rol = buscarRol(idRol);
        Permiso permiso = buscarPermisoActivo(idPermiso);

        if (rolPermisoRepository.findByRol_IdRolAndPermiso_IdPermiso(idRol, idPermiso).isEmpty()) {
            rolPermisoRepository.save(new RolPermiso(null, rol, permiso));
        }

        return listarPermisosDeRol(idRol);
    }

    @Transactional
    public RolPermisosDTO quitarPermiso(Integer idRol, Integer idPermiso) {
        Rol rol = buscarRol(idRol);
        rolPermisoRepository.deleteByRol_IdRolAndPermiso_IdPermiso(idRol, idPermiso);
        return listarPermisosDeRol(rol.getIdRol());
    }

    @Transactional(readOnly = true)
    public List<RestaurantePermisosDTO> listarRestaurantesConPermisos() {
        return restauranteRepository.findAll().stream()
                .map(this::toRestaurantePermisosDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public RestaurantePermisosDTO listarPermisosDeRestaurante(Integer idRestaurante) {
        return toRestaurantePermisosDTO(buscarRestaurante(idRestaurante));
    }

    @Transactional
    public RestaurantePermisosDTO reemplazarPermisosDeRestaurante(
            Integer idRestaurante,
            List<Integer> idsPermisos
    ) {
        Restaurantes restaurante = buscarRestaurante(idRestaurante);
        Set<Integer> idsUnicos = idsPermisos == null
                ? Set.of()
                : new LinkedHashSet<>(idsPermisos);
        List<Permiso> permisos = permisoRepository.findAllById(idsUnicos);

        if (permisos.size() != idsUnicos.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Uno o más permisos no existen");
        }
        if (permisos.stream().anyMatch(permiso -> !permiso.isActivo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pueden asignar permisos inactivos");
        }

        restaurantePermisoRepository.deleteAll(
                restaurantePermisoRepository.findByRestaurante_IdRestaurante(idRestaurante));
        restaurantePermisoRepository.flush();

        List<RestaurantePermiso> asignaciones = permisos.stream()
                .map(permiso -> new RestaurantePermiso(null, restaurante, permiso))
                .toList();
        restaurantePermisoRepository.saveAll(asignaciones);

        return toRestaurantePermisosDTO(restaurante);
    }

    private Rol buscarRol(Integer idRol) {
        return rolRepository.findById(idRol)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rol no encontrado"));
    }

    private Restaurantes buscarRestaurante(Integer idRestaurante) {
        return restauranteRepository.findById(idRestaurante)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Restaurante no encontrado"));
    }

    private Permiso buscarPermisoActivo(Integer idPermiso) {
        Permiso permiso = permisoRepository.findById(idPermiso)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Permiso no encontrado"));
        if (!permiso.isActivo()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El permiso está inactivo");
        }
        return permiso;
    }

    private ModuloDTO toModuloDTO(Modulo modulo) {
        return new ModuloDTO(
                modulo.getIdModulo(), modulo.getNombre(), modulo.getDescripcion(), modulo.isActivo());
    }

    private PermisoDTO toPermisoDTO(Permiso permiso) {
        return new PermisoDTO(
                permiso.getIdPermiso(),
                permiso.getNombre(),
                permiso.getDescripcion(),
                permiso.isActivo(),
                permiso.getModulo().getIdModulo(),
                permiso.getModulo().getNombre()
        );
    }

    private RestaurantePermisosDTO toRestaurantePermisosDTO(Restaurantes restaurante) {
        List<Usuario> usuarios = usuarioRepository.findByRestaurante_IdRestaurante(
                restaurante.getIdRestaurante());
        Usuario administrador = usuarios.stream()
                .filter(usuario -> usuario.getRol() != null
                        && "ADMIN_RESTAURANTE".equals(usuario.getRol().getNombre()))
                .findFirst()
                .orElse(usuarios.isEmpty() ? null : usuarios.get(0));

        List<PermisoDTO> permisos = restaurantePermisoRepository
                .findByRestaurante_IdRestaurante(restaurante.getIdRestaurante()).stream()
                .map(RestaurantePermiso::getPermiso)
                .map(this::toPermisoDTO)
                .toList();

        return new RestaurantePermisosDTO(
                restaurante.getIdRestaurante(),
                restaurante.getNombre(),
                administrador == null ? null : administrador.getIdUsuario(),
                administrador == null ? null : administrador.getNombre(),
                administrador == null ? null : administrador.getUser(),
                administrador == null || administrador.getRol() == null
                        ? null
                        : administrador.getRol().getNombre(),
                permisos
        );
    }
}
