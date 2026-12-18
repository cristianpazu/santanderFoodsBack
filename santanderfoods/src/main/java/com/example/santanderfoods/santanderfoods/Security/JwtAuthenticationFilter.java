package com.example.santanderfoods.santanderfoods.Security;

import com.example.santanderfoods.santanderfoods.usuario.entidades.Usuario;
import com.example.santanderfoods.santanderfoods.usuario.entidades.Permiso;
import com.example.santanderfoods.santanderfoods.usuario.entidades.RestaurantePermiso;
import com.example.santanderfoods.santanderfoods.usuario.entidades.RolPermiso;
import com.example.santanderfoods.santanderfoods.usuario.repository.RestaurantePermisoRepository;
import com.example.santanderfoods.santanderfoods.usuario.repository.RolPermisoRepository;
import com.example.santanderfoods.santanderfoods.usuario.repository.UsuarioRepository;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final RolPermisoRepository rolPermisoRepository;
    private final RestaurantePermisoRepository restaurantePermisoRepository;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String method = request.getMethod();
        String path = request.getServletPath();

        return ("GET".equalsIgnoreCase(method)
                && ("/restaurantes/listar/restaurantes".equals(path)
                || "/restaurantes/listar/restaurantes/".equals(path)))
                || ("POST".equalsIgnoreCase(method) && "/pedidos/registrar".equals(path))
                || ("GET".equalsIgnoreCase(method)
                && path.startsWith("/restaurantes/consultar/restaurantes/"));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        boolean bearerHeaderPresent = authorization != null && authorization.startsWith("Bearer ");
        log.debug("JWT request method={} path={} bearerHeaderPresent={}",
                request.getMethod(), request.getRequestURI(), bearerHeaderPresent);

        if (!bearerHeaderPresent) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorization.substring(7);
        try {
            String username = jwtService.extractSubject(token);

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                Usuario usuario = usuarioRepository.findByUser(username).orElse(null);

                if (usuario == null || !usuario.isActivo()
                        || (usuario.getRestaurante() != null && !usuario.getRestaurante().isActivo())
                        || !jwtService.isTokenValid(token, usuario.getUser())) {
                    log.warn("JWT rechazado method={} path={} reason=usuario/token inactivo o inválido",
                            request.getMethod(), request.getRequestURI());
                    responderNoAutorizado(response, "Token inválido, usuario inactivo o restaurante inactivo");
                    return;
                }

                Set<GrantedAuthority> authorities = new LinkedHashSet<>();
                authorities.add(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().getNombre()));

                rolPermisoRepository.findByRolIdRol(usuario.getRol().getIdRol()).stream()
                        .map(RolPermiso::getPermiso)
                        .filter(Permiso::isActivo)
                        .map(Permiso::getNombre)
                        .map(SimpleGrantedAuthority::new)
                        .forEach(authorities::add);

                if (usuario.getRestaurante() != null) {
                    restaurantePermisoRepository.findByRestaurante_IdRestaurante(
                                    usuario.getRestaurante().getIdRestaurante()).stream()
                            .map(RestaurantePermiso::getPermiso)
                            .filter(Permiso::isActivo)
                            .map(Permiso::getNombre)
                            .map(SimpleGrantedAuthority::new)
                            .forEach(authorities::add);
                }

                var authentication = new UsernamePasswordAuthenticationToken(
                        usuario.getUser(), null, authorities);
                SecurityContextHolder.getContext().setAuthentication(authentication);
                log.debug("JWT aceptado method={} path={} role={} authorities={}",
                        request.getMethod(), request.getRequestURI(), usuario.getRol().getNombre(), authorities);
            }
        } catch (ExpiredJwtException exception) {
            SecurityContextHolder.clearContext();
            log.warn("JWT expirado method={} path={}", request.getMethod(), request.getRequestURI());
            responderNoAutorizado(response, "El token ha expirado");
            return;
        } catch (JwtException | IllegalArgumentException exception) {
            SecurityContextHolder.clearContext();
            log.warn("JWT inválido method={} path={} cause={}",
                    request.getMethod(), request.getRequestURI(), exception.getClass().getSimpleName());
            responderNoAutorizado(response, "Token inválido");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void responderNoAutorizado(HttpServletResponse response, String mensaje) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json");
        response.getWriter().write("{\"mensaje\":\"" + mensaje + "\"}");
    }
}
