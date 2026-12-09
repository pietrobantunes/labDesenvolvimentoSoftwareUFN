package com.museu.noticias.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ModeloDominioTest {

    @Test
    void deveRespeitarPermissoesPorPerfil() {
        Usuario leitor = Perfil.LEITOR.novoUsuario();
        Usuario editor = Perfil.EDITOR.novoUsuario();
        Usuario admin = Perfil.ADMINISTRADOR.novoUsuario();

        assertFalse(leitor.podeGerenciarNoticias());
        assertFalse(leitor.podeGerenciarCadastros());

        assertTrue(editor.podeGerenciarNoticias());
        assertFalse(editor.podeGerenciarCadastros());

        assertTrue(admin.podeGerenciarNoticias());
        assertTrue(admin.podeGerenciarCadastros());
    }

    @Test
    void devePreservarDataPrimeiraPublicacaoERemoverDestaqueAoArquivar() {
        Noticia noticia = new Noticia();
        noticia.setDestaque(true);

        noticia.alterarSituacao(SituacaoNoticia.PUBLICADA);
        LocalDateTime primeiraPublicacao = noticia.getDataPublicacao();
        assertNotNull(primeiraPublicacao);
        assertEquals(SituacaoNoticia.PUBLICADA, noticia.getSituacao());
        assertTrue(noticia.isDestaque());

        noticia.alterarSituacao(SituacaoNoticia.ARQUIVADA);
        assertEquals(SituacaoNoticia.ARQUIVADA, noticia.getSituacao());
        assertFalse(noticia.isDestaque());

        noticia.alterarSituacao(SituacaoNoticia.PUBLICADA);
        assertEquals(primeiraPublicacao, noticia.getDataPublicacao());
    }
}
