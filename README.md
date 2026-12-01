# Sistema de Gestión Veterinaria - API REST

API REST integral desarrollada con **Spring Boot 3**, persistencia en **PostgreSQL**, documentación interactiva con **Swagger / OpenAPI 3** y autenticación stateless mediante **JWT**.

---

## 🏗️ Arquitectura del Proyecto

El sistema modela el dominio de **Veterinaria: Gestión de Mascotas y Citas Médicas**:

1. **Catálogos**:
   - `Owner` (Propietarios / Clientes)
   - `Pet` (Pacientes caninos, felinos, etc.)
2. **Flujo Maestro - Detalle**:
   - `MedicalAppointment` (Maestro: Consulta, fecha, veterinario, diagnóstico, estado, total)
   - `AppointmentDetail` (Detalle: Servicios, medicamentos, dosis, cantidades, precios unitarios y subtotales)
   - **Persistencia en Cascada**: `CascadeType.ALL` y `orphanRemoval = true` para crear, actualizar y remover detalles sincronizadamente desde el objeto maestro.
3. **Seguridad Stateless (JWT)**:
   - Usuarios, roles (`ROLE_USER`, `ROLE_ADMIN`), filtros `JwtAuthenticationFilter`, manejo de 401 Unauthorized y 403 Forbidden.
4. **Documentación Swagger UI**:
   - Acceso en `/swagger-ui.html`
   - Configuración `@SecurityScheme` con botón **Authorize (candado)** para inyección del Bearer JWT.
   - Anotaciones semánticas `@Operation`, `@ApiResponse` (200, 201, 400, 401, 403, 404), `@Parameter` y `@RequestBody` con JSONs anidados de ejemplo.
5. **Manejo Global de Excepciones**:
   - `@RestControllerAdvice` para capturar errores de validación, claves foráneas, datos nulos y formato, garantizando ausencia de errores HTTP 500.

---

## 🚀 Puesta en Marcha (IntelliJ IDEA & PostgreSQL)

### 1. Base de Datos PostgreSQL
Crea una base de datos en PostgreSQL con el nombre `veterinaria_db`:
```sql
CREATE DATABASE veterinaria_db;
```
En el archivo [application.properties](file:///c:/back-end/Veterinaria/src/main/resources/application.properties), verifica el usuario y contraseña de tu servidor PostgreSQL local.

### 2. Ejecutar desde IntelliJ IDEA
1. Abre la carpeta `Veterinaria` en IntelliJ IDEA como un proyecto **Maven**.
2. Ubica la clase `src/main/java/com/veterinaria/VeterinariaApplication.java`.
3. Haz clic derecho y selecciona **Run 'VeterinariaApplication'** (o presiona `Shift + F10`).
4. El proyecto iniciará en el puerto `8080` e insertará automáticamente datos iniciales (`admin`, `veterinario`, un dueño, una mascota y una cita médica de prueba).

---

## 🔑 Credenciales de Prueba

| Usuario | Contraseña | Roles |
| :--- | :--- | :--- |
| `admin` | `admin123` | `ROLE_ADMIN`, `ROLE_USER` |
| `veterinario` | `vet123` | `ROLE_USER` |

---

## 🧪 Pruebas en Vivo desde Swagger UI

1. Ingresa en tu navegador a:
   ```
   http://localhost:8080/swagger-ui.html
   ```
2. **Ciclo de Verificación**:
   1. Despliega **1. Autenticación** -> `POST /api/v1/auth/login`.
   2. Usa las credenciales `admin` / `admin123` y presiona **Execute**.
   3. Copia el valor del campo `accessToken`.
   4. Sube al inicio de la página y haz clic en el botón verde **Authorize** (candado).
   5. Pega el token en el campo de texto y haz clic en **Authorize** y luego **Close**.
   6. Ahora puedes ejecutar peticiones protegidas en **4. Citas Médicas (Flujo Maestro-Detalle)** como `POST /api/v1/appointments` con el JSON de ejemplo precargado.
   7. Comprueba en PostgreSQL que se guardó el registro en la tabla `medical_appointments` y automáticamente sus ítems en la tabla `appointment_details` gracias al `CascadeType.ALL`.
