package com.example.spamascotas.dto.response;

import com.example.spamascotas.model.Usuario;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String tipo;
    private String rol;
    private String email;
    private boolean requiere2FA;
    private UserData user;

    @Getter
    @AllArgsConstructor
    public static class UserData {
        private Integer id;
        private String nombre;
        private String email;
        private String rol;
        private boolean activo;
    }

    public static AuthResponse conToken(String token, Usuario usuario) {
        String nombre = usuario.getNombre() != null ? usuario.getNombre() : usuario.getEmail().split("@")[0];
        UserData userData = new UserData(
                usuario.getId(),
                nombre,
                usuario.getEmail(),
                usuario.getRol().getNombre(),
                usuario.getActivo()
        );
        return new AuthResponse(token, "Bearer", usuario.getRol().getNombre(),
                usuario.getEmail(), false, userData);
    }

    public static AuthResponse requiere2FA() {
        return new AuthResponse(null, null, null, null, true, null);
    }
}