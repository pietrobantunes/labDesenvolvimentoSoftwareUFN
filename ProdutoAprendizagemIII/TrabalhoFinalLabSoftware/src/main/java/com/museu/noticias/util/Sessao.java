package com.museu.noticias.util;

import com.museu.noticias.exception.NegocioException;
import com.museu.noticias.model.Usuario;

import java.util.function.Predicate;

public final class Sessao {

    private static Usuario usuario;

    private Sessao() {
    }

    public static void iniciar(Usuario usuarioLogado) {
        usuario = usuarioLogado;
    }

    public static void encerrar() {
        usuario = null;
    }

    public static Usuario getUsuario() {
        if (usuario == null) {
            throw new NegocioException("Nenhum usuário logado.");
        }
        return usuario;
    }

    public static boolean isUsuarioLogado(Usuario outro) {
        return usuario != null && usuario.equals(outro);
    }

    public static void exigir(Predicate<Usuario> permissao) {
        if (!permissao.test(getUsuario())) {
            throw new NegocioException("Seu perfil não tem permissão para esta operação.");
        }
    }
}
