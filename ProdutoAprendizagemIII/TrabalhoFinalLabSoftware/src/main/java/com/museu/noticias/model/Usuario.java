package com.museu.noticias.model;

import java.time.LocalDateTime;

public abstract class Usuario extends Entidade {

    private String nome;
    private String email;
    private String senhaHash;
    private boolean ativo = true;
    private LocalDateTime dataCadastro;

    public abstract Perfil getPerfil();

    public abstract boolean podeGerenciarNoticias();

    public abstract boolean podeGerenciarCadastros();

    public Usuario comPerfil(Perfil perfil) {
        if (perfil == getPerfil()) return this;
        Usuario copia = perfil.novoUsuario();
        copia.setId(getId());
        copia.nome = nome;
        copia.email = email;
        copia.senhaHash = senhaHash;
        copia.ativo = ativo;
        copia.dataCadastro = dataCadastro;
        return copia;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDateTime dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    @Override
    public String toString() {
        return nome;
    }
}
