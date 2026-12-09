package com.museu.noticias.model;

import java.time.LocalDateTime;

public class Noticia extends Entidade {

    private String titulo;
    private String resumo;
    private String texto;
    private String imagemCapa;
    private Categoria categoria;
    private Usuario autor;
    private SituacaoNoticia situacao = SituacaoNoticia.RASCUNHO;
    private boolean destaque;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataPublicacao;

    public void alterarSituacao(SituacaoNoticia novaSituacao) {
        situacao = novaSituacao;
        if (novaSituacao == SituacaoNoticia.PUBLICADA && dataPublicacao == null) {
            dataPublicacao = LocalDateTime.now();
        }
        if (novaSituacao == SituacaoNoticia.ARQUIVADA) {
            destaque = false;
        }
    }

    public boolean isRascunho() {
        return situacao == SituacaoNoticia.RASCUNHO;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getResumo() {
        return resumo;
    }

    public void setResumo(String resumo) {
        this.resumo = resumo;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public String getImagemCapa() {
        return imagemCapa;
    }

    public void setImagemCapa(String imagemCapa) {
        this.imagemCapa = imagemCapa;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Usuario getAutor() {
        return autor;
    }

    public void setAutor(Usuario autor) {
        this.autor = autor;
    }

    public SituacaoNoticia getSituacao() {
        return situacao;
    }

    public void setSituacao(SituacaoNoticia situacao) {
        this.situacao = situacao;
    }

    public boolean isDestaque() {
        return destaque;
    }

    public void setDestaque(boolean destaque) {
        this.destaque = destaque;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public LocalDateTime getDataPublicacao() {
        return dataPublicacao;
    }

    public void setDataPublicacao(LocalDateTime dataPublicacao) {
        this.dataPublicacao = dataPublicacao;
    }
}
