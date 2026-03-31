# Guía de Testing API - FundEdu Backend

## 🔧 Configuración de Postman

### Variables de Entorno

Crear un entorno en Postman con las siguientes variables:

```
baseUrl: http://localhost:8080
token: (se llenará después del login)
userId: (se llenará después del registro/login)
proyectoId: (se llenará después de crear un proyecto)
```

## 📋 Flujo Completo de Testing

### 1. REGISTRO DE USUARIOS

#### 1.1. Registrar Admin
```
POST {{baseUrl}}/api/auth/registro
Content-Type: application/json

{
  "nombre": "María Administradora",
  "email": "admin@fundedu.com",
  "password": "admin123",
  "rol": "ADMIN",
  "fotoUrl": "https://i.pravatar.cc/150?img=1"
}
```

Respuesta esperada (201 Created):
```json
{
  "id": 1,
  "nombre": "María Administradora",
  "email": "admin@fundedu.com",
  "rol": "ADMIN",
  "fotoUrl": "https://i.pravatar.cc/150?img=1",
  "activo": true,
  "createdAt": "2024-02-15T10:30:00",
  "updatedAt": "2024-02-15T10:30:00",
  "cantidadProyectos": 0
}
```

#### 1.2. Registrar Miembros
```
POST {{baseUrl}}/api/auth/registro
Content-Type: application/json

{
  "nombre": "Carlos Docente",
  "email": "carlos@fundedu.com",
  "password": "carlos123",
  "rol": "MIEMBRO",
  "fotoUrl": "https://i.pravatar.cc/150?img=2"
}
```

```
POST {{baseUrl}}/api/auth/registro
Content-Type: application/json

{
  "nombre": "Ana Coordinadora",
  "email": "ana@fundedu.com",
  "password": "ana123",
  "rol": "MIEMBRO",
  "fotoUrl": "https://i.pravatar.cc/150?img=3"
}
```

### 2. LOGIN

```
POST {{baseUrl}}/api/auth/login
Content-Type: application/json

{
  "email": "admin@fundedu.com",
  "password": "admin123"
}
```

Respuesta esperada (200 OK):
```json
{
  "token": "token-temporal-implementar-jwt",
  "tipo": "Bearer",
  "usuarioId": 1,
  "nombre": "María Administradora",
  "email": "admin@fundedu.com",
  "rol": "ADMIN",
  "fotoUrl": "https://i.pravatar.cc/150?img=1"
}
```

**Guardar el token en las variables de entorno de Postman**

### 3. GESTIÓN DE USUARIOS

#### 3.1. Obtener Todos los Usuarios
```
GET {{baseUrl}}/api/usuarios
```

#### 3.2. Obtener Usuario por ID
```
GET {{baseUrl}}/api/usuarios/1
```

#### 3.3. Obtener Usuarios Activos
```
GET {{baseUrl}}/api/usuarios/activos
```

#### 3.4. Obtener Usuarios por Rol
```
GET {{baseUrl}}/api/usuarios/rol/MIEMBRO
```

#### 3.5. Actualizar Usuario
```
PUT {{baseUrl}}/api/usuarios/2
Content-Type: application/json

{
  "nombre": "Carlos Docente Actualizado",
  "fotoUrl": "https://i.pravatar.cc/150?img=20"
}
```

#### 3.6. Desactivar Usuario (Soft Delete)
```
DELETE {{baseUrl}}/api/usuarios/2
```

### 4. GESTIÓN DE PROYECTOS

#### 4.1. Crear Proyecto
```
POST {{baseUrl}}/api/proyectos?usuarioIdCreador=1
Content-Type: application/json

{
  "nombre": "Capacitación Docente 2024",
  "descripcion": "Programa de capacitación continua para docentes de primaria y secundaria en metodologías innovadoras",
  "estado": "EN_PROGRESO",
  "fechaInicio": "2024-03-01",
  "fechaFin": "2024-12-31",
  "miembrosIds": [2, 3]
}
```

Respuesta esperada (201 Created):
```json
{
  "id": 1,
  "nombre": "Capacitación Docente 2024",
  "descripcion": "Programa de capacitación continua...",
  "estado": "EN_PROGRESO",
  "fechaInicio": "2024-03-01",
  "fechaFin": "2024-12-31",
  "creadoPor": 1,
  "creadoPorNombre": "María Administradora",
  "createdAt": "2024-02-15T10:45:00",
  "updatedAt": "2024-02-15T10:45:00",
  "miembros": [
    {
      "id": 2,
      "nombre": "Carlos Docente",
      "email": "carlos@fundedu.com",
      "rol": "MIEMBRO",
      "fotoUrl": "https://i.pravatar.cc/150?img=2"
    },
    {
      "id": 3,
      "nombre": "Ana Coordinadora",
      "email": "ana@fundedu.com",
      "rol": "MIEMBRO",
      "fotoUrl": "https://i.pravatar.cc/150?img=3"
    }
  ],
  "cantidadComentarios": 0
}
```

#### 4.2. Crear Más Proyectos de Ejemplo
```
POST {{baseUrl}}/api/proyectos?usuarioIdCreador=1
Content-Type: application/json

{
  "nombre": "Mejora de Instalaciones Escolares",
  "descripcion": "Renovación de aulas y espacios comunes en escuelas rurales",
  "estado": "PENDIENTE",
  "fechaInicio": "2024-04-15",
  "fechaFin": "2024-08-30",
  "miembrosIds": [3]
}
```

```
POST {{baseUrl}}/api/proyectos?usuarioIdCreador=1
Content-Type: application/json

{
  "nombre": "Plataforma Educativa Online",
  "descripcion": "Desarrollo de contenidos educativos digitales para estudiantes de todos los niveles",
  "estado": "EN_PROGRESO",
  "fechaInicio": "2024-02-01",
  "fechaFin": "2024-11-30",
  "miembrosIds": [2, 3]
}
```

#### 4.3. Obtener Todos los Proyectos
```
GET {{baseUrl}}/api/proyectos
```

#### 4.4. Obtener Proyecto por ID
```
GET {{baseUrl}}/api/proyectos/1
```

#### 4.5. Obtener Proyectos por Estado
```
GET {{baseUrl}}/api/proyectos/estado/EN_PROGRESO
```

Estados válidos: `PENDIENTE`, `EN_PROGRESO`, `COMPLETADO`

#### 4.6. Obtener Proyectos Creados por Usuario
```
GET {{baseUrl}}/api/proyectos/creador/1
```

#### 4.7. Obtener Proyectos Asignados a Miembro
```
GET {{baseUrl}}/api/proyectos/miembro/2
```

#### 4.8. Actualizar Proyecto
```
PUT {{baseUrl}}/api/proyectos/1
Content-Type: application/json

{
  "estado": "COMPLETADO",
  "descripcion": "Programa completado exitosamente con participación de 50 docentes"
}
```

#### 4.9. Agregar Miembro a Proyecto
```
POST {{baseUrl}}/api/proyectos/1/miembros/4
```

#### 4.10. Remover Miembro de Proyecto
```
DELETE {{baseUrl}}/api/proyectos/1/miembros/4
```

#### 4.11. Eliminar Proyecto
```
DELETE {{baseUrl}}/api/proyectos/1
```

### 5. GESTIÓN DE COMENTARIOS

#### 5.1. Crear Comentario
```
POST {{baseUrl}}/api/comentarios?usuarioId=2
Content-Type: application/json

{
  "proyectoId": 1,
  "contenido": "Excelente progreso en la primera semana. Los docentes están muy comprometidos con el programa."
}
```

#### 5.2. Crear Más Comentarios
```
POST {{baseUrl}}/api/comentarios?usuarioId=3
Content-Type: application/json

{
  "proyectoId": 1,
  "contenido": "Hemos completado el módulo de tecnologías educativas. Feedback muy positivo de los participantes."
}
```

```
POST {{baseUrl}}/api/comentarios?usuarioId=2
Content-Type: application/json

{
  "proyectoId": 3,
  "contenido": "La plataforma está tomando forma. Ya tenemos 20 contenidos digitales listos para publicar."
}
```

#### 5.3. Obtener Comentarios de un Proyecto
```
GET {{baseUrl}}/api/comentarios/proyecto/1
```

#### 5.4. Obtener Comentarios de un Usuario
```
GET {{baseUrl}}/api/comentarios/usuario/2
```

#### 5.5. Eliminar Comentario
```
DELETE {{baseUrl}}/api/comentarios/1
```

## 🔍 Casos de Prueba de Validación

### Validaciones de Usuario

#### Email duplicado (400 Bad Request)
```
POST {{baseUrl}}/api/auth/registro
Content-Type: application/json

{
  "nombre": "Test Usuario",
  "email": "admin@fundedu.com",  // Email ya existe
  "password": "test123",
  "rol": "MIEMBRO"
}
```

#### Contraseña muy corta (400 Bad Request)
```
POST {{baseUrl}}/api/auth/registro
Content-Type: application/json

{
  "nombre": "Test Usuario",
  "email": "test@fundedu.com",
  "password": "123",  // Menos de 6 caracteres
  "rol": "MIEMBRO"
}
```

#### Email inválido (400 Bad Request)
```
POST {{baseUrl}}/api/auth/registro
Content-Type: application/json

{
  "nombre": "Test Usuario",
  "email": "email-invalido",  // No es un email válido
  "password": "test123",
  "rol": "MIEMBRO"
}
```

### Validaciones de Proyecto

#### Fechas inválidas (400 Bad Request)
```
POST {{baseUrl}}/api/proyectos?usuarioIdCreador=1
Content-Type: application/json

{
  "nombre": "Proyecto Test",
  "estado": "PENDIENTE",
  "fechaInicio": "2024-12-31",
  "fechaFin": "2024-01-01"  // Fecha fin antes de fecha inicio
}
```

#### Proyecto no encontrado (404 Not Found)
```
GET {{baseUrl}}/api/proyectos/999
```

### Validaciones de Comentario

#### Comentario vacío (400 Bad Request)
```
POST {{baseUrl}}/api/comentarios?usuarioId=2
Content-Type: application/json

{
  "proyectoId": 1,
  "contenido": ""  // Contenido vacío
}
```

## 📊 Consultas SQL Útiles

```sql
-- Ver todos los usuarios con sus proyectos
SELECT u.nombre, COUNT(up.proyecto_id) as proyectos
FROM usuarios u
LEFT JOIN usuario_proyecto up ON u.id = up.usuario_id
GROUP BY u.id, u.nombre;

-- Ver proyectos con cantidad de miembros
SELECT p.nombre, p.estado, COUNT(up.usuario_id) as miembros
FROM proyectos p
LEFT JOIN usuario_proyecto up ON p.id = up.proyecto_id
GROUP BY p.id, p.nombre, p.estado;

-- Ver comentarios recientes
SELECT c.contenido, u.nombre as autor, p.nombre as proyecto, c.created_at
FROM comentarios c
JOIN usuarios u ON c.usuario_id = u.id
JOIN proyectos p ON c.proyecto_id = p.id
ORDER BY c.created_at DESC
LIMIT 10;
```

## 🎯 Tips de Testing

1. **Orden de Testing**: Seguir el flujo: Registro → Login → Crear Proyectos → Asignar Miembros → Agregar Comentarios

2. **Guardar IDs**: Guardar los IDs retornados en las variables de Postman para usarlos en requests subsiguientes

3. **Verificar Relaciones**: Después de crear relaciones (usuario-proyecto), verificar que aparezcan en ambos lados

4. **Probar Errores**: Probar casos de error es tan importante como los casos exitosos

5. **Limpiar Datos**: Para volver a probar desde cero, eliminar y recrear la base de datos:
   ```sql
   DROP DATABASE fundedu_db;
   CREATE DATABASE fundedu_db;
   ```

## 🐛 Errores Comunes

1. **Constraint violation**: Intentar crear usuario con email duplicado
2. **404 Not Found**: Intentar acceder a un recurso que no existe
3. **400 Bad Request**: Datos de entrada inválidos según validaciones
4. **500 Internal Server Error**: Error en el servidor (revisar logs)

---

¡Listo para probar la API! 🚀
