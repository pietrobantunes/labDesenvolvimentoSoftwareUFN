package com.museu.noticias.controller;

import com.museu.noticias.exception.AppException;
import com.museu.noticias.model.Categoria;
import com.museu.noticias.model.Noticia;
import com.museu.noticias.model.SituacaoNoticia;
import com.museu.noticias.service.CategoriaService;
import com.museu.noticias.service.NoticiaService;
import com.museu.noticias.util.Formatos;
import com.museu.noticias.util.Imagens;
import com.museu.noticias.util.Mensagens;
import com.museu.noticias.util.Navegador;
import com.museu.noticias.util.Sessao;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;

public class NoticiaFormController {

    @FXML private Label lblTituloForm;
    @FXML private Label lblErro;
    @FXML private Label lblAutor;
    @FXML private Label lblDatas;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtImagemCapa;
    @FXML private TextArea txtResumo;
    @FXML private TextArea txtTexto;
    @FXML private ComboBox<SituacaoNoticia> cbSituacao;
    @FXML private ComboBox<Categoria> cbCategoria;
    @FXML private CheckBox chkDestaque;
    @FXML private ImageView imgPreview;

    private final NoticiaService noticiaService = new NoticiaService();
    private final CategoriaService categoriaService = new CategoriaService();

    private Noticia noticiaEmEdicao;
    private File novaImagem;
    private boolean removerImagem;

    @FXML
    private void initialize() {
        cbSituacao.getItems().setAll(SituacaoNoticia.values());
        cbSituacao.valueProperty().addListener((obs, antiga, nova) -> {
            if (nova == SituacaoNoticia.ARQUIVADA) {
                chkDestaque.setSelected(false);
                chkDestaque.setDisable(true);
            } else {
                chkDestaque.setDisable(false);
            }
        });
    }

    public void configurar(Noticia noticia) {
        this.noticiaEmEdicao = noticia;
        this.novaImagem = null;
        this.removerImagem = false;
        Mensagens.ocultar(lblErro);

        try {
            List<Categoria> ativas = categoriaService.listarAtivas();
            cbCategoria.getItems().setAll(ativas);
            if (noticia != null && noticia.getCategoria() != null
                    && !cbCategoria.getItems().contains(noticia.getCategoria())) {
                cbCategoria.getItems().add(noticia.getCategoria());
            }
        } catch (AppException e) {
            Mensagens.erro(lblErro, e.getMessage());
        }

        if (noticia == null) {
            lblTituloForm.setText("Nova notícia");
            cbSituacao.setValue(SituacaoNoticia.RASCUNHO);
            lblAutor.setText(Sessao.getUsuario().getNome());
            lblDatas.setText("Criada em: — | Publicada em: —");
            chkDestaque.setSelected(false);
            txtImagemCapa.clear();
            imgPreview.setImage(null);
            return;
        }

        lblTituloForm.setText("Editar notícia");
        txtTitulo.setText(noticia.getTitulo());
        txtResumo.setText(noticia.getResumo());
        txtTexto.setText(noticia.getTexto());
        cbSituacao.setValue(noticia.getSituacao());
        cbCategoria.setValue(noticia.getCategoria());
        chkDestaque.setSelected(noticia.isDestaque());
        lblAutor.setText(noticia.getAutor() != null ? noticia.getAutor().getNome() : "—");
        lblDatas.setText("Criada em: " + Formatos.dataHora(noticia.getDataCriacao())
                + " | Publicada em: " + Formatos.dataHora(noticia.getDataPublicacao()));
        txtImagemCapa.setText(Formatos.texto(noticia.getImagemCapa()));
        imgPreview.setImage(Imagens.carregar(noticia.getImagemCapa()));
    }

    @FXML
    private void onSalvar() {
        Mensagens.ocultar(lblErro);
        try {
            noticiaService.salvar(
                    noticiaEmEdicao,
                    txtTitulo.getText(),
                    txtResumo.getText(),
                    txtTexto.getText(),
                    cbCategoria.getValue(),
                    cbSituacao.getValue(),
                    chkDestaque.isSelected(),
                    novaImagem,
                    removerImagem
            );
            Navegador.abrirConteudo("GerenciarNoticiasView");
        } catch (AppException e) {
            Mensagens.erro(lblErro, e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        Navegador.abrirConteudo("GerenciarNoticiasView");
    }

    @FXML
    private void onEscolherImagem() {
        FileChooser seletor = new FileChooser();
        seletor.setTitle("Selecionar imagem de capa");
        seletor.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.webp")
        );
        File arquivo = seletor.showOpenDialog(txtTitulo.getScene().getWindow());
        if (arquivo != null) {
            novaImagem = arquivo;
            removerImagem = false;
            txtImagemCapa.setText(arquivo.getAbsolutePath());
            imgPreview.setImage(new Image(arquivo.toURI().toString(), true));
        }
    }

    @FXML
    private void onRemoverImagem() {
        novaImagem = null;
        removerImagem = true;
        txtImagemCapa.clear();
        imgPreview.setImage(null);
    }
}
