package com.example.spamascotas.exception;

public class CredencialesInvalidasException extends BusinessException {
    public CredencialesInvalidasException() {
        super("Credenciales inválidas");
    }
}
