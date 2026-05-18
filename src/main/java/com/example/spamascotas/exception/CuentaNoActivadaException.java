package com.example.spamascotas.exception;

// CuentaNoActivadaException.java
public class CuentaNoActivadaException extends BusinessException {
    public CuentaNoActivadaException() {
        super("La cuenta no está activada. Revisa tu correo.");
    }
}
