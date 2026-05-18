package com.example.spamascotas.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private static final String CLAIM_TIPO = "tipo";
    private static final String CLAIM_ROL = "rol";

    @Value("${jwt.secret}")
    private String secret;

    // 30 minutos para sesión
    private static final long SESSION_EXPIRATION_MS = 30L * 60 * 1000;
    // 15 minutos para activación
    private static final long ACTIVATION_EXPIRATION_MS = 15L * 60 * 1000;

    // ─── Tokens de Sesión ──────────────────────────────────────────────

    public String generarTokenSesion(String email, String rol) {
        String jti = UUID.randomUUID().toString();
        return Jwts.builder()
                .setSubject(email)
                .claim(CLAIM_TIPO, "AUTH")
                .claim(CLAIM_ROL, rol)
                .setId(jti)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + SESSION_EXPIRATION_MS))
                .signWith(getKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // ─── Tokens de Activación ──────────────────────────────────────────

    public String generarTokenActivacion(String email) {
        return Jwts.builder()
                .setSubject(email)
                .claim(CLAIM_TIPO, "ACTIVATION")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + ACTIVATION_EXPIRATION_MS))
                .signWith(getKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // ─── Extracción ────────────────────────────────────────────────────

    public String extraerEmail(String token) {
        return getClaims(token).getSubject();
    }

    public String extraerJti(String token) {
        return getClaims(token).getId();
    }

    public String extraerRol(String token) {
        return getClaims(token).get(CLAIM_ROL, String.class);
    }

    public String extraerTipo(String token) {
        return getClaims(token).get(CLAIM_TIPO, String.class);
    }

    // ─── Validación ────────────────────────────────────────────────────

    public boolean esTokenSesionValido(String token) {
        try {
            Claims claims = getClaims(token);
            return "AUTH".equals(claims.get(CLAIM_TIPO, String.class)) &&
                    !claims.getExpiration().before(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public boolean esTokenActivacionValido(String token) {
        try {
            Claims claims = getClaims(token);
            return "ACTIVATION".equals(claims.get(CLAIM_TIPO, String.class)) &&
                    !claims.getExpiration().before(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // ─── Métodos privados ─────────────────────────────────────────────

    private Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Key getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
}