# Migración de MongoDB a PostgreSQL/H2

## Resumen de Cambios

El proyecto ha sido migrado de MongoDB a una arquitectura basada en SQL:
- **Producción**: PostgreSQL
- **Tests**: H2 (base de datos en memoria)

## Cambios Realizados

### 1. Dependencias (`build.gradle`)
- ✅ Reemplazado `spring-boot-starter-data-mongodb` por `spring-boot-starter-data-jpa`
- ✅ Agregado driver de PostgreSQL
- ✅ Agregado H2 para tests
- ✅ Eliminado Embedded MongoDB

### 2. Entidades
- ✅ Convertido `@Document` a `@Entity` con anotaciones JPA
- ✅ Cambiado ID de `String` a `Long` con generación automática
- ✅ Agregadas restricciones de columna apropiadas

### 3. Repositorios
- ✅ Cambiado de `MongoRepository` a `JpaRepository`
- ✅ Mantenidos métodos de consulta personalizados (Spring Data JPA los soporta)

### 4. Configuración

#### Producción (`application.properties`)
```properties
# PostgreSQL Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/chatroom
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA Configuration
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update
```

#### Tests (`application-test.properties`)
```properties
# H2 Database Configuration for Tests
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# JPA Configuration for Tests
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
```

## Requisitos para Ejecutar

### 1. Instalar PostgreSQL

**Windows:**
- Descargar desde https://www.postgresql.org/download/windows/
- Instalar con usuario `postgres` y contraseña `postgres` (o cambiar en `application.properties`)

**Linux/Mac:**
```bash
# Ubuntu/Debian
sudo apt-get install postgresql

# macOS
brew install postgresql
```

### 2. Crear Base de Datos

```bash
# Conectarse a PostgreSQL
psql -U postgres

# Crear base de datos
CREATE DATABASE chatroom;

# Salir
\q
```

### 3. Configurar Credenciales (si es necesario)

Editar `src/main/resources/application.properties`:
```properties
spring.datasource.username=tu_usuario
spring.datasource.password=tu_contraseña
```

## Ejecutar el Proyecto

### Desarrollo
```bash
.\gradlew bootRun
```

### Tests (usan H2, no requieren PostgreSQL)
```bash
.\gradlew test
```

### Build
```bash
.\gradlew build
```

## Notas Importantes

1. **Migración de Datos**: Si tenías datos en MongoDB, necesitarás migrarlos manualmente a PostgreSQL.

2. **Esquema Auto-generado**: La configuración `spring.jpa.hibernate.ddl-auto=update` crea automáticamente las tablas. En producción, considera usar `validate` y manejar migraciones con Flyway o Liquibase.

3. **Tests Independientes**: Los tests usan H2 en memoria, por lo que no afectan tu base de datos PostgreSQL de producción.

4. **Columna User**: La entidad `Message` mapea el campo `user` a la columna `username` en la base de datos para evitar conflictos con palabras reservadas SQL.

## Estructura de Tablas

### users
```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL
);
```

### messages
```sql
CREATE TABLE messages (
    id BIGSERIAL PRIMARY KEY,
    date TIMESTAMP NOT NULL,
    username VARCHAR(255) NOT NULL,
    content VARCHAR(1000) NOT NULL
);
```

## Troubleshooting

### Error: Connection refused
- Verificar que PostgreSQL esté corriendo: `sudo systemctl status postgresql` (Linux) o verificar servicios en Windows
- Verificar puerto: PostgreSQL usa el puerto 5432 por defecto

### Error: database "chatroom" does not exist
- Crear la base de datos manualmente como se indica arriba

### Tests fallan
- Asegurarse que todos los tests tengan `@ActiveProfiles("test")`
- H2 no requiere instalación, está embebido
