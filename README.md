# 🐾 Spa Mascotas - Backend API

API RESTful para la gestión de un spa de mascotas con autenticación JWT, 2FA, OAuth2 (Google), auditoría y gestión de usuarios por roles.

## 🚀 Tecnologías

- Java 17+
- Spring Boot 3.x
- Spring Security + JWT
- Spring Data JPA (Hibernate)
- PostgreSQL / MySQL
- Spring Mail (SMTP)
- OAuth2 Client (Google)
- TOTP (2FA)
- Lombok

## 📦 Requisitos Previos

- JDK 17 o superior
- Maven 3.8+
- PostgreSQL (u otra BD)
- Cuenta de Gmail para emails
- Cuenta de Google Cloud para OAuth2 (opcional)

## ⚙️ Configuración

### 1. Clonar el repositorio

```bash
git clone https://github.com/jafernandez22/Proyecto-Spa-Mascotas-b.git
cd Proyecto-Spa-Mascotas-b

### 2.Configurar application.properties
Edita src/main/resources/application.properties:

# ================ SERVIDOR ================
server.port=8080

# ================ BASE DE DATOS ================
spring.datasource.url=jdbc:postgresql://localhost:5432/spamascotas_db
spring.datasource.username=tu_usuario
spring.datasource.password=tu_contraseña
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# ================ JWT ================
# Generar con: openssl rand -hex 32
jwt.secret=REEMPLAZAR_CON_SECRETO_DE_32_CARACTERES_O_MAS

# ================ CORREO (activación y códigos) ================
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=tu_correo@gmail.com
spring.mail.password=tu_contraseña_de_aplicacion_google
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# ================ URL DEL FRONTEND ================
app.base-url=http://localhost:5173

# ================ OAUTH2 GOOGLE (callback) ================
app.oauth2.redirect-uri=http://localhost:5173/oauth2/callback

# ================ CORS (orígenes permitidos) ================
app.cors.allowed-origins=http://localhost:5173,http://localhost:3000

# ================ OAUTH2 GOOGLE - CREDENCIALES ================
spring.security.oauth2.client.registration.google.client-id=TU_CLIENT_ID_DE_GOOGLE
spring.security.oauth2.client.registration.google.client-secret=TU_CLIENT_SECRET_DE_GOOGLE
spring.security.oauth2.client.registration.google.scope=email,profile

# ================ LOGGING ================
logging.level.com.example.spamascotas=DEBUG

### 3. Configurar la Base de Datos
Crear la base de datos (PostgreSQL):
CREATE DATABASE spamascotas_db;

Insertar roles obligatorios:
INSERT INTO roles (nombre) VALUES 
('ADMIN'),
('RECEPCION'),
('GROOMER'),
('CLIENTE');

Crear usuario ADMIN inicial:
