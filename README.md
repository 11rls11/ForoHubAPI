# ForoHub - API REST del Foro


***

## Descripción

**ForoHub es una API REST desarrollada en Spring Boot que simula las funcionalidades de un foro de discusión**. La aplicación permite **crear, listar, actualizar y eliminar tópicos de forma segura**, utilizando **autenticación JWT** y **validaciones robustas de negocio**. Construida con **Java 21, Spring Security, MySQL y Flyway** para gestionar migraciones de base de datos de manera profesional.

***

## Características principales

### **🔐 Sistema de Autenticación JWT**

- **Autenticación segura con tokens JWT** que expiran en 2 horas
- **Protección de todos los endpoints** excepto `/login`
- **Gestión automática de usuarios** con roles y permisos

**Ejemplo de autenticación:**

```http
POST /login
Content-Type: application/json

{
    "login": "admin",
    "clave": "123456"
}
```

**Respuesta:**

```json
{
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```


### **📝 CRUD Completo de Tópicos**

- **Crear nuevos tópicos** con validaciones de negocio estrictas
- **Listar tópicos con paginación automática** (10 elementos por página)
- **Consultar detalles específicos** de cualquier tópico
- **Actualizar información** de tópicos existentes
- **Eliminar tópicos** de forma segura

**Ejemplo de creación de tópico:**

```http
POST /topicos
Authorization: Bearer [TOKEN_JWT]
Content-Type: application/json

{
    "titulo": "¿Cómo configurar Spring Security?",
    "mensaje": "Tengo problemas para configurar la autenticación JWT en mi proyecto Spring Boot",
    "autorId": 1,
    "cursoId": 1
}
```

**Respuesta:**

```json
{
    "id": 1,
    "titulo": "¿Cómo configurar Spring Security?",
    "mensaje": "Tengo problemas para configurar la autenticación JWT en mi proyecto Spring Boot",
    "fechaCreacion": "2024-08-14T14:30:00",
    "status": "NO_RESPONDIDO",
    "autor": "admin",
    "curso": "Spring Boot"
}
```


### **🔍 Sistema de Búsqueda y Filtrado Avanzado**

- **Filtrar tópicos por nombre de curso** para encontrar discusiones específicas
- **Filtrar por año de creación** para consultas temporales
- **Combinar múltiples filtros** para búsquedas precisas
- **Ordenamiento automático** por fecha de creación

**Ejemplo de búsqueda filtrada:**

```http
GET /topicos?curso=Spring Boot&ano=2024&page=0&size=5
Authorization: Bearer [TOKEN_JWT]
```

**Respuesta paginada:**

```json
{
    "content": [
        {
            "id": 1,
            "titulo": "Problema con Spring Boot",
            "mensaje": "No puedo conectarme a la base de datos",
            "fechaCreacion": "2024-01-15T10:30:00",
            "status": "NO_RESPONDIDO",
            "autor": "admin",
            "curso": "Spring Boot"
        }
    ],
    "pageable": {
        "pageNumber": 0,
        "pageSize": 5
    },
    "totalElements": 1,
    "totalPages": 1
}
```


### **✅ Validaciones de Negocio Robustas**

- **Prevención de tópicos duplicados** (mismo título y mensaje)
- **Validación de campos obligatorios** en todas las operaciones
- **Verificación de existencia** de autores y cursos
- **Manejo profesional de errores** con códigos HTTP apropiados

Si intentas crear un tópico duplicado:

```json
{
    "error": "Ya existe un tópico con el mismo título y mensaje"
}
```


### **📊 Estados de Tópicos Dinámicos**

- **NO_RESPONDIDO**: Estado inicial de todos los tópicos
- **NO_SOLUCIONADO**: Tiene respuestas pero sin solución definitiva
- **SOLUCIONADO**: Problema resuelto satisfactoriamente
- **CERRADO**: Tópico cerrado para nuevas participaciones

**Ejemplo de actualización de estado:**

```http
PUT /topicos/1
Authorization: Bearer [TOKEN_JWT]
Content-Type: application/json

{
    "status": "SOLUCIONADO"
}
```


### **🗃️ Gestión Automática de Base de Datos**

- **Migraciones automáticas con Flyway** para mantener consistencia
- **Estructura relacional optimizada** con usuarios, cursos, tópicos y respuestas
- **Datos iniciales precargados** para pruebas inmediatas
- **Índices y relaciones** diseñadas para máximo rendimiento

***

## Endpoints disponibles

| Método | Endpoint | Descripción | Autenticación |
| :-- | :-- | :-- | :-- |
| `POST` | `/login` | Autenticación de usuarios | ❌ No requerida |
| `POST` | `/topicos` | Crear nuevo tópico | ✅ JWT requerido |
| `GET` | `/topicos` | Listar tópicos (con filtros opcionales) | ✅ JWT requerido |
| `GET` | `/topicos/{id}` | Obtener detalle de tópico específico | ✅ JWT requerido |
| `PUT` | `/topicos/{id}` | Actualizar tópico existente | ✅ JWT requerido |
| `DELETE` | `/topicos/{id}` | Eliminar tópico | ✅ JWT requerido |


***

## Consideraciones de uso

### **📋 Requisitos previos**

- **Java 21 o superior** instalado y configurado
- **MySQL 8.0 o superior** instalado y ejecutándose
- **IntelliJ IDEA** (IDE recomendado)
- **Insomnia, Postman o similar** para probar la API


### **🛠️ Configuración del entorno**

1. **Crear la base de datos en MySQL:**
```sql
mysql -u root -p
CREATE DATABASE forohub_api;
EXIT;
```

2. **Configurar las variables de entorno** en `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/forohub_api
spring.datasource.username=root
spring.datasource.password=tu_contraseña_aquí
api.security.token.secret=tu_clave_secreta_jwt
```

3. **Usuarios precargados para pruebas:**
    - **Admin**: `login: admin`, `clave: 123456`
    - **Usuario**: `login: usuario1`, `clave: 123456`

### **🚀 Ejecución del proyecto**

1. **Clona el repositorio** y abre en IntelliJ IDEA
2. **Ejecuta `ForohubApplication.java`** - Flyway creará automáticamente todas las tablas
3. **Usa Insomnia** para probar los endpoints con los ejemplos proporcionados
4. **Primero auténticate** en `/login` para obtener tu token JWT
5. **Incluye el token** en el header `Authorization: Bearer [TOKEN]` para usar la API

### **⚠️ Notas importantes**

- **Los tokens JWT expiran en 2 horas** - renueva tu token si recibes error 401
- **Todos los campos son obligatorios** al crear tópicos
- **La paginación por defecto** muestra 10 elementos ordenados por fecha de creación
- **Los filtros de búsqueda** son opcionales y se pueden combinar

***

## Licencia

Este proyecto está bajo la licencia GNU Affero General Public License v3.0 (AGPL-3.0).

Esta licencia permite:

- **Usar**: Ejecutar el programa para cualquier propósito
- **Estudiar**: Acceder y examinar el código fuente
- **Modificar**: Cambiar el código según tus necesidades
- **Distribuir**: Compartir copias del programa original o modificado

Bajo los siguientes términos:

- **Copyleft**: Cualquier trabajo derivado debe distribuirse bajo la misma licencia AGPL-3.0
- **Código fuente**: Debes proporcionar el código fuente completo cuando distribuyas el programa
- **Atribución**: Debes mantener todos los avisos de copyright y licencia originales
- **Sin garantías**: El software se proporciona "tal como está", sin garantías de ningún tipo

**Nota importante**: Esta licencia garantiza que el software permanezca libre y abierto. Si deseas usar este software con fines comerciales sin las restricciones del copyleft, contactame para discutir opciones de licenciamiento comercial.

Consulta el archivo [LICENSE](LICENSE.md) para más detalles.