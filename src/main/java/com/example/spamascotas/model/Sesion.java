package com.example.spamascotas.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "sesiones", indexes = {
        @Index(name = "idx_sesiones_jti", columnList = "jti"),
        @Index(name = "idx_sesiones_usuario_activa", columnList = "usuario_id, activa")
})
@Getter
@Setter
public class Sesion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String jti;  // JWT ID para invalidación

    @Column(columnDefinition = "TEXT")
    private String token;

    private String ip;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @CreationTimestamp
    private LocalDateTime fechaLogin;

    private LocalDateTime ultimaActividad;

    private Boolean activa = true;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;
}