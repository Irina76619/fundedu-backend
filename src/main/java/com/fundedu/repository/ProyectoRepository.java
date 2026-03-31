package com.fundedu.repository;

import com.fundedu.entity.EstadoProyecto;
import com.fundedu.entity.Proyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProyectoRepository extends JpaRepository<Proyecto, Long> {

    List<Proyecto> findByEstado(EstadoProyecto estado);

    List<Proyecto> findByCreadoPor(Long usuarioId);

    @Query("SELECT p FROM Proyecto p WHERE p.fechaInicio >= :fechaInicio")
    List<Proyecto> findProyectosDesde(@Param("fechaInicio") LocalDate fechaInicio);

    @Query("SELECT p FROM Proyecto p WHERE p.fechaFin <= :fechaFin")
    List<Proyecto> findProyectosHasta(@Param("fechaFin") LocalDate fechaFin);

    @Query("SELECT p FROM Proyecto p LEFT JOIN FETCH p.miembros WHERE p.id = :id")
    Optional<Proyecto> findByIdWithMiembros(@Param("id") Long id);

    @Query("SELECT p FROM Proyecto p LEFT JOIN FETCH p.comentarios WHERE p.id = :id")
    Optional<Proyecto> findByIdWithComentarios(@Param("id") Long id);

    @Query("SELECT p FROM Proyecto p JOIN p.miembros m WHERE m.id = :usuarioId")
    List<Proyecto> findProyectosByMiembroId(@Param("usuarioId") Long usuarioId);

    @Query("SELECT COUNT(p) FROM Proyecto p WHERE p.estado = :estado")
    Long countByEstado(@Param("estado") EstadoProyecto estado);
}