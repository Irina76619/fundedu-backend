-- Script de inicialización de base de datos FundEdu

-- Crear base de datos
CREATE DATABASE IF NOT EXISTS fundedu_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE fundedu_db;

-- Las tablas se crearán automáticamente por Hibernate con ddl-auto=update
-- Este script es solo para referencia y datos iniciales

-- Datos de prueba (opcional - ejecutar después de la primera corrida de la app)

-- Insertar usuarios de prueba (las contraseñas serán hasheadas por BCrypt)
-- Nota: Usar los endpoints de la API para crear usuarios con contraseñas correctamente encriptadas

/*
EJEMPLOS DE USUARIOS PARA PROBAR (usar endpoint POST /api/auth/registro):

1. Admin Principal:
{
  "nombre": "María Administradora",
  "email": "admin@fundedu.com",
  "password": "admin123",
  "rol": "ADMIN"
}

2. Miembro 1:
{
  "nombre": "Carlos Docente",
  "email": "carlos@fundedu.com",
  "password": "carlos123",
  "rol": "MIEMBRO"
}

3. Miembro 2:
{
  "nombre": "Ana Coordinadora",
  "email": "ana@fundedu.com",
  "password": "ana123",
  "rol": "MIEMBRO"
}

4. Miembro 3:
{
  "nombre": "Luis Voluntario",
  "email": "luis@fundedu.com",
  "password": "luis123",
  "rol": "MIEMBRO"
}

EJEMPLOS DE PROYECTOS (usar endpoint POST /api/proyectos?usuarioIdCreador=1):

1. Proyecto de Capacitación:
{
  "nombre": "Capacitación Docente 2024",
  "descripcion": "Programa de capacitación continua para docentes de primaria y secundaria",
  "estado": "EN_PROGRESO",
  "fechaInicio": "2024-03-01",
  "fechaFin": "2024-12-31",
  "miembrosIds": [2, 3]
}

2. Proyecto de Infraestructura:
{
  "nombre": "Mejora de Instalaciones Escolares",
  "descripcion": "Renovación de aulas y espacios comunes en escuelas rurales",
  "estado": "PENDIENTE",
  "fechaInicio": "2024-04-15",
  "fechaFin": "2024-08-30",
  "miembrosIds": [3, 4]
}

3. Proyecto Digital:
{
  "nombre": "Plataforma Educativa Online",
  "descripcion": "Desarrollo de contenidos educativos digitales para estudiantes",
  "estado": "EN_PROGRESO",
  "fechaInicio": "2024-02-01",
  "fechaFin": "2024-11-30",
  "miembrosIds": [2, 3, 4]
}
*/

-- Verificar la estructura de las tablas después de la primera ejecución:
-- SHOW TABLES;
-- DESCRIBE usuarios;
-- DESCRIBE proyectos;
-- DESCRIBE comentarios;
-- DESCRIBE usuario_proyecto;

-- Consultas útiles para verificar datos:

-- Ver todos los usuarios
-- SELECT id, nombre, email, rol, activo FROM usuarios;

-- Ver todos los proyectos con su creador
-- SELECT p.id, p.nombre, p.estado, u.nombre as creador 
-- FROM proyectos p 
-- JOIN usuarios u ON p.creado_por = u.id;

-- Ver miembros asignados a cada proyecto
-- SELECT p.nombre as proyecto, u.nombre as miembro
-- FROM proyectos p
-- JOIN usuario_proyecto up ON p.id = up.proyecto_id
-- JOIN usuarios u ON up.usuario_id = u.id;

-- Ver comentarios por proyecto
-- SELECT p.nombre as proyecto, u.nombre as autor, c.contenido, c.created_at
-- FROM comentarios c
-- JOIN proyectos p ON c.proyecto_id = p.id
-- JOIN usuarios u ON c.usuario_id = u.id
-- ORDER BY c.created_at DESC;
