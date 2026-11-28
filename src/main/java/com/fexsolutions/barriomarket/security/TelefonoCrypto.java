package com.fexsolutions.barriomarket.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

/** Cifra teléfonos con AES-256-GCM y calcula su huella HMAC-SHA256 para poder buscarlos. */
@Component
public class TelefonoCrypto {

    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;

    private final SecretKeySpec claveAes;
    private final SecretKeySpec claveHmac;
    private final SecureRandom azar = new SecureRandom();

    public TelefonoCrypto(@Value("${app.crypto.key}") String claveBase64) {
        byte[] raw;
        try {
            raw = Base64.getDecoder().decode(claveBase64.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("app.crypto.key no es Base64 válido");
        }
        if (raw.length != 32) {
            throw new IllegalStateException("app.crypto.key debe tener 32 bytes (en Base64)");
        }
        this.claveAes = new SecretKeySpec(raw, "AES");
        this.claveHmac = new SecretKeySpec(derivar(raw), "HmacSHA256");
    }

    private static byte[] derivar(byte[] raw) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            sha.update(raw);
            sha.update("telefono-hash".getBytes(StandardCharsets.UTF_8));
            return sha.digest();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    public String cifrar(String claro) {
        try {
            byte[] iv = new byte[IV_BYTES];
            azar.nextBytes(iv);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE, claveAes, new GCMParameterSpec(TAG_BITS, iv));
            byte[] cifrado = c.doFinal(claro.getBytes(StandardCharsets.UTF_8));
            byte[] todo = ByteBuffer.allocate(iv.length + cifrado.length).put(iv).put(cifrado).array();
            return Base64.getEncoder().encodeToString(todo);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo cifrar", e);
        }
    }

    public String descifrar(String guardado) {
        try {
            byte[] todo = Base64.getDecoder().decode(guardado);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.DECRYPT_MODE, claveAes, new GCMParameterSpec(TAG_BITS, todo, 0, IV_BYTES));
            return new String(c.doFinal(todo, IV_BYTES, todo.length - IV_BYTES), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new IllegalStateException("No se pudo descifrar (¿clave incorrecta?)", e);
        }
    }

    public String hash(String telefono) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(claveHmac);
            return HexFormat.of().formatHex(mac.doFinal(telefono.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo calcular la huella", e);
        }
    }
}