package com.example.spamascotas.repository;

import com.example.spamascotas.model.ActivationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

public interface ActivationTokenRepository extends JpaRepository<ActivationToken, Long> {

    Optional<ActivationToken> findByToken(String token);

    @Modifying
    @Transactional
    @Query("DELETE FROM ActivationToken t WHERE t.usuario.id = :usuarioId")
    void deleteByUsuarioId(Integer usuarioId);

    @Modifying
    @Transactional
    @Query("DELETE FROM ActivationToken t WHERE t.expiracion < :ahora")
    int deleteExpirados(@Param("ahora") LocalDateTime ahora);
}