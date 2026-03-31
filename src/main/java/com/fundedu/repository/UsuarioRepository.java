package com.fundedu.repository;

import com.fundedu.entity.Rol;
import com.fundedu.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    Boolean existsByEmail(String email);

    List<Usuario> findByRol(Rol rol);

    List<Usuario> findByActivoTrue();

    @Query("SELECT u FROM Usuario u WHERE u.activo = true AND u.rol = :rol")
    List<Usuario> findActivosByRol(@Param("rol") Rol rol);

    @Query("SELECT u FROM Usuario u LEFT JOIN FETCH u.proyectos WHERE u.id = :id")
    Optional<Usuario> findByIdWithProyectos(@Param("id") Long id);
}