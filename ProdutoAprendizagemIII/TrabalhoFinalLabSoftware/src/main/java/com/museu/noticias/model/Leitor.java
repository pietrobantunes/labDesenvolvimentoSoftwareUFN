package com.museu.noticias.model;

public class Leitor extends Usuario {

    @Override
    public Perfil getPerfil() {
        return Perfil.LEITOR;
    }

    @Override
    public boolean podeGerenciarNoticias() {
        return false;
    }

    @Override
    public boolean podeGerenciarCadastros() {
        return false;
    }
}
