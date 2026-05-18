package com.example.spamascotas.repository;

import com.example.spamascotas.model.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    // ==================== BÚSQUEDAS BÁSICAS ====================

    Optional<Usuario> findByEmail(String email);

    @Query("SELECT u FROM Usuario u WHERE u.email = :email AND u.eliminado = false")
    Optional<Usuario> findByEmailAndEliminadoFalse(@Param("email") String email);

    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM Usuario u WHERE u.email = :email AND u.eliminado = false")
    boolean existsByEmailAndEliminadoFalse(@Param("email") String email);

    // ==================== OAUTH2 ====================

    @Query("SELECT u FROM Usuario u WHERE u.email = :email AND u.provider = :provider")
    Optional<Usuario> findByEmailAndProvider(@Param("email") String email, @Param("provider") String provider);

    // ==================== INTENTOS FALLIDOS Y BLOQUEO ====================

    @Modifying
    @Transactional
    @Query("UPDATE Usuario u SET u.intentosFallidos = u.intentosFallidos + 1 WHERE u.email = :email")
    void incrementarIntentosFallidos(@Param("email") String email);

    @Modifying
    @Transactional
    @Query("UPDATE Usuario u SET u.intentosFallidos = 0, u.bloqueadoHasta = null WHERE u.email = :email")
    void resetearIntentosFallidos(@Param("email") String email);

    // ==================== ACTIVACIÓN DE CUENTA ====================

    @Modifying
    @Transactional
    @Query("UPDATE Usuario u SET u.activo = true, u.emailVerificado = true WHERE u.id = :id")
    void activarCuenta(@Param("id") Integer id);

    // ==================== CONSULTAS PARA ADMINISTRACIÓN ====================

    // Listar usuarios por rol (paginado)
    @Query("SELECT u FROM Usuario u WHERE u.rol.nombre = :rol AND u.eliminado = false")
    Page<Usuario> findAllByRolNombreAndEliminadoFalse(@Param("rol") String rol, Pageable pageable);

    // Listar todos los usuarios por rol (sin paginación)
    @Query("SELECT u FROM Usuario u WHERE u.rol.nombre = :rol AND u.eliminado = false")
    List<Usuario> findAllByRolNombreAndEliminadoFalse(@Param("rol") String rol);

    // Listar usuarios por rol (para AdminController)
    @Query("SELECT u FROM Usuario u WHERE u.rol.nombre = :rol AND u.eliminado = false")
    List<Usuario> findAllByRolNombre(@Param("rol") String rol);

    // Listar todos los usuarios no eliminados (paginado)
    @Query("SELECT u FROM Usuario u WHERE u.eliminado = false")
    Page<Usuario> findAllByEliminadoFalse(Pageable pageable);

    // Listar todos los usuarios no eliminados
    @Query("SELECT u FROM Usuario u WHERE u.eliminado = false")
    List<Usuario> findAllByEliminadoFalse();

    // Buscar usuarios por nombre o email (paginado)
    @Query("SELECT u FROM Usuario u WHERE u.eliminado = false AND (LOWER(u.nombre) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Usuario> findAllByEliminadoFalseAndNombreContainingIgnoreCaseOrEmailContainingIgnoreCase(@Param("search") String search, Pageable pageable);

    // ==================== CONTADORES ====================

    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.rol.nombre = :rol AND u.eliminado = false")
    long countByRolNombre(@Param("rol") String rol);

    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.rol.nombre IN :roles AND u.eliminado = false")
    long countByRolNombreIn(@Param("roles") List<String> roles);

    // ==================== ESTADO DE USUARIOS ====================

    @Query("SELECT u FROM Usuario u WHERE u.activo = true AND u.eliminado = false")
    List<Usuario> findAllByActivoTrueAndEliminadoFalse();

    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.activo = true AND u.eliminado = false")
    long countByActivoTrueAndEliminadoFalse();

    @Query("SELECT u FROM Usuario u WHERE u.bloqueadoHasta > :fecha AND u.eliminado = false")
    List<Usuario> findAllByBloqueadoHastaAfter(@Param("fecha") LocalDateTime fecha);

    // ==================== SOFT DELETE ====================

    @Modifying
    @Transactional
    @Query("UPDATE Usuario u SET u.eliminado = true WHERE u.id = :id")
    void softDelete(@Param("id") Integer id);

    // ==================== ACTUALIZACIONES ====================

    @Modifying
    @Transactional
    @Query("UPDATE Usuario u SET u.ultimoAcceso = :fecha WHERE u.id = :id")
    void updateUltimoAcceso(@Param("id") Integer id, @Param("fecha") LocalDateTime fecha);
}