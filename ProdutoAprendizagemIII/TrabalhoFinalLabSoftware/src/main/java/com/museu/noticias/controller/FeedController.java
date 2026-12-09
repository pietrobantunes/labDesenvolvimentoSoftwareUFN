package com.museu.noticias.controller;

import com.museu.noticias.exception.AppException;
import com.museu.noticias.model.Categoria;
import com.museu.noticias.model.Noticia;
import com.museu.noticias.service.CategoriaService;
import com.museu.noticias.service.NoticiaService;
import com.museu.noticias.util.Mensagens;
import com.museu.noticias.util.Navegador;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

public class FeedController {

    @FXML private Label lblTituloPagina;
    @FXML private Label lblSecaoRecentes;
    @FXML private Label lblVazio;
    @FXML private HBox boxFiltros;
    @FXML private TextField txtBusca;
    @FXML private ComboBox<Categoria> cbCategoria;
    @FXML private VBox secaoDestaques;
    @FXML private VBox boxDestaques;
    @FXML private VBox boxNoticias;

    private final NoticiaService noticiaService = new NoticiaService();
    private final CategoriaService categoriaService = new CategoriaService();
    private boolean modoSalvas;

    @FXML
    private void initialize() {
        carregarCategorias();
        carregarNoticias();
    }

    public void configurarModoSalvas() {
        modoSalvas = true;
        lblTituloPagina.setText("Notícias salvas");
        lblSecaoRecentes.setText("Salvas para ler depois");
        lblVazio.setText("Você ainda não salvou nenhuma notícia.");
        definirVisibilidade(boxFiltros, false);
        definirVisibilidade(secaoDestaques, false);
        carregarNoticias();
    }

    private void carregarCategorias() {
        try {
            ComboBoxes.preencherComOpcaoTodos(cbCategoria, "Todas as categorias", categoriaService.listarTodas());
        } catch (AppException e) {
            Mensagens.alertaErro(e.getMessage());
        }
    }

    private void carregarNoticias() {
        boxDestaques.getChildren().clear();
        boxNoticias.getChildren().clear();

        try {
            List<Noticia> noticias = modoSalvas
                    ? noticiaService.listarSalvas()
                    : noticiaService.listarFeed(txtBusca.getText(), cbCategoria.getValue());

            if (modoSalvas) {
                definirVisibilidade(secaoDestaques, false);
                for (Noticia noticia : noticias) {
                    boxNoticias.getChildren().add(criarCartao(noticia));
                }
            } else {
                for (Noticia noticia : noticias) {
                    if (noticia.isDestaque()) {
                        boxDestaques.getChildren().add(criarCartao(noticia));
                    } else {
                        boxNoticias.getChildren().add(criarCartao(noticia));
                    }
                }
                boolean temDestaques = !boxDestaques.getChildren().isEmpty();
                definirVisibilidade(secaoDestaques, temDestaques);
            }

            boolean vazio = boxDestaques.getChildren().isEmpty() && boxNoticias.getChildren().isEmpty();
            definirVisibilidade(lblVazio, vazio);
            definirVisibilidade(lblSecaoRecentes, !boxNoticias.getChildren().isEmpty());
        } catch (AppException e) {
            Mensagens.alertaErro(e.getMessage());
        }
    }

    private Node criarCartao(Noticia noticia) {
        Navegador.Tela<NoticiaCardController> tela = Navegador.carregar("NoticiaCardView");
        tela.controller().configurar(noticia, () -> abrirDetalhe(noticia));
        return tela.raiz();
    }

    private void abrirDetalhe(Noticia noticia) {
        String termoAtual = txtBusca.getText();
        Categoria categoriaAtual = cbCategoria.getValue();
        boolean emSalvas = modoSalvas;

        NoticiaDetalheController detalhe = Navegador.abrirConteudo("NoticiaDetalheView");
        detalhe.exibir(noticia, () -> {
            FeedController feed = Navegador.abrirConteudo("FeedView");
            if (emSalvas) {
                feed.configurarModoSalvas();
            } else {
                feed.aplicarFiltros(termoAtual, categoriaAtual);
            }
        });
    }

    private void aplicarFiltros(String termo, Categoria categoria) {
        txtBusca.setText(termo);
        cbCategoria.setValue(categoria);
        carregarNoticias();
    }

    private void definirVisibilidade(Node node, boolean visivel) {
        node.setVisible(visivel);
        node.setManaged(visivel);
    }

    @FXML
    private void onAtualizar() {
        if (!modoSalvas) {
            Categoria selecionada = cbCategoria.getValue();
            carregarCategorias();
            if (selecionada != null) {
                cbCategoria.setValue(selecionada);
            }
        }
        carregarNoticias();
    }

    @FXML
    private void onBuscar() {
        carregarNoticias();
    }

    @FXML
    private void onLimparFiltros() {
        txtBusca.clear();
        cbCategoria.getSelectionModel().selectFirst();
        carregarNoticias();
    }
}
