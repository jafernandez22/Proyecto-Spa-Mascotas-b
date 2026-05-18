package com.example.spamascotas.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class PasswordStrengthResponse {
    private int score;
    private String label;
    private List<String> suggestions;

    public static PasswordStrengthResponse from(int score) {
        String label = switch (score) {
            case 0, 1 -> "Muy débil";
            case 2 -> "Débil";
            case 3 -> "Media";
            case 4 -> "Fuerte";
            case 5 -> "Muy fuerte";
            default -> "Desconocida";
        };
        List<String> suggestions = switch (score) {
            case 0, 1 -> List.of("Usa al menos 8 caracteres", "Incluye mayúsculas y minúsculas", "Agrega números y símbolos");
            case 2 -> List.of("Agrega más variedad de caracteres", "Incluye números y símbolos");
            case 3 -> List.of("Agrega un símbolo especial para mayor seguridad");
            case 4 -> List.of("Casi perfecta, puedes agregar un símbolo más");
            default -> List.of();
        };
        return new PasswordStrengthResponse(score, label, suggestions);
    }
}
