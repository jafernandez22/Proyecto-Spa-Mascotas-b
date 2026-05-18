package com.example.spamascotas.exception;

public class EmailDuplicadoException extends BusinessException {
    public EmailDuplicadoException() {
        super("El email ya está registrado");
    }
}
