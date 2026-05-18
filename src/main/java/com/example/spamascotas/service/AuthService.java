package com.example.spamascotas.service;

import com.example.spamascotas.dto.request.AuthRequest;
import com.example.spamascotas.dto.request.RegisterClienteRequest;
import com.example.spamascotas.dto.request.RegisterPersonalRequest;
import com.example.spamascotas.dto.response.AuthResponse;
import com.example.spamascotas.dto.response.PasswordStrengthResponse;
import com.example.spamascotas.exception.*;
import com.example.spamascotas.model.*;
import com.example.spamascotas.repository.*;
import com.example.spamascotas.util.HttpUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int MAX_INTENTOS_FALLIDOS = 5;
    private static final int MINUTOS_BLOQUEO = 15;

    @Value("${app.base-url}")
    private String baseUrl;

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final ActivationTokenRepository activationTokenRepository;
    private final SesionService sesionService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;
    private final AuditService auditService;
    private final TotpService totpService;
    private final PasswordValidationService passwordValidationService;
    private final VerificationCodeRepository verificationCodeRepository;

    // ═══════════════════════════════════════════════════════════════════════
    // LOGIN
    // ═══════════════════════════════════════════════════════════════════════

    @Transactional(noRollbackFor = CredencialesInvalidasException.class)
    public AuthResponse login(AuthRequest request, HttpServletRequest httpRequest) {
        String ip = HttpUtils.getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");

        Usuario usuario = usuarioRepository
                .findByEmailAndEliminadoFalse(request.getEmail())
                .orElseThrow(() -> {
                    auditService.registrar("LOGIN_FALLIDO",
                            "Email no encontrado: " + request.getEmail(), ip, userAgent);
                    return new CredencialesInvalidasException();
                });

        // Verificar cuenta activa
        if (!usuario.getActivo()) {
            auditService.registrar(usuario.getId(), usuario.getRol().getNombre(),
                    "LOGIN_CUENTA_INACTIVA", "Cuenta no activada", ip, userAgent);
            throw new CuentaNoActivadaException();
        }

        // Verificar bloqueo - si expiró, resetear contador
        if (usuario.getBloqueadoHasta() != null && usuario.getBloqueadoHasta().isBefore(LocalDateTime.now())) {
            usuario.setIntentosFallidos(0);
            usuario.setBloqueadoHasta(null);
            usuarioRepository.save(usuario);
        }

        if (estaBloqueado(usuario)) {
            auditService.registrar(usuario.getId(), usuario.getRol().getNombre(),
                    "LOGIN_BLOQUEADO", "Bloqueado hasta: " + usuario.getBloqueadoHasta(), ip, userAgent);
            throw new CuentaBloqueadaException(usuario.getBloqueadoHasta());
        }

        // Verificar contraseña
        if (!passwordEncoder.matches(request.getPassword(), usuario.getPasswordHash())) {
            registrarIntentoFallido(usuario, ip, userAgent);
            throw new CredencialesInvalidasException();
        }

        // 2FA para ADMIN
        if (Rol.ADMIN.equals(usuario.getRol().getNombre()) && usuario.getTwoFactorEnabled() != null && usuario.getTwoFactorEnabled()) {
            if (request.getCodigoTotp() == null || request.getCodigoTotp().isBlank()) {
                auditService.registrar(usuario.getId(), usuario.getRol().getNombre(),
                        "LOGIN_2FA_REQUERIDO", "Código TOTP requerido", ip, userAgent);
                return AuthResponse.requiere2FA();
            }

            if (!totpService.verificarCodigo(usuario.getTwoFactorSecret(), request.getCodigoTotp())) {
                auditService.registrar(usuario.getId(), usuario.getRol().getNombre(),
                        "LOGIN_2FA_FALLIDO", "Código TOTP inválido", ip, userAgent);
                throw new CodigoTotpInvalidoException();
            }
        }

        // Login exitoso
        return procesarLoginExitoso(usuario, ip, userAgent);
    }

    private AuthResponse procesarLoginExitoso(Usuario usuario, String ip, String userAgent) {
        // Resetear intentos fallidos
        usuario.setIntentosFallidos(0);
        usuario.setBloqueadoHasta(null);
        usuario.setUltimoAcceso(LocalDateTime.now());
        usuarioRepository.save(usuario);

        // Generar token
        String token = jwtService.generarTokenSesion(usuario.getEmail(), usuario.getRol().getNombre());

        // Registrar sesión
        sesionService.crearSesion(
                jwtService.extraerJti(token),
                token,
                usuario,
                ip,
                userAgent
        );

        // Auditoría
        auditService.registrar(usuario.getId(), usuario.getRol().getNombre(),
                "LOGIN_EXITOSO", null, ip, userAgent);

        return AuthResponse.conToken(token, usuario);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // MEDIDOR DE FORTALEZA
    // ═══════════════════════════════════════════════════════════════════════

    public PasswordStrengthResponse calcularFortaleza(String password) {
        return PasswordStrengthResponse.from(passwordValidationService.calcularFortaleza(password));
    }

    // ═══════════════════════════════════════════════════════════════════════
    // REGISTRO DE CLIENTE (auto-registro)
    // ═══════════════════════════════════════════════════════════════════════

    @Transactional
    public void registrarCliente(RegisterClienteRequest request, HttpServletRequest httpRequest) {
        String ip = HttpUtils.getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");

        // Validar email único
        if (usuarioRepository.existsByEmailAndEliminadoFalse(request.getEmail())) {
            auditService.registrar("REGISTRO_FALLIDO",
                    "Email duplicado: " + request.getEmail(), ip, userAgent);
            throw new EmailDuplicadoException();
        }

        if (!passwordValidationService.isValid(request.getPassword())) {
            throw new IllegalArgumentException("La contraseña no cumple los requisitos de seguridad");
        }

        // Buscar rol CLIENTE
        Rol rol = rolRepository.findByNombre(Rol.CLIENTE)
                .orElseThrow(() -> new IllegalStateException("Rol CLIENTE no encontrado"));

        // Crear usuario
        Usuario usuario = new Usuario();
        usuario.setEmail(request.getEmail());
        usuario.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        usuario.setNombre(request.getNombre());
        usuario.setTelefono(request.getTelefono());
        usuario.setCi(request.getCi());
        usuario.setDireccion(request.getDireccion());
        usuario.setActivo(false);
        usuario.setEmailVerificado(false);
        usuario.setProvider("LOCAL");
        usuario.setRol(rol);
        usuario.setTwoFactorEnabled(false);

        usuarioRepository.save(usuario);

        enviarTokenActivacion(usuario);

        auditService.registrar(usuario.getId(), Rol.CLIENTE,
                "REGISTRO_CLIENTE", "Email: " + usuario.getEmail(), ip, userAgent);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // REGISTRO DE PERSONAL (solo ADMIN)
    // ═══════════════════════════════════════════════════════════════════════

    @Transactional
    public void registrarPersonal(RegisterPersonalRequest request, HttpServletRequest httpRequest) {
        String ip = HttpUtils.getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");

        // Validar email único
        if (usuarioRepository.existsByEmailAndEliminadoFalse(request.getEmail())) {
            throw new EmailDuplicadoException();
        }

        if (!passwordValidationService.isValid(request.getPassword())) {
            throw new IllegalArgumentException("La contraseña no cumple los requisitos de seguridad");
        }

        // Validar rol permitido
        String nombreRol = request.getRol().toUpperCase();
        if (!nombreRol.equals(Rol.RECEPCION) && !nombreRol.equals(Rol.GROOMER)) {
            throw new RolNoPermitidoException("Solo se puede crear personal con rol RECEPCION o GROOMER");
        }

        Rol rol = rolRepository.findByNombre(nombreRol)
                .orElseThrow(() -> new IllegalStateException("Rol no encontrado"));

        // Crear usuario
        Usuario usuario = new Usuario();
        usuario.setEmail(request.getEmail());
        usuario.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        usuario.setNombre(request.getNombre());
        usuario.setTelefono(request.getTelefono());
        usuario.setCi(request.getCi());
        usuario.setDireccion(request.getDireccion());
        usuario.setActivo(true);  // Activado directamente por admin
        usuario.setEmailVerificado(true);
        usuario.setProvider("LOCAL");
        usuario.setRol(rol);
        usuario.setTwoFactorEnabled(false);

        if (nombreRol.equals(Rol.GROOMER)) {
            usuario.setEspecialidad(request.getEspecialidad());
            usuario.setTurno(request.getTurno());
        }

        usuarioRepository.save(usuario);

        auditService.registrar(usuario.getId(), nombreRol,
                "CREACION_PERSONAL", "Creado por admin. Email: " + usuario.getEmail(), ip, userAgent);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ACTIVACIÓN DE CUENTA
    // ═══════════════════════════════════════════════════════════════════════

    @Transactional
    public void activarCuenta(String token, HttpServletRequest httpRequest) {
        String ip = HttpUtils.getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");

        // Validar token
        if (!jwtService.esTokenActivacionValido(token)) {
            auditService.registrar("ACTIVACION_FALLIDA",
                    "Token inválido o expirado", ip, userAgent);
            throw new TokenInvalidoException("El link de activación es inválido o ha expirado");
        }

        // Buscar en BD
        ActivationToken activationToken = activationTokenRepository
                .findByToken(token)
                .orElseThrow(() -> new TokenInvalidoException("Token no encontrado"));

        if (activationToken.getUsado()) {
            throw new TokenInvalidoException("Este link ya fue utilizado");
        }

        if (activationToken.isExpirado()) {
            throw new TokenInvalidoException("El token ha expirado");
        }

        // Activar usuario
        Usuario usuario = activationToken.getUsuario();
        usuario.setActivo(true);
        usuario.setEmailVerificado(true);
        usuarioRepository.save(usuario);

        activationToken.setUsado(true);
        activationTokenRepository.save(activationToken);

        auditService.registrar(usuario.getId(), usuario.getRol().getNombre(),
                "CUENTA_ACTIVADA", "Email verificado", ip, userAgent);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // LOGOUT
    // ═══════════════════════════════════════════════════════════════════════

    @Transactional
    public void logout(String token, HttpServletRequest httpRequest) {
        String ip = HttpUtils.getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");

        String jti = jwtService.extraerJti(token);
        String email = jwtService.extraerEmail(token);

        sesionService.invalidarSesion(jti);

        usuarioRepository.findByEmailAndEliminadoFalse(email).ifPresent(usuario ->
            auditService.registrar(usuario.getId(), usuario.getRol().getNombre(),
                    "LOGOUT", null, ip, userAgent)
        );
    }

    // ═══════════════════════════════════════════════════════════════════════
    // OAUTH2 (Google)
    // ═══════════════════════════════════════════════════════════════════════

    @Transactional
    public Usuario procesarOAuth2User(String email, String nombre, String providerId, String ip) {
        return usuarioRepository.findByEmailAndEliminadoFalse(email)
                .map(usuario -> {
                    // Usuario existente, actualizar provider si es necesario
                    if (usuario.getProvider() == null || "LOCAL".equals(usuario.getProvider())) {
                        usuario.setProvider("GOOGLE");
                        usuario.setProviderId(providerId);
                        usuarioRepository.save(usuario);
                    }
                    return usuario;
                })
                .orElseGet(() -> {
                    // Crear nuevo usuario con Google
                    Rol rol = rolRepository.findByNombre(Rol.CLIENTE)
                            .orElseThrow(() -> new IllegalStateException("Rol CLIENTE no encontrado"));

                    Usuario nuevoUsuario = new Usuario();
                    nuevoUsuario.setEmail(email);
                    nuevoUsuario.setNombre(nombre != null ? nombre : email.split("@")[0]);
                    nuevoUsuario.setActivo(true);
                    nuevoUsuario.setEmailVerificado(true);
                    nuevoUsuario.setProvider("GOOGLE");
                    nuevoUsuario.setProviderId(providerId);
                    nuevoUsuario.setRol(rol);
                    nuevoUsuario.setTwoFactorEnabled(false);

                    return usuarioRepository.save(nuevoUsuario);
                });
    }

    // ═══════════════════════════════════════════════════════════════════════
    // MÉTODOS PRIVADOS
    // ═══════════════════════════════════════════════════════════════════════

    private boolean estaBloqueado(Usuario usuario) {
        return usuario.getBloqueadoHasta() != null
                && usuario.getBloqueadoHasta().isAfter(LocalDateTime.now());
    }

    private void registrarIntentoFallido(Usuario usuario, String ip, String userAgent) {
        int nuevosIntentos = usuario.getIntentosFallidos() + 1;
        usuario.setIntentosFallidos(nuevosIntentos);

        if (nuevosIntentos >= MAX_INTENTOS_FALLIDOS) {
            usuario.setBloqueadoHasta(LocalDateTime.now().plusMinutes(MINUTOS_BLOQUEO));
            auditService.registrar(usuario.getId(), usuario.getRol().getNombre(),
                    "CUENTA_BLOQUEADA", "5 intentos fallidos. Bloqueada 15 min", ip, userAgent);
        } else {
            auditService.registrar(usuario.getId(), usuario.getRol().getNombre(),
                    "LOGIN_FALLIDO", "Intento " + nuevosIntentos + "/" + MAX_INTENTOS_FALLIDOS, ip, userAgent);
        }

        usuarioRepository.save(usuario);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ACTIVACIÓN DE CUENTA POR EMAIL
    // ═══════════════════════════════════════════════════════════════════════

    private void enviarTokenActivacion(Usuario usuario) {
        String token = jwtService.generarTokenActivacion(usuario.getEmail());

        ActivationToken at = new ActivationToken();
        at.setToken(token);
        at.setUsuario(usuario);
        at.setExpiracion(LocalDateTime.now().plusMinutes(15));
        activationTokenRepository.save(at);

        emailService.enviarLinkActivacion(usuario.getEmail(), token);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // CÓDIGO DE VERIFICACIÓN (Login por código)
    // ═══════════════════════════════════════════════════════════════════════

    @Transactional
    public void solicitarCodigoLogin(String email) {
        Usuario usuario = usuarioRepository
                .findByEmailAndEliminadoFalse(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        verificationCodeRepository.deleteByEmailAndUsadoFalse(email);

        String codigo = String.format("%06d", new Random().nextInt(999999));

        VerificationCode vc = new VerificationCode();
        vc.setEmail(email);
        vc.setCodigo(codigo);
        vc.setExpiracion(LocalDateTime.now().plusMinutes(5));
        vc.setUsado(false);
        verificationCodeRepository.save(vc);

        emailService.enviarCodigoVerificacion(email, codigo);
    }

    @Transactional
    public AuthResponse loginConCodigo(String email, String codigo, HttpServletRequest httpRequest) {
        String ip = HttpUtils.getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");

        VerificationCode vc = verificationCodeRepository
                .findByEmailAndCodigoAndUsadoFalse(email, codigo)
                .orElseThrow(() -> new RuntimeException("Código inválido"));

        if (vc.isExpirado()) {
            throw new RuntimeException("Código expirado");
        }

        vc.setUsado(true);
        verificationCodeRepository.save(vc);

        Usuario usuario = usuarioRepository
                .findByEmailAndEliminadoFalse(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        usuario.setIntentosFallidos(0);
        usuario.setBloqueadoHasta(null);
        usuario.setUltimoAcceso(LocalDateTime.now());
        usuarioRepository.save(usuario);

        String token = jwtService.generarTokenSesion(usuario.getEmail(), usuario.getRol().getNombre());
        sesionService.crearSesion(jwtService.extraerJti(token), token, usuario, ip, userAgent);

        auditService.registrar(usuario.getId(), usuario.getRol().getNombre(),
                "LOGIN_CON_CODIGO", null, ip, userAgent);

        return AuthResponse.conToken(token, usuario);
    }

    @Transactional
    public void registrarClientePorAdmin(RegisterClienteRequest request, HttpServletRequest httpRequest) {
        String ip = HttpUtils.getClientIp(httpRequest);

        // Validar email único
        if (usuarioRepository.existsByEmailAndEliminadoFalse(request.getEmail())) {
            throw new EmailDuplicadoException();
        }

        if (!passwordValidationService.isValid(request.getPassword())) {
            throw new IllegalArgumentException("La contraseña no cumple los requisitos de seguridad");
        }

        // Buscar rol CLIENTE
        Rol rol = rolRepository.findByNombre(Rol.CLIENTE)
                .orElseThrow(() -> new IllegalStateException("Rol CLIENTE no encontrado"));

        // Crear usuario - ACTIVADO DIRECTAMENTE
        Usuario usuario = new Usuario();
        usuario.setEmail(request.getEmail());
        usuario.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        usuario.setNombre(request.getNombre());
        usuario.setTelefono(request.getTelefono());
        usuario.setCi(request.getCi());
        usuario.setDireccion(request.getDireccion());
        usuario.setActivo(true);           // ← Activado por ADMIN
        usuario.setEmailVerificado(true);  // ← Verificado por ADMIN
        usuario.setProvider("LOCAL");
        usuario.setRol(rol);
        usuario.setTwoFactorEnabled(false);

        usuarioRepository.save(usuario);

        auditService.registrar(usuario.getId(), Rol.CLIENTE,
                "CREACION_CLIENTE_ADMIN", "Email: " + usuario.getEmail(), ip, null);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // OBTENER USUARIO ACTUAL POR TOKEN
    // ═══════════════════════════════════════════════════════════════════════

    public AuthResponse.UserData getCurrentUser(String token) {
        String email = jwtService.extraerEmail(token);
        Usuario usuario = usuarioRepository
                .findByEmailAndEliminadoFalse(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return new AuthResponse.UserData(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getRol().getNombre(),
                usuario.getActivo()
        );
    }
}