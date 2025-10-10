# AREP - Secure Aplication Design

## Descripción del Taller

Aplicación web segura que implementa una arquitectura de microservicios desplegada en AWS, con frontend asíncrono, backend Spring Boot y proxy reverso Apache con TLS.

## Arquitectura de la Aplicación

### Diagrama de Arquitectura
![](./img/diagramaArquitectura.png)

### Componentes y Relaciones

#### 1. **Frontend (Cliente HTML+JS Asíncrono)**
- **Tecnología**: HTML5, CSS3, JavaScript ES6+
- **Características**:
  - Interfaz asíncrona con Fetch API
  - Manejo de tokens JWT en sessionStorage
  - Comunicación segura vía HTTPS
  - Validación client-side

#### 2. **Apache HTTP Server (Proxy Reverso)**
- **Función**: Terminación SSL y proxy reverso
- **Configuraciones clave**:
  - Virtual Host en puerto 443
  - Redirección HTTP → HTTPS (301)
  - ProxyPass hacia backend Spring
  - Headers de seguridad (HSTS, CSP, X-Frame-Options)

#### 3. **Backend Spring Boot**
- **Tecnología**: Spring Boot 3.5.6, Java 21
- **Características**:
  - API REST con autenticación JWT
  - Hash de contraseñas con BCrypt
  - Configuración CORS
  - Contenerización con Docker

#### 4. **Infraestructura AWS**
- **EC2 Instances**: Separación backend/frontend
- **Security Groups**: Reglas estrictas de entrada/salida
- **VPC**: Comunicación interna privada

## Implementación de Seguridad

### Estrategias de Seguridad Implementadas

#### 1. **TLS/SSL con Let's Encrypt**
```bash
# Obtención de certificado
~/.acme.sh/acme.sh --issue --webroot /var/www/html -d arep-seguridad.duckdns.org
```

- Certificados válidos y automáticamente renovables

- Configuración HTTPS obligatoria

- Cifrado TLS 1.3

#### 2. Autenticación JWT

```java
// Configuración Spring Security
@Bean
public JwtTokenProvider jwtTokenProvider() {
    return new JwtTokenProvider();
}
```

- Tokens firmados con clave secreta

- Expiración configurada

- Validación de integridad

#### 3. Hash de Contraseñas

```java
// Encriptación BCrypt
passwordEncoder.encode(rawPassword);
```

- Algoritmo BCrypt con salt

- Resistente a ataques de fuerza bruta

- Sin almacenamiento en texto plano

## Instrucciones de Despliegue

### Prerrequisitos

- Cuenta AWS con acceso EC2

- Docker Hub account (para imágenes)

- Dominio DuckDNS configurado

#### Paso 1: Despliegue del Backend

**1.1. Lanzar Instancia EC2 Backend**

```bash
# Security Group: Permitir SSH (22) y 8080 (solo desde Apache)
docker run -d --name arep \
  -e JWT_SECRET="clave-secreta-base64" \
  -p 8080:8080 \
  --restart unless-stopped \
  jac0obo8/arep:latest
```

**1.2. Verificar Backend**
```bash
curl http://localhost:8080/api/public/ping
# Respuesta esperada: pong
```

#### Paso 2: Configuración de Apache y TLS**

**2.1. Instalar y Configurar Apache**

```bash
# Instalar Apache en EC2
sudo yum install -y httpd mod_ssl
sudo systemctl start httpd
sudo systemctl enable httpd
```

**2.2. Configurar DuckDNS**

```bash
curl "https://www.duckdns.org/update?domains=arep-seguridad&token=TOKEN&ip="
```

**2.3. Obtener Certificado Let's Encrypt**

```bash
curl https://get.acme.sh | sh
export PATH="$HOME/.acme.sh:$PATH"
~/.acme.sh/acme.sh --set-default-ca --server letsencrypt
~/.acme.sh/acme.sh --issue --webroot /var/www/html -d arep-seguridad.duckdns.org
```

**2.4. Configurar Virtual Host**
```apache
<VirtualHost *:443>
    ServerName arep-seguridad.duckdns.org
    SSLEngine on
    SSLCertificateFile /etc/letsencrypt/live/arep-seguridad.duckdns.org/fullchain.pem
    SSLCertificateKeyFile /etc/letsencrypt/live/arep-seguridad.duckdns.org/privkey.pem
    
    ProxyPreserveHost On
    ProxyPass /api/ http://[BACKEND_PRIVATE_IP]:8080/api/
    ProxyPassReverse /api/ http://[BACKEND_PRIVATE_IP]:8080/api/
</VirtualHost>
```

#### Paso 3: Despliegue del Frontend

```bash
# Copiar archivos estáticos a /var/www/html/
sudo cp -r frontend/* /var/www/html/
```

## Configuración de Security Groups

### Backend Security Group

```yaml
Inbound:
  - SSH: My IP
  - Custom TCP 8080: Apache SG
Outbound:
  - All Traffic: 0.0.0.0/0
```

### Apache Security Group

```yaml
Inbound:
  - SSH: My IP
  - HTTP: 0.0.0.0/0
  - HTTPS: 0.0.0.0/0
Outbound:
  - Custom TCP 8080: Backend SG
```

## Pruebas y Validación

### Pruebas de Funcionalidad

**Endpoint Público:**

```bash
curl https://arep-seguridad.duckdns.org/api/public/ping
```

![](./img/imagen2.png)

**Registro de Usuario:**

```bash
curl -X POST https://arep-seguridad.duckdns.org/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"test","email":"test@test.com","password":"testpass"}'
```

![](./img/imagen1.png)

**Login y JWT:**

```bash
curl -X POST https://arep-seguridad.duckdns.org/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"testpass"}'
```

![](./img/imagen3.png)

## Demo

En esta demo se muestra el despliegue de la aplicación y las caracteristicas relacionadas a la seguridad haciendo uso de herramientas como TLS y JWT: 

https://youtu.be/jB-mS29VuN4

## Autor

Andrés Jacobo Sepúlveda
