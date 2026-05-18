package com.example.spamascotas.exception;

public class CodigoTotpInvalidoException extends BusinessException {
    public CodigoTotpInvalidoException() {
        super("Código de autenticación inválido");
    }
}
