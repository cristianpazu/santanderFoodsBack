package com.example.santanderfoods.santanderfoods.Autenticacion.Service;

import com.example.santanderfoods.santanderfoods.Autenticacion.entidades.LoginRequest;
import com.example.santanderfoods.santanderfoods.Autenticacion.entidades.LoginResponse;
import com.example.santanderfoods.santanderfoods.Security.JwtService;
import com.example.santanderfoods.santanderfoods.usuario.entidades.Usuario;
import com.example.santanderfoods.santanderfoods.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest loginRequest) {
        Usuario usuario = usuarioRepository.findByUser(loginRequest.getUser())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos"));

        if (!usuario.isActivo() || !passwordEncoder.matches(loginRequest.getPassword(), usuario.getPassword())
        ) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos");
        }


        if (usuario.getRestaurante() != null && !usuario.getRestaurante().isActivo()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No puedes iniciar sesión: el restaurante está inactivo");
        }

        String token = jwtService.generateToken(usuario.getUser());

        Integer restauranteId = usuario.getRestaurante() !=null ? usuario.getRestaurante().getIdRestaurante() : null;

        return new LoginResponse(
                token,
                usuario.getIdUsuario(),
                usuario.getNombre(),
                usuario.getUser(),
                usuario.getRol().getNombre(),
                restauranteId
        );
    }

    public void logout() {
        SecurityContextHolder.clearContext();
    }
}
