package com.museu.noticias.controller;

import com.museu.noticias.model.Noticia;
import com.museu.noticias.util.Formatos;
import com.museu.noticias.util.Imagens;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;

public class NoticiaCardController {

    private static final String CSS_DESTAQUE = "cartao-destaque";

    @FXML private HBox cartaoRaiz;
    @FXML private ImageView imgCapa;
    @FXML private Label lblCategoria;
    @FXML private Label lblDestaque;
    @FXML private Label lblTitulo;
    @FXML private Label lblResumo;
    @FXML private Label lblMeta;

    private Runnable aoAbrir;

    public void configurar(Noticia noticia, Runnable aoAbrir) {
        this.aoAbrir = aoAbrir;

        lblCategoria.setText(noticia.getCategoria() != null ? noticia.getCategoria().getNome() : "");
        lblTitulo.setText(noticia.getTitulo());
        lblResumo.setText(noticia.getResumo());

        String autor = noticia.getAutor() != null ? noticia.getAutor().getNome() : "Equipe do Museu";
        lblMeta.setText("Por " + autor + " • " + Formatos.dataHora(noticia.getDataPublicacao()));

        boolean destaque = noticia.isDestaque();
        lblDestaque.setVisible(destaque);
        lblDestaque.setManaged(destaque);
        cartaoRaiz.getStyleClass().remove(CSS_DESTAQUE);
        if (destaque) {
            cartaoRaiz.getStyleClass().add(CSS_DESTAQUE);
        }

        Image imagem = Imagens.carregar(noticia.getImagemCapa());
        imgCapa.setImage(imagem);
        imgCapa.setVisible(imagem != null);
    }

    @FXML
    private void onAbrir(MouseEvent event) {
        if (aoAbrir != null) {
            aoAbrir.run();
        }
    }
}
