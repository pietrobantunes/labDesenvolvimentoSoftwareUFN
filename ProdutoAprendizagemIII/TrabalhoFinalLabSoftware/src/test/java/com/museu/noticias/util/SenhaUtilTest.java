package com.museu.noticias.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SenhaUtilTest {

    @Test
    void deveGerarEVerificarHashComSalt() {
        String hash1 = SenhaUtil.gerarHash("segredo123");
        String hash2 = SenhaUtil.gerarHash("segredo123");

        assertTrue(hash1.startsWith("pbkdf2$65536$"));
        assertNotEquals(hash1, hash2);
        assertTrue(SenhaUtil.verificar("segredo123", hash1));
        assertFalse(SenhaUtil.verificar("outraSenha", hash1));
        assertFalse(SenhaUtil.verificar(null, hash1));
        assertFalse(SenhaUtil.verificar("segredo123", "formato_invalido"));
    }

    @Test
    void deveValidarHashesDaCargaInicial() {
        assertTrue(SenhaUtil.verificar("admin123",
                "pbkdf2$65536$0k5guTvFbSdfL85Z+JzQTA==$+brCHIIPy1Co04wolTpcLUqPBJ1pir4Vh9XMg95RMP0="));
        assertTrue(SenhaUtil.verificar("editor123",
                "pbkdf2$65536$imTm52t6eQ6lOUzQOl2LoQ==$hC8F/snNtrDow5//kaDAAB6Ad5YII3mCs+FhBf7rg5I="));
        assertTrue(SenhaUtil.verificar("leitor123",
                "pbkdf2$65536$m1MW6XUNjMeFMzgjxpocbA==$lDvcORmknF9t+LiY4u7IEtNSk7wapQc2gEFHbAL5ViU="));
    }
}
