package com.example.santanderfoods.santanderfoods;

import com.example.santanderfoods.santanderfoods.usuario.entidades.Modulo;
import com.example.santanderfoods.santanderfoods.usuario.entidades.Permiso;
import com.example.santanderfoods.santanderfoods.usuario.entidades.Rol;
import com.example.santanderfoods.santanderfoods.usuario.entidades.RolPermiso;
import com.example.santanderfoods.santanderfoods.usuario.repository.ModuloRepository;
import com.example.santanderfoods.santanderfoods.usuario.repository.PermisoRepository;
import com.example.santanderfoods.santanderfoods.usuario.repository.RolRepository;
import com.example.santanderfoods.santanderfoods.usuario.repository.RolPermisoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.stream.Collectors;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {
    private final RolRepository rolRepository;
    private final ModuloRepository moduloRepository;
    private final PermisoRepository permisoRepository;
    private final RolPermisoRepository rolPermisoRepository;

    @Bean
    CommandLineRunner initData() {
        return args -> {

            // ROLES
            crearRol("ADMIN_PLATAFORMA");
            crearRol("ADMIN_RESTAURANTE");
            crearRol("EMPLEADO");

            // MÓDULOS
            crearModulo("PRODUCTOS", "Gestión de productos");
            crearModulo("PEDIDOS", "Gestión de pedidos");
            crearModulo("MENUS", "Administración de menús");
            crearModulo("VENTAS", "Gestión de ventas");
            crearModulo("CAJA", "Gestión de caja");
            crearModulo("USUARIOS", "Administración de usuarios");

            // PERMISOS
            String[] modulos = {
                    "PRODUCTOS", "PEDIDOS", "MENUS",
                    "VENTAS", "CAJA", "USUARIOS"
            };

            String[] acciones = {
                    "CONSULTAR", "CREAR", "EDITAR", "ELIMINAR"
            };

            for (String modulo : modulos) {
                for (String accion : acciones) {
                    crearPermiso(
                            modulo + "_" + accion,
                            "Permiso para " + accion.toLowerCase()
                                    + " en " + modulo,
                            modulo
                    );
                }
            }

            asignarTodosLosPermisosAlAdministradorDePlataforma();
        };
    }

    private void asignarTodosLosPermisosAlAdministradorDePlataforma() {
        Rol adminPlataforma = rolRepository.findByNombre("ADMIN_PLATAFORMA")
                .orElseThrow(() -> new IllegalStateException("No se creó el rol ADMIN_PLATAFORMA"));

        var permisosAsignados = rolPermisoRepository.findByRolIdRol(adminPlataforma.getIdRol()).stream()
                .map(rolPermiso -> rolPermiso.getPermiso().getIdPermiso())
                .collect(Collectors.toSet());

        for (Permiso permiso : permisoRepository.findAll().stream()
                .filter(Permiso::isActivo)
                .toList()) {
            if (!permisosAsignados.contains(permiso.getIdPermiso())) {
                rolPermisoRepository.save(new RolPermiso(null, adminPlataforma, permiso));
            }
        }
    }

    private void crearRol(String nombre) {
        if (!rolRepository.findByNombre(nombre).isPresent()) {
            Rol rol = new Rol();
            rol.setNombre(nombre);
            rolRepository.save(rol);
        }
    }

    private void crearModulo(String nombre, String descripcion) {
        if (!moduloRepository.findByNombre(nombre).isPresent()) {
            Modulo modulo = new Modulo();
            modulo.setNombre(nombre);
            modulo.setDescripcion(descripcion);
            modulo.setActivo(true);
            moduloRepository.save(modulo);
        }
    }

    private void crearPermiso(
            String nombre,
            String descripcion,
            String nombreModulo
    ) {
        if (permisoRepository.findByNombre(nombre).isEmpty()) {

            Modulo modulo = moduloRepository.findByNombre(nombreModulo)
                    .orElseThrow();

            Permiso permiso = new Permiso();
            permiso.setNombre(nombre);
            permiso.setDescripcion(descripcion);
            permiso.setModulo(modulo);
            permiso.setActivo(true);

            permisoRepository.save(permiso);
        }
    }
}
