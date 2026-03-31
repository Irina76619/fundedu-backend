package com.fundedu.repository;

import com.fundedu.entity.EstadoTarea;
import com.fundedu.entity.Tarea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;


import com.fundedu.entity.EstadoTarea;
import com.fundedu.entity.Tarea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TareaRepository extends JpaRepository<Tarea, Long> {

    // Buscar todas las tareas asignadas a un usuario
    List<Tarea> findByAsignadoAIdOrderByFechaLimiteAsc(Long usuarioId);

    // Buscar tareas por proyecto
    List<Tarea> findByProyectoIdOrderByFechaLimiteAsc(Long proyectoId);

    // Buscar tareas por estado
    List<Tarea> findByEstadoOrderByFechaLimiteAsc(EstadoTarea estado);

    // Buscar tareas próximas a vencer (menos de N días y no completadas/canceladas)
    @Query("SELECT t FROM Tarea t WHERE t.fechaLimite <= :fecha AND t.estado NOT IN ('COMPLETADO', 'CANCELADO') ORDER BY t.fechaLimite ASC")
    List<Tarea> findTareasProximasAVencer(@Param("fecha") LocalDate fecha);

    // Buscar tareas de un usuario filtradas por proyecto
    List<Tarea> findByAsignadoAIdAndProyectoIdOrderByFechaLimiteAsc(Long usuarioId, Long proyectoId);

    // Buscar tarea por ID con relaciones cargadas
    @Query("SELECT t FROM Tarea t LEFT JOIN FETCH t.proyecto LEFT JOIN FETCH t.asignadoA LEFT JOIN FETCH t.creadoPor WHERE t.id = :id")
    Optional<Tarea> findByIdWithRelations(@Param("id") Long id);

    // Contar tareas por estado
    Long countByEstado(EstadoTarea estado);

    // Contar tareas de un usuario por estado
    Long countByAsignadoAIdAndEstado(Long usuarioId, EstadoTarea estado);
}