package com.fexsolutions.barriomarket.config;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void errorInesperadoDevuelve500SinExponerDetallesInternos() throws Exception {
        ResponseEntity<Map<String, String>> r =
                handler.inesperado(new RuntimeException("password authentication failed for user barrio"));

        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(r.getBody().get("error")).doesNotContain("barrio").doesNotContain("password");
    }

    @Test
    void erroresPropiosDeSpringConservanSuCodigo() throws Exception {
        ResponseEntity<Map<String, String>> r =
                handler.inesperado(new HttpRequestMethodNotSupportedException("POST"));

        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Test
    void accesoDenegadoNoSeConvierteEn500() {
        assertThatThrownBy(() -> handler.inesperado(new AccessDeniedException("no")))
                .isInstanceOf(AccessDeniedException.class);
    }
}