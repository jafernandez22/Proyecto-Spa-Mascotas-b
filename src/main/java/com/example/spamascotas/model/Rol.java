package com.example.spamascotas.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "roles")
@Getter
@Setter
public class Rol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(unique = true, nullable = false)
    private String nombre;

    // ❌ ELIMINA ESTA LÍNEA - no existe en la BD
    // private String descripcion;
    @JsonIgnore
    @OneToMany(mappedBy = "rol")
    private Set<Usuario> usuarios = new HashSet<>();

    // Constantes para evitar typos
    public static final String ADMIN = "ADMIN";
    public static final String RECEPCION = "RECEPCION";
    public static final String GROOMER = "GROOMER";
    public static final String CLIENTE = "CLIENTE";
}