package com.example.foodstore.repository;

import com.example.foodstore.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByMail(String mail);
    boolean existsByMail(String mail);
    List<Usuario> findByNombreIn(List<String> nombres);
}
