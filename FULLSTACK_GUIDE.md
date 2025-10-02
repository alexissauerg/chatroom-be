# Chatroom Full Stack Application

Sistema de chat en tiempo real con autenticación, construido con Spring Boot (backend) y React (frontend).

## 📋 Índice

- [Arquitectura](#arquitectura)
- [Tecnologías](#tecnologías)
- [Configuración Rápida](#configuración-rápida)
- [Backend](#backend)
- [Frontend](#frontend)
- [Despliegue](#despliegue)

## 🏗️ Arquitectura

```
chatroom/
├── src/                    # Backend (Spring Boot)
│   ├── main/
│   │   ├── java/
│   │   │   └── com/alexis/chatroom/
│   │   │       ├── config/        # Configuraciones (Security, WebSocket, CORS)
│   │   │       ├── controller/    # REST Controllers
│   │   │       ├── dto/           # Data Transfer Objects
│   │   │       ├── entity/        # JPA Entities
│   │   │       ├── repository/    # Spring Data JPA Repositories
│   │   │       ├── security/      # JWT & Security
│   │   │       ├── service/       # Business Logic
│   │   │       └── exception/     # Custom Exceptions
│   │   └── resources/
│   │       └── application.properties
│   └── test/              # Backend Tests
│
└── frontend/              # Frontend (React + TypeScript)
    ├── src/
    │   ├── components/    # React Components
    │   ├── context/       # React Context (Auth)
    │   ├── pages/         # Page Components (Login, Register, Chat)
    │   ├── services/      # API Services
    │   ├── styles/        # SCSS Styles
    │   └── types/         # TypeScript Types
    └── public/
```

## 🛠️ Tecnologías

### Backend
- **Spring Boot 3.3.5** - Framework
- **Spring Security** - Autenticación y autorización
- **JWT** - Token-based authentication
- **PostgreSQL** - Base de datos principal
- **H2** - Base de datos para tests
- **WebSocket + STOMP** - Mensajería en tiempo real
- **Swagger/OpenAPI** - Documentación API

### Frontend
- **React 18** - UI Library
- **TypeScript** - Type safety
- **Vite** - Build tool
- **React Router** - Routing
- **STOMP.js** - WebSocket client
- **Axios** - HTTP client
- **SCSS** - Styling

## ⚡ Configuración Rápida

### Prerrequisitos
- Java 17+
- Node.js 18+
- PostgreSQL 13+
- Gradle 8.x

### 1. Configurar Base de Datos

```bash
# Instalar PostgreSQL
# Crear base de datos
psql -U postgres
CREATE DATABASE chatroom;
\q
```

### 2. Configurar Backend

```bash
# Navegar al directorio raíz
cd chatroom

# Configurar credenciales de PostgreSQL (opcional)
# Editar src/main/resources/application.properties

# Ejecutar tests (usan H2)
.\gradlew test

# Iniciar backend
.\gradlew bootRun
```

Backend corriendo en: `http://localhost:8080`
Swagger UI: `http://localhost:8080/swagger-ui.html`

### 3. Configurar Frontend

```bash
# Navegar al directorio frontend
cd frontend

# Instalar dependencias
npm install

# Iniciar frontend
npm run dev
```

Frontend corriendo en: `http://localhost:3000`

## 🔧 Backend

### Endpoints API

#### Autenticación
```
POST /api/auth/register
POST /api/auth/login
```

#### Chat (requiere autenticación)
```
GET  /api/chat/messages?limit=50
POST /api/chat/messages
```

#### WebSocket
```
CONNECT /ws
SUBSCRIBE /topic/messages
```

### Configuración

**Producción** (`application.properties`):
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/chatroom
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.jpa.hibernate.ddl-auto=update
```

**Tests** (`application-test.properties`):
```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=create-drop
```

### Seguridad

- JWT tokens para autenticación
- Passwords hasheados con BCrypt
- CORS configurado para localhost:3000
- Endpoints públicos: `/api/auth/**`, `/ws/**`
- Endpoints protegidos: `/api/chat/**`

### Testing

```bash
# Ejecutar todos los tests
.\gradlew test

# Tests con reporte
.\gradlew test --tests "*"

# Ver reporte HTML
# build/reports/tests/test/index.html
```

## 🎨 Frontend

### Páginas

1. **Login** (`/login`)
   - Formulario de inicio de sesión
   - Link a registro

2. **Register** (`/register`)
   - Formulario de registro
   - Validación de contraseñas
   - Link a login

3. **Chat** (`/chat`)
   - Lista de mensajes
   - Input para nuevo mensaje
   - Indicador de conexión
   - Auto-scroll
   - Botón de logout

### Rutas Protegidas

El componente `ProtectedRoute` verifica autenticación:
- Si no autenticado → Redirige a `/login`
- Si autenticado → Renderiza el componente

### Estado Global

**AuthContext** provee:
- `user`: Usuario actual
- `token`: JWT token
- `login()`: Función de login
- `register()`: Función de registro
- `logout()`: Función de logout
- `isAuthenticated`: Boolean

### Comunicación WebSocket

```typescript
// Conexión
const client = new Client({
  webSocketFactory: () => new SockJS('http://localhost:8080/ws'),
  onConnect: () => {
    // Suscribirse a mensajes
    client.subscribe('/topic/messages', (message) => {
      const msg = JSON.parse(message.body);
      // Actualizar UI
    });
  }
});

client.activate();
```

### Estilos

- Variables SCSS centralizadas
- Diseño responsive
- Animaciones suaves
- Gradientes modernos
- Sistema de colores consistente

## 🚀 Despliegue

### Backend

#### Con Docker
```dockerfile
FROM eclipse-temurin:17-jdk-alpine
COPY build/libs/*.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

```bash
.\gradlew build
docker build -t chatroom-backend .
docker run -p 8080:8080 chatroom-backend
```

#### Variables de Entorno
```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/chatroom
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=secret
JWT_SECRET=your-secret-key
```

### Frontend

```bash
# Build de producción
cd frontend
npm run build

# Los archivos están en: frontend/dist/
# Deploy a Netlify, Vercel, etc.
```

#### Variables de Entorno (.env)
```env
VITE_API_URL=https://api.tudominio.com
```

## 📊 Flujo de Datos

### Login/Register
```
Frontend → POST /api/auth/login 
        → Backend valida credenciales
        → Backend genera JWT
        → Frontend almacena token en localStorage
        → Redirección a /chat
```

### Enviar Mensaje
```
Frontend → POST /api/chat/messages (con JWT)
        → Backend valida token
        → Backend guarda mensaje en DB
        → Backend emite mensaje por WebSocket
        → Todos los clientes conectados reciben el mensaje
```

### Recibir Mensajes
```
Frontend conecta a WebSocket /ws
Frontend se suscribe a /topic/messages
Backend emite mensaje nuevo
Frontend recibe y actualiza UI
```

## 🔐 Seguridad

### Backend
- JWT con secret configurable
- Password hashing con BCrypt
- CSRF deshabilitado para API REST
- CORS configurado para orígenes específicos
- Sesiones stateless

### Frontend
- Token almacenado en localStorage
- Auto-attach token a requests
- Redirección si token inválido
- Validación de formularios
- No almacenar passwords

## 🧪 Testing

### Backend
```bash
# Unit tests
.\gradlew test --tests "*Test"

# Integration tests
.\gradlew test --tests "*IntegrationTest"

# Con coverage
.\gradlew test jacocoTestReport
```

### Frontend
```bash
# ESLint
npm run lint

# Build test
npm run build
```

## 📝 Notas Importantes

1. **CORS**: El backend permite requests desde `http://localhost:3000`
2. **WebSocket**: Usa SockJS para fallback si WebSocket no está disponible
3. **Base de Datos**: Los tests usan H2, producción usa PostgreSQL
4. **Tokens**: JWT expira en 24 horas (configurable)
5. **IDs**: En producción PostgreSQL usa BIGSERIAL, en tests H2 usa auto-increment

## 🐛 Troubleshooting

### Backend no conecta a PostgreSQL
- Verificar que PostgreSQL esté corriendo
- Verificar credenciales en `application.properties`
- Verificar que la base de datos `chatroom` exista

### Frontend no conecta al backend
- Verificar que backend esté en puerto 8080
- Verificar configuración de proxy en `vite.config.ts`
- Revisar consola del navegador para errores CORS

### WebSocket no conecta
- Verificar endpoint `/ws` en backend
- Verificar que el token JWT sea válido
- Revisar configuración de WebSocket en backend

### Tests fallan
- Verificar que todos los tests tengan `@ActiveProfiles("test")`
- Limpiar y rebuild: `.\gradlew clean build`
- H2 no requiere instalación

## 📚 Recursos

- [Spring Boot Docs](https://spring.io/projects/spring-boot)
- [React Docs](https://react.dev/)
- [STOMP Protocol](https://stomp.github.io/)
- [PostgreSQL Docs](https://www.postgresql.org/docs/)

## 📄 Licencia

MIT License - Ver archivo LICENSE para más detalles.
