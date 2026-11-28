package com.fexsolutions.barriomarket.entity;

import com.fexsolutions.barriomarket.security.TelefonoConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "usuario")
@Getter @Setter
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer id;

    @Column(nullable = false, length = 100)
    private String nombre;

    // Se guarda CIFRADO (AES-256-GCM). En Java siempre se ve en texto normal.
    @Convert(converter = TelefonoConverter.class)
    @Column(nullable = false, length = 120)
    private String telefono;

    // Huella HMAC-SHA256 del teléfono: sirve para buscar y evitar duplicados.
    @Column(name = "telefono_hash", nullable = false, unique = true, length = 64)
    private String telefonoHash;

    @Column(unique = true, length = 100)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}