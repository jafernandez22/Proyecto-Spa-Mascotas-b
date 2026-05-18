package com.example.spamascotas.service;

import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Service
public class PasswordValidationService {

    // Regex: mínimo 8 caracteres, al menos una mayúscula, una minúscula, un número y un símbolo
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&#])[A-Za-z\\d@$!%*?&#]{8,}$"
    );

    public boolean isValid(String password) {
        return password != null && PASSWORD_PATTERN.matcher(password).matches();
    }

    public int calcularFortaleza(String password) {
        int fortaleza = 0;

        if (password == null || password.isEmpty()) return 0;

        if (password.length() >= 8) fortaleza++;
        if (password.length() >= 12) fortaleza++;
        if (Pattern.compile("[A-Z]").matcher(password).find()) fortaleza++;
        if (Pattern.compile("[a-z]").matcher(password).find()) fortaleza++;
        if (Pattern.compile("\\d").matcher(password).find()) fortaleza++;
        if (Pattern.compile("[@$!%*?&#]").matcher(password).find()) fortaleza++;

        return Math.min(fortaleza, 5);
    }
}