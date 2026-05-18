package com.example.spamascotas.service;

import com.example.spamascotas.model.AuditLog;
import com.example.spamascotas.repository.AuditLogRepository;
import com.example.spamascotas.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrar(Integer usuarioId, String rol, String accion, String detalles, String ip, String userAgent) {
        String email = null;
        if (usuarioId != null) {
            email = usuarioRepository.findById(usuarioId)
                    .map(u -> u.getEmail())
                    .orElse(null);
        }

        AuditLog log = AuditLog.builder()
                .usuarioId(usuarioId)
                .usuarioEmail(email)
                .rol(rol)
                .accion(accion)
                .detalles(detalles)
                .ip(ip)
                .userAgent(userAgent)
                .fecha(LocalDateTime.now())
                .build();

        auditLogRepository.save(log);
    }

    public void registrar(String accion, String detalles, String ip, String userAgent) {
        registrar(null, null, accion, detalles, ip, userAgent);
    }
}