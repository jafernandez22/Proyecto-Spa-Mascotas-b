package com.example.spamascotas.repository;

import com.example.spamascotas.model.VerificationCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VerificationCodeRepository extends JpaRepository<VerificationCode, Integer> {

    Optional<VerificationCode> findByEmailAndCodigoAndUsadoFalse(String email, String codigo);

    void deleteByEmailAndUsadoFalse(String email);
}
