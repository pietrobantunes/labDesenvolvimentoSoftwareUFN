package com.museu.noticias.controller;

import com.museu.noticias.exception.AppException;
import com.museu.noticias.model.Noticia;
import com.museu.noticias.service.NoticiaService;
import com.museu.noticias.util.Formatos;
import com.museu.noticias.util.Imagens;
import com.museu.noticias.util.Mensagens;
import com.museu.noticias.util.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class NoticiaDetalheController {

    @FXML private Button btnSalvar;
    @FXML private Label lblCategoria;
    @FXML private Label lblDestaque;
    @FXML private Label lblTitulo;
    @FXML private Label lblResumo;
    @FXML private Label lblMeta;
    @FXML private Label lblTexto;
    @FXML private ImageView imgCapa;

    private final NoticiaService noticiaService = new NoticiaService();
    private Noticia noticia;
    private Runnable aoVoltar;

    public void exibir(Noticia noticia, Runnable aoVoltar) {
        this.noticia = noticia;
        this.aoVoltar = aoVoltar;

        lblCategoria.setText(noticia.getCategoria() != null ? noticia.getCategoria().getNome() : "");
        lblTitulo.setText(noticia.getTitulo());
        lblResumo.setText(noticia.getResumo());
        lblTexto.setText(noticia.getTexto());

        String autor = noticia.getAutor() != null ? noticia.getAutor().getNome() : "Equipe do Museu";
        String data = noticia.getDataPublicacao() != null
                ? "Publicada em " + Formatos.dataHora(noticia.getDataPublicacao())
                : "Criada em " + Formatos.dataHora(noticia.getDataCriacao()) + " (" + noticia.getSituacao() + ")";
        lblMeta.setText("Por " + autor + " • " + data);

        boolean destaque = noticia.isDestaque();
        lblDestaque.setVisible(destaque);
        lblDestaque.setManaged(destaque);

        Image imagem = Imagens.carregar(noticia.getImagemCapa());
        imgCapa.setImage(imagem);
        boolean temImagem = imagem != null;
        imgCapa.setVisible(temImagem);
        imgCapa.setManaged(temImagem);

        boolean podeSalvar = noticia.getSituacao().name().equals("PUBLICADA");
        btnSalvar.setVisible(podeSalvar);
        btnSalvar.setManaged(podeSalvar);
        if (podeSalvar) {
            atualizarBotaoSalvar();
        }
    }

    private void atualizarBotaoSalvar() {
        try {
            boolean salva = noticiaService.estaSalva(noticia);
            btnSalvar.setText(salva ? "✓ Remover dos salvos" : "🔖 Salvar notícia");
        } catch (AppException e) {
            Mensagens.alertaErro(e.getMessage());
        }
    }

    @FXML
    private void onVoltar() {
        if (aoVoltar != null) {
            aoVoltar.run();
        } else {
            Navegador.abrirConteudo("FeedView");
        }
    }

    @FXML
    private void onSalvarNoticia() {
        try {
            boolean salva = noticiaService.alternarSalva(noticia);
            btnSalvar.setText(salva ? "✓ Remover dos salvos" : "🔖 Salvar notícia");
        } catch (AppException e) {
            Mensagens.alertaErro(e.getMessage());
        }
    }
}
