package com.museu.noticias.model;

public class Administrador extends Usuario {

    @Override
    public Perfil getPerfil() {
        return Perfil.ADMINISTRADOR;
    }

    @Override
    public boolean podeGerenciarNoticias() {
        return true;
    }

    @Override
    public boolean podeGerenciarCadastros() {
        return true;
    }
}
