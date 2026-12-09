package com.museu.noticias.model;

public class Editor extends Usuario {

    @Override
    public Perfil getPerfil() {
        return Perfil.EDITOR;
    }

    @Override
    public boolean podeGerenciarNoticias() {
        return true;
    }

    @Override
    public boolean podeGerenciarCadastros() {
        return false;
    }
}
