package com.example.spamascotas.service;

import dev.samstevens.totp.code.CodeGenerator;
import dev.samstevens.totp.code.DefaultCodeGenerator;
import dev.samstevens.totp.code.DefaultCodeVerifier;
import dev.samstevens.totp.code.HashingAlgorithm;
import dev.samstevens.totp.qr.QrData;
import dev.samstevens.totp.qr.QrGenerator;
import dev.samstevens.totp.qr.ZxingPngQrGenerator;
import dev.samstevens.totp.secret.DefaultSecretGenerator;
import dev.samstevens.totp.secret.SecretGenerator;
import dev.samstevens.totp.time.SystemTimeProvider;
import dev.samstevens.totp.time.TimeProvider;
import org.springframework.stereotype.Service;

import java.util.Base64;

@Service
public class TotpService {

    private final SecretGenerator secretGenerator = new DefaultSecretGenerator();
    private final CodeGenerator codeGenerator = new DefaultCodeGenerator(HashingAlgorithm.SHA1, 6);
    private final TimeProvider timeProvider = new SystemTimeProvider();
    private final DefaultCodeVerifier codeVerifier;
    private final QrGenerator qrGenerator = new ZxingPngQrGenerator();

    public TotpService() {
        this.codeVerifier = new DefaultCodeVerifier(codeGenerator, timeProvider);
    }

    public String generarSecret() {
        return secretGenerator.generate();
    }

    /**
     * Genera el código QR como imagen en formato data:image/png;base64
     * para mostrar directamente en el frontend
     */
    public String generarQrCodeUri(String secret, String email) {
        try {
            QrData data = new QrData.Builder()
                    .label("Spa Mascotas - " + email)
                    .secret(secret)
                    .issuer("Spa Mascotas")
                    .algorithm(HashingAlgorithm.SHA1)
                    .digits(6)
                    .period(30)
                    .build();

            // generate() devuelve byte[], hay que convertirlo a Base64
            byte[] qrCodeBytes = qrGenerator.generate(data);
            String qrCodeBase64 = Base64.getEncoder().encodeToString(qrCodeBytes);

            // Devolver como data URI para usar en <img src="...">
            return "data:image/png;base64," + qrCodeBase64;

        } catch (Exception e) {
            throw new RuntimeException("Error generando QR code", e);
        }
    }

    /**
     * Genera la URL de configuración para Google Authenticator (otra forma)
     * Esta es una alternativa que no requiere generar la imagen QR
     */
    public String generarUrlConfiguracion(String secret, String email) {
        return String.format(
                "otpauth://totp/Spa%%20Mascotas:%s?secret=%s&issuer=Spa%%20Mascotas&algorithm=SHA1&digits=6&period=30",
                email, secret
        );
    }

    public boolean verificarCodigo(String secret, String codigo) {
        if (secret == null || codigo == null || codigo.isBlank()) {
            return false;
        }
        try {
            return codeVerifier.isValidCode(secret, codigo);
        } catch (Exception e) {
            return false;
        }
    }
}