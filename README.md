# FundEdu Backend - Sistema de Gestión Educativa

Backend para la plataforma educativa FundEdu, desarrollado con Java Spring Boot.

## 🚀 Stack Tecnológico

- **Java 17**
- **Spring Boot 3.2.1**
- **Spring Data JPA / Hibernate**
- **MySQL Community Server**
- **Spring Security**
- **JWT (preparado para implementación futura)**
- **Maven**
- **Lombok**

## 📋 Prerrequisitos

- JDK 17 o superior
- Maven 3.6+
- MySQL 8.0+
- IDE recomendado: IntelliJ IDEA o Eclipse

## 🔧 Configuración

### 1. Configurar Base de Datos

Crear la base de datos en MySQL:

```sql
CREATE DATABASE fundedu_db;
```

### 2. Configurar application.properties

Editar `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/fundedu_db
spring.datasource.username=tu_usuario
spring.datasource.password=tu_password
```

### 3. Instalar Dependencias

```bash
mvn clean install
```

### 4. Ejecutar la Aplicación

```bash
mvn spring-boot:run
```

La aplicación estará disponible en: `http://localhost:8080`

## 📊 Modelo de Base de Datos

### Entidades Principales

#### Usuario
- **Campos**: id, nombre, email, password, rol, fotoUrl, activo, createdAt, updatedAt
- **Roles**: ADMIN, MIEMBRO, ALIADO
- **Relaciones**: Muchos a muchos con Proyecto, Uno a muchos con Comentario

#### Proyecto
- **Campos**: id, nombre, descripcion, estado, fechaInicio, fechaFin, creadoPor, createdAt, updatedAt
- **Estados**: PENDIENTE, EN_PROGRESO, COMPLETADO
- **Relaciones**: Muchos a muchos con Usuario, Uno a muchos con Comentario

#### Comentario
- **Campos**: id, proyectoId, usuarioId, contenido, createdAt
- **Relaciones**: Muchos a uno con Proyecto, Muchos a uno con Usuario

## 🔌 API Endpoints

### Autenticación

```
POST   /api/auth/registro      - Registrar nuevo usuario
POST   /api/auth/login         - Iniciar sesión
```

### Usuarios

```
GET    /api/usuarios                    - Obtener todos los usuarios
GET    /api/usuarios/{id}               - Obtener usuario por ID
GET    /api/usuarios/email/{email}      - Obtener usuario por email
GET    /api/usuarios/activos            - Obtener usuarios activos
GET    /api/usuarios/rol/{rol}          - Obtener usuarios por rol
PUT    /api/usuarios/{id}               - Actualizar usuario
DELETE /api/usuarios/{id}               - Desactivar usuario (soft delete)
DELETE /api/usuarios/{id}/permanente    - Eliminar usuario permanentemente
```

### Proyectos

```
GET    /api/proyectos                              - Obtener todos los proyectos
GET    /api/proyectos/{id}                         - Obtener proyecto por ID
GET    /api/proyectos/estado/{estado}              - Obtener proyectos por estado
GET    /api/proyectos/creador/{usuarioId}          - Obtener proyectos por creador
GET    /api/proyectos/miembro/{usuarioId}          - Obtener proyectos de un miembro
POST   /api/proyectos?usuarioIdCreador={id}        - Crear proyecto (solo ADMIN)
PUT    /api/proyectos/{id}                         - Actualizar proyecto
POST   /api/proyectos/{proyectoId}/miembros/{usuarioId}   - Agregar miembro
DELETE /api/proyectos/{proyectoId}/miembros/{usuarioId}   - Remover miembro
DELETE /api/proyectos/{id}                         - Eliminar proyecto (solo ADMIN)
```

### Comentarios

```
GET    /api/comentarios/{id}                 - Obtener comentario por ID
GET    /api/comentarios/proyecto/{proyectoId}  - Obtener comentarios de un proyecto
GET    /api/comentarios/usuario/{usuarioId}    - Obtener comentarios de un usuario
POST   /api/comentarios?usuarioId={id}         - Crear comentario
DELETE /api/comentarios/{id}                    - Eliminar comentario
```

## 📝 Ejemplos de Uso

### Registrar Usuario

```json
POST /api/auth/registro
Content-Type: application/json

{
  "nombre": "Juan Pérez",
  "email": "juan@ejemplo.com",
  "password": "password123",
  "rol": "MIEMBRO",
  "fotoUrl": "https://ejemplo.com/foto.jpg"
}
```

### Login

```json
POST /api/auth/login
Content-Type: application/json

{
  "email": "juan@ejemplo.com",
  "password": "password123"
}
```

### Crear Proyecto

```json
POST /api/proyectos?usuarioIdCreador=1
Content-Type: application/json

{
  "nombre": "Capacitación Docente 2024",
  "descripcion": "Programa de capacitación para docentes",
  "estado": "PENDIENTE",
  "fechaInicio": "2024-03-01",
  "fechaFin": "2024-06-30",
  "miembrosIds": [2, 3, 4]
}
```

### Actualizar Estado de Proyecto

```json
PUT /api/proyectos/1
Content-Type: application/json

{
  "estado": "EN_PROGRESO"
}
```

### Agregar Comentario

```json
POST /api/comentarios?usuarioId=2
Content-Type: application/json

{
  "proyectoId": 1,
  "contenido": "Excelente progreso en esta semana"
}
```

## 🔐 Seguridad

### Configuración Actual (MVP)
- Autenticación básica con Spring Security
- Encriptación de contraseñas con BCrypt
- CORS configurado para desarrollo
- Todos los endpoints permitidos (para pruebas)

### Implementación Futura (JWT)
- Autenticación basada en tokens JWT
- Control de acceso basado en roles
- Endpoints protegidos según permisos:
  - **ADMIN**: Crear/eliminar proyectos, gestionar usuarios
  - **MIEMBRO**: Actualizar proyectos asignados, agregar comentarios
  - **ALIADO**: Ver proyectos, agregar comentarios

## 🧪 Testing

Ejecutar tests unitarios:

```bash
mvn test
```

## 📦 Estructura del Proyecto

```
fundedu-backend/
├── src/
│   ├── main/
│   │   ├── java/com/fundedu/
│   │   │   ├── config/          # Configuraciones (Security, CORS)
│   │   │   ├── controller/      # Controladores REST
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── entity/          # Entidades JPA
│   │   │   ├── exception/       # Excepciones personalizadas
│   │   │   ├── repository/      # Repositorios JPA
│   │   │   ├── service/         # Lógica de negocio
│   │   │   └── FundeduBackendApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/                    # Tests unitarios
├── pom.xml
└── README.md
```

## 🛠️ Mejoras Futuras

- [ ] Implementación completa de JWT
- [ ] Sistema de permisos granular
- [ ] Subida de archivos para fotos de perfil
- [ ] Paginación en endpoints de listado
- [ ] Filtros avanzados de búsqueda
- [ ] Notificaciones por email
- [ ] Dashboard con estadísticas
- [ ] Auditoría de cambios
- [ ] Documentación con Swagger/OpenAPI
- [ ] Tests de integración
- [ ] Docker Compose para desarrollo

## 👥 Permisos por Rol

### ADMIN
- ✅ Crear, editar y eliminar usuarios
- ✅ Crear y eliminar proyectos
- ✅ Asignar miembros a proyectos
- ✅ Ver todos los proyectos y comentarios
- ✅ Cambiar estados de proyectos

### MIEMBRO
- ✅ Ver proyectos asignados
- ✅ Actualizar estado de proyectos asignados
- ✅ Agregar comentarios a proyectos
- ✅ Ver su perfil y editarlo

### ALIADO (Futuro)
- 📋 Ver proyectos específicos
- 📋 Agregar comentarios
- 📋 Ver reportes de progreso

## 🐛 Troubleshooting

### Error de conexión a MySQL
```
Verificar que MySQL esté corriendo:
sudo systemctl status mysql

Verificar credenciales en application.properties
```

### Error de puerto en uso
```
Cambiar el puerto en application.properties:
server.port=8081
```

### Error de Lombok
```
Asegurarse de que el plugin de Lombok esté instalado en el IDE
IntelliJ: Settings → Plugins → buscar "Lombok"
```

## 📄 Licencia

Este proyecto es privado y propiedad de FundEdu.

## 📧 Contacto

Para más información sobre el proyecto, contactar al equipo de desarrollo de FundEdu.

---

**Versión**: 1.0.0 (MVP)  
**Última actualización**: Febrero 2024
