package com.fexsolutions.barriomarket.repository;

import com.fexsolutions.barriomarket.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByTelefonoHashAndDeletedAtIsNull(String telefonoHash);
    boolean existsByTelefonoHash(String telefonoHash);
    boolean existsByEmail(String email);
}