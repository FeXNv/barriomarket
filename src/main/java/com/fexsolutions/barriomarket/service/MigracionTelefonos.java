package com.fexsolutions.barriomarket.service;

import com.fexsolutions.barriomarket.security.TelefonoCrypto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/** Temporal: cifra los teléfonos antiguos. Se puede borrar tras la primera ejecución. */
@Component
@RequiredArgsConstructor
@Slf4j
public class MigracionTelefonos implements ApplicationRunner {

    private final JdbcTemplate jdbc;
    private final TelefonoCrypto crypto;

    @Override
    public void run(ApplicationArguments args) {
        List<Map<String, Object>> filas = jdbc.queryForList(
                "SELECT id_usuario, telefono FROM usuario WHERE telefono_hash IS NULL");
        for (Map<String, Object> f : filas) {
            String tel = ((String) f.get("telefono")).trim();
            jdbc.update("UPDATE usuario SET telefono = ?, telefono_hash = ? WHERE id_usuario = ?",
                    crypto.cifrar(tel), crypto.hash(tel), f.get("id_usuario"));
        }
        if (!filas.isEmpty()) {
            log.info("Teléfonos migrados a formato cifrado: {}", filas.size());
        }
    }
}