package com.example.spamascotas.controller;

import com.example.spamascotas.dto.request.RegisterClienteRequest;
import com.example.spamascotas.dto.request.RegisterPersonalRequest;
import com.example.spamascotas.model.AuditLog;
import com.example.spamascotas.model.Usuario;
import com.example.spamascotas.model.AuditLog;
import com.example.spamascotas.repository.AuditLogRepository;
import com.example.spamascotas.repository.UsuarioRepository;
import com.example.spamascotas.service.AuditService;
import com.example.spamascotas.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final UsuarioRepository usuarioRepository;
    private final AuditLogRepository auditLogRepository;
    private final AuditService auditService;
    private final AuthService authService;

    // ==================== USUARIOS ====================

    @GetMapping("/usuarios")
    public ResponseEntity<Page<Usuario>> getUsuarios(
            @RequestParam(required = false) String rol,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Usuario> usuarios;

        if (search != null && !search.isEmpty()) {
            usuarios = usuarioRepository.findAllByEliminadoFalseAndNombreContainingIgnoreCaseOrEmailContainingIgnoreCase(search, pageable);
        } else if (rol != null && !rol.isEmpty()) {
            usuarios = usuarioRepository.findAllByRolNombreAndEliminadoFalse(rol, pageable);
        } else {
            usuarios = usuarioRepository.findAllByEliminadoFalse(pageable);
        }

        usuarios.forEach(u -> u.setPasswordHash(null));
        return ResponseEntity.ok(usuarios);
    }

    // ==================== CREAR CLIENTE (ADMIN) ====================

    @PostMapping("/clientes")
    public ResponseEntity<Map<String, String>> crearClientePorAdmin(
            @RequestBody @Valid RegisterClienteRequest request,
            HttpServletRequest httpRequest) {
        authService.registrarClientePorAdmin(request, httpRequest);
        return ResponseEntity.ok(Map.of("message", "Cliente creado exitosamente"));
    }

    // ==================== CREAR PERSONAL ====================

    @PostMapping("/personal")
    public ResponseEntity<Map<String, String>> crearPersonal(
            @RequestBody @Valid RegisterPersonalRequest request,
            HttpServletRequest httpRequest) {
        authService.registrarPersonal(request, httpRequest);
        return ResponseEntity.ok(Map.of("message", "Personal creado exitosamente"));
    }

    // ==================== ESTADÍSTICAS ====================

    @GetMapping("/estadisticas")
    public ResponseEntity<Map<String, Object>> getEstadisticas() {
        Map<String, Object> stats = new HashMap<>();

        long totalUsuarios = usuarioRepository.count();
        long totalAdmins = usuarioRepository.countByRolNombre("ADMIN");
        long totalPersonal = usuarioRepository.countByRolNombreIn(List.of("RECEPCION", "GROOMER"));
        long totalClientes = usuarioRepository.countByRolNombre("CLIENTE");
        long usuariosActivos = usuarioRepository.countByActivoTrueAndEliminadoFalse();
        long usuariosInactivos = totalUsuarios - usuariosActivos;

        Map<String, Long> porRol = new HashMap<>();
        porRol.put("ADMIN", totalAdmins);
        porRol.put("RECEPCION", usuarioRepository.countByRolNombre("RECEPCION"));
        porRol.put("GROOMER", usuarioRepository.countByRolNombre("GROOMER"));
        porRol.put("CLIENTE", totalClientes);

        stats.put("totalUsuarios", totalUsuarios);
        stats.put("totalAdmins", totalAdmins);
        stats.put("totalPersonal", totalPersonal);
        stats.put("totalClientes", totalClientes);
        stats.put("usuariosActivos", usuariosActivos);
        stats.put("usuariosInactivos", usuariosInactivos);
        stats.put("porRol", porRol);

        return ResponseEntity.ok(stats);
    }

    // ==================== CAMBIAR ESTADO USUARIO ====================

    @PatchMapping("/usuarios/{id}/status")
    public ResponseEntity<Void> toggleUserStatus(
            @PathVariable Integer id,
            @RequestBody Map<String, Boolean> body) {

        Boolean activo = body.get("activo");
        if (activo == null) {
            return ResponseEntity.badRequest().build();
        }

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        usuario.setActivo(activo);
        usuarioRepository.save(usuario);

        return ResponseEntity.ok().build();
    }

    // ==================== SOFT DELETE USUARIO ====================

    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Integer id, HttpServletRequest httpRequest) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        usuarioRepository.softDelete(id);

        String ip = com.example.spamascotas.util.HttpUtils.getClientIp(httpRequest);
        auditService.registrar(usuario.getId(), usuario.getRol().getNombre(),
                "USUARIO_ELIMINADO", "Email: " + usuario.getEmail(), ip, httpRequest.getHeader("User-Agent"));

        return ResponseEntity.noContent().build();
    }

    // ==================== LOGS DE AUDITORÍA ====================

    @GetMapping("/logs")
    public ResponseEntity<Page<AuditLog>> getLogs(
            @RequestParam(required = false) String accion,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("fecha").descending());

        Page<AuditLog> logs;

        if (accion != null && !accion.isEmpty() && fecha != null) {
            LocalDateTime start = fecha.atStartOfDay();
            LocalDateTime end = fecha.atTime(LocalTime.MAX);
            logs = auditLogRepository.findByAccionAndFechaBetween(accion, start, end, pageable);

        } else if (accion != null && !accion.isEmpty()) {
            logs = auditLogRepository.findByAccion(accion, pageable);

        } else if (fecha != null) {
            LocalDateTime start = fecha.atStartOfDay();
            LocalDateTime end = fecha.atTime(LocalTime.MAX);
            logs = auditLogRepository.findByFechaBetween(start, end, pageable);

        } else {
            logs = auditLogRepository.findAll(pageable);
        }

        return ResponseEntity.ok(logs);
    }
}