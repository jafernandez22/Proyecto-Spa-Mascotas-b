package com.example.spamascotas.service;

import com.example.spamascotas.model.Sesion;
import com.example.spamascotas.model.Usuario;
import com.example.spamascotas.repository.SesionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SesionService {

    private final SesionRepository sesionRepository;

    @Transactional
    public void crearSesion(String jti, String token, Usuario usuario, String ip, String userAgent) {
        // Cerrar sesiones anteriores del mismo usuario
        sesionRepository.cerrarTodasLasSesiones(usuario.getId());

        Sesion sesion = new Sesion();
        sesion.setJti(jti);
        sesion.setToken(token);
        sesion.setUsuario(usuario);
        sesion.setIp(ip);
        sesion.setUserAgent(userAgent);
        sesion.setUltimaActividad(LocalDateTime.now());
        sesion.setActiva(true);

        sesionRepository.save(sesion);
    }

    @Transactional
    public boolean isSesionActiva(String jti) {
        return sesionRepository.findByJti(jti)
                .map(sesion -> sesion.getActiva() &&
                        sesion.getUltimaActividad().isAfter(LocalDateTime.now().minusMinutes(30)))
                .orElse(false);
    }

    @Transactional
    public void actualizarActividad(String jti) {
        sesionRepository.actualizarUltimaActividad(jti, LocalDateTime.now());
    }

    @Transactional
    public void invalidarSesion(String jti) {
        sesionRepository.invalidarSesion(jti);
    }

    @Transactional
    @Scheduled(fixedRate = 60000) // Cada minuto
    public void limpiarSesionesExpiradas() {
        LocalDateTime limite = LocalDateTime.now().minusMinutes(30);
        int limpiadas = sesionRepository.limpiarSesionesExpiradas(limite);
        if (limpiadas > 0) {
            System.out.println("Sesiones expiradas limpiadas: " + limpiadas);
        }
    }
}