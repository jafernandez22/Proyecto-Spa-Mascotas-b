package com.example.spamascotas.repository;

import com.example.spamascotas.model.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Integer> {

    Page<AuditLog> findByUsuarioIdOrderByFechaDesc(Integer usuarioId, Pageable pageable);

    @Query("SELECT a FROM AuditLog a WHERE a.fecha BETWEEN :desde AND :hasta ORDER BY a.fecha DESC")
    Page<AuditLog> findBetweenDates(@Param("desde") LocalDateTime desde,
                                    @Param("hasta") LocalDateTime hasta,
                                    Pageable pageable);

    Page<AuditLog> findByAccion(String accion, Pageable pageable);
    Page<AuditLog> findByFechaBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);
    Page<AuditLog> findByAccionAndFechaBetween(String accion, LocalDateTime start, LocalDateTime end, Pageable pageable);

    List<AuditLog> findByAccionContainingIgnoreCase(String accion);
    List<AuditLog> findByFechaBetween(LocalDateTime start, LocalDateTime end);
    List<AuditLog> findByAccionAndFechaBetween(String accion, LocalDateTime start, LocalDateTime end);
}