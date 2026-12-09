package com.museu.noticias.service;

import com.museu.noticias.exception.NegocioException;
import com.museu.noticias.util.Formatos;

import java.util.regex.Pattern;

final class Validacao {

    static final int TAMANHO_MINIMO_SENHA = 6;
    private static final Pattern PADRAO_EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private Validacao() {
    }

    static String textoObrigatorio(String valor, String campo, int tamanhoMaximo) {
        String limpo = Formatos.texto(valor);
        if (limpo.isEmpty()) {
            throw new NegocioException("Informe o campo " + campo + ".");
        }
        if (tamanhoMaximo > 0 && limpo.length() > tamanhoMaximo) {
            throw new NegocioException("O campo " + campo + " deve ter no máximo " + tamanhoMaximo + " caracteres.");
        }
        return limpo;
    }

    static String textoOpcional(String valor, String campo, int tamanhoMaximo) {
        String limpo = Formatos.textoOuNulo(valor);
        if (limpo != null && tamanhoMaximo > 0 && limpo.length() > tamanhoMaximo) {
            throw new NegocioException("O campo " + campo + " deve ter no máximo " + tamanhoMaximo + " caracteres.");
        }
        return limpo;
    }

    static String emailObrigatorio(String email) {
        String limpo = textoObrigatorio(email, "E-mail", 150).toLowerCase();
        if (!PADRAO_EMAIL.matcher(limpo).matches()) {
            throw new NegocioException("Informe um e-mail válido.");
        }
        return limpo;
    }

    static void senhaValida(String senha) {
        if (senha == null || senha.length() < TAMANHO_MINIMO_SENHA) {
            throw new NegocioException("A senha deve ter no mínimo " + TAMANHO_MINIMO_SENHA + " caracteres.");
        }
    }

    static <T> T obrigatorio(T valor, String campo) {
        if (valor == null) {
            throw new NegocioException("Selecione o campo " + campo + ".");
        }
        return valor;
    }
}
