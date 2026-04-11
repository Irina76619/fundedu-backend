package com.fundedu.config;

import com.fundedu.service.JwtService;
import com.fundedu.service.UsuarioService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioService usuarioService;

    /**
     * Las peticiones OPTIONS son preflights de CORS — el navegador las envía
     * automáticamente antes de POST/PUT/DELETE con headers personalizados.
     * Nunca llevan token, así que las dejamos pasar sin tocarlas.
     * Spring Security ya las tiene como permitAll() en el SecurityFilterChain,
     * pero este método evita que el filtro las intercepte antes de llegar ahí.
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getMethod().equalsIgnoreCase("OPTIONS");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        // Si no hay header o no empieza con Bearer, continuar sin autenticar
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String token = authHeader.substring(7);

        if (!jwtService.isTokenValid(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Solo autenticar si no hay autenticación previa en el contexto
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                String email = jwtService.extractEmail(token);
                var usuario = usuarioService.obtenerUsuarioEntityPorEmail(email);

                if (usuario.getActivo()) {
                    // Construir autoridad con prefijo ROLE_ que Spring Security espera
                    String rol = "ROLE_" + usuario.getRol().name();
                    var authToken = new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            List.of(new SimpleGrantedAuthority(rol))
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            } catch (Exception e) {
                // Token válido pero usuario no encontrado o inactivo — no autenticar
                logger.warn("No se pudo autenticar con el token: " + e.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }
}