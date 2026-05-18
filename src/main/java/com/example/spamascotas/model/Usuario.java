package com.example.spamascotas.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String nombre;

    private String telefono;

    private String ci;

    private String direccion;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(name = "password_hash")
    private String passwordHash;

    private Boolean activo = false;  // Requiere activación por email

    private Integer intentosFallidos = 0;

    private LocalDateTime bloqueadoHasta;

    private LocalDateTime ultimoAcceso;

    // 2FA
    private Boolean twoFactorEnabled = false;
    private String twoFactorSecret;

    // Verificación de email
    private Boolean emailVerificado = false;

    // OAuth2
    private String provider;  // "LOCAL", "GOOGLE"
    private String providerId;

    // Auditoría
    @CreationTimestamp
    @Getter(AccessLevel.NONE)
    private LocalDateTime createdAt;

    @JsonProperty("creadoEn")
    public LocalDateTime getCreadoEn() {
        return createdAt;
    }

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    private Boolean eliminado = false;  // Soft delete

    @ManyToOne
    @JoinColumn(name = "rol_id")
    @Getter(onMethod_ = @JsonIgnore)
    private Rol rol;

    @JsonProperty("rol")
    public String getRolString() {
        return rol != null ? rol.getNombre() : null;
    }

    // Para Groomers y Recepción
    private String especialidad;
    private String turno;
}