package com.example.spamascotas.exception;

import java.time.LocalDateTime;

public class CuentaBloqueadaException extends BusinessException {
    public CuentaBloqueadaException(LocalDateTime bloqueadoHasta) {
        super("Cuenta bloqueada hasta: " + bloqueadoHasta);
    }
}
