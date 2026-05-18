package com.example.spamascotas.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_log")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;  // Integer, no Long

    private Integer usuarioId;

    private String usuarioEmail;

    private String rol;

    private String accion;

    @Column(columnDefinition = "TEXT")
    private String detalles;

    private String ip;

    @Column(name = "user_agent")
    private String userAgent;

    @CreationTimestamp
    private LocalDateTime fecha;
}