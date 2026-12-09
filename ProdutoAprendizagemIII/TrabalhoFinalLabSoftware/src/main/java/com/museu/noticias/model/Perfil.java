package com.museu.noticias.model;

public enum Perfil {
    ADMINISTRADOR("Administrador"),
    EDITOR("Editor"),
    LEITOR("Leitor");

    private final String descricao;

    Perfil(String descricao) {
        this.descricao = descricao;
    }

    public Usuario novoUsuario() {
        return switch (this) {
            case ADMINISTRADOR -> new Administrador();
            case EDITOR -> new Editor();
            case LEITOR -> new Leitor();
        };
    }

    @Override
    public String toString() {
        return descricao;
    }
}
