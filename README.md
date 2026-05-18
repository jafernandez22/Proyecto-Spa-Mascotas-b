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
```
### 2.Configurar application.properties
Edita src/main/resources/application.properties:

```bash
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
```

### 3. Configurar la Base de Datos
Crear la base de datos (PostgreSQL):

```sql
CREATE DATABASE spamascotas_db;
```
Insertar roles obligatorios:
```sql
INSERT INTO roles (nombre) VALUES 
('ADMIN'),
('RECEPCION'),
('GROOMER'),
('CLIENTE');
```
Crear usuario ADMIN inicial:
```sql
-- La contraseña debe estar encriptada con BCrypt
-- Para generar: https://bcrypt-generator.com/
-- Ejemplo para "Admin123!"
INSERT INTO usuarios (
    nombre, email, password_hash, rol_id, activo, provider, 
    email_verificado, two_factor_enabled, eliminado
) VALUES (
    'Administrador', 
    'admin@spamascotas.com', 
    '$2a$12$KIXBzG5qZJqZJqZJqZJqZu',  -- ← REEMPLAZAR
    (SELECT id FROM roles WHERE nombre = 'ADMIN'),
    true, 'LOCAL', true, false, false
);
```
## 🔐 Configuración de Servicios Externos
### 📧 Correo Electrónico (Gmail)

1. Activar Verificación en dos pasos en tu cuenta Gmail
2. Generar una Contraseña de aplicación:
    * Ve a tu cuenta Google → Seguridad → Contraseñas de aplicaciones
    * Selecciona "Correo" y "Otro (nombre personalizado)"
    * Copia la contraseña de 16 dígitos generada
3. Usar esa contraseña aqui:
 ```bash
 spring.mail.password="tu_contraseña_de_aplicacion_google"
```
Sustituye: tu_contraseña_de_aplicacion_google

## 🔑 OAuth2 Google (Login con Google)
1. Ve a Google Cloud Console
2. Crear un nuevo proyecto o seleccionar uno existente
3. Ir a API y Servicios → Credenciales
4. Crear un ID de cliente OAuth 2.0:

   * Tipo de aplicación: Aplicación web
   * Nombre: Spa Mascotas
   * URI de redirección autorizados: http://localhost:5173/oauth2/callback

5. Copiar el ID de cliente y Secreto de cliente. Pegarlos en las propiedades correspondientes:
```bash
spring.security.oauth2.client.registration.google.client-id=TU_CLIENT_ID_DE_GOOGLE
spring.security.oauth2.client.registration.google.client-secret=TU_CLIENT_SECRET_DE_GOOGLE
```
## ▶️ Ejecución
```bash
# Compilar
mvn clean package

# Ejecutar
mvn spring-boot:run

# O con JAR
java -jar target/spamascotas-0.0.1-SNAPSHOT.jar
```
El backend estará disponible en: http://localhost:8080

## 🔗 Frontend Asociado

Repositorio del Frontend: https://github.com/jafernandez22/Projecto-spamascotas-f
