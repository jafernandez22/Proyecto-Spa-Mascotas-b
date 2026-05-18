package com.example.spamascotas.repository;

import com.example.spamascotas.model.Sesion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

public interface SesionRepository extends JpaRepository<Sesion, Long> {

    Optional<Sesion> findByJti(String jti);

    @Modifying
    @Transactional
    @Query("UPDATE Sesion s SET s.activa = false WHERE s.usuario.id = :usuarioId AND s.activa = true")
    void cerrarTodasLasSesiones(@Param("usuarioId") Integer usuarioId);

    @Modifying
    @Transactional
    @Query("UPDATE Sesion s SET s.activa = false WHERE s.jti = :jti")
    void invalidarSesion(@Param("jti") String jti);

    @Modifying
    @Transactional
    @Query("UPDATE Sesion s SET s.ultimaActividad = :ahora WHERE s.jti = :jti")
    void actualizarUltimaActividad(@Param("jti") String jti, @Param("ahora") LocalDateTime ahora);

    @Modifying
    @Transactional
    @Query("DELETE FROM Sesion s WHERE s.ultimaActividad < :limite AND s.activa = true")
    int limpiarSesionesExpiradas(@Param("limite") LocalDateTime limite);
}