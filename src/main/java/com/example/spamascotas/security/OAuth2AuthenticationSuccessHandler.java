package com.example.spamascotas.security;

import com.example.spamascotas.model.Usuario;
import com.example.spamascotas.repository.UsuarioRepository;
import com.example.spamascotas.service.JwtService;
import com.example.spamascotas.service.SesionService;
import com.example.spamascotas.util.HttpUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final SesionService sesionService;

    @Value("${app.oauth2.redirect-uri}")
    private String redirectUri;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = (String) oAuth2User.getAttributes().get("email");

        Usuario usuario = usuarioRepository.findByEmailAndEliminadoFalse(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        String token = jwtService.generarTokenSesion(usuario.getEmail(), usuario.getRol().getNombre());

        // Registrar sesión
        String ip = HttpUtils.getClientIp(request);
        String userAgent = request.getHeader("User-Agent");
        sesionService.crearSesion(
                jwtService.extraerJti(token),
                token,
                usuario,
                ip,
                userAgent
        );

        // Redirigir al frontend con el token
        String redirectUrl = redirectUri + "?token=" + token;
        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }
}