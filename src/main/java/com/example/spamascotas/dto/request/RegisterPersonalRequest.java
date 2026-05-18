package com.example.spamascotas.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterPersonalRequest {

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Formato de email inválido")
    private String email;

    private String telefono;

    private String ci;

    private String direccion;

    @NotBlank(message = "La contraseña es obligatoria")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&#])[A-Za-z\\d@$!%*?&#]{8,}$",
            message = "Contraseña insegura"
    )
    private String password;

    @NotBlank(message = "El rol es obligatorio")
    @Pattern(regexp = "^(RECEPCION|GROOMER)$", message = "Rol debe ser RECEPCION o GROOMER")
    private String rol;

    private String especialidad;  // Para GROOMER

    private String turno;  // "MAÑANA", "TARDE", "COMPLETO"
}