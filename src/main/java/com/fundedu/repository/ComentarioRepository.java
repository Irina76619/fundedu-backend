package com.fundedu.repository;

import com.fundedu.entity.Comentario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

    List<Comentario> findByProyectoId(Long proyectoId);

    List<Comentario> findByUsuarioId(Long usuarioId);

    @Query("SELECT c FROM Comentario c WHERE c.proyecto.id = :proyectoId ORDER BY c.createdAt DESC")
    List<Comentario> findByProyectoIdOrderByCreatedAtDesc(@Param("proyectoId") Long proyectoId);

    Long countByProyectoId(Long proyectoId);

    Long countByUsuarioId(Long usuarioId);
}