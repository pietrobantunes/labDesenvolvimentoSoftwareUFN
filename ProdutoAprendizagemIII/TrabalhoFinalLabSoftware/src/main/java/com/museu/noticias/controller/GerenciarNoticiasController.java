package com.museu.noticias.controller;

import com.museu.noticias.exception.AppException;
import com.museu.noticias.model.Categoria;
import com.museu.noticias.model.Noticia;
import com.museu.noticias.model.SituacaoNoticia;
import com.museu.noticias.service.CategoriaService;
import com.museu.noticias.service.NoticiaService;
import com.museu.noticias.util.Formatos;
import com.museu.noticias.util.Mensagens;
import com.museu.noticias.util.Navegador;
import com.museu.noticias.util.Tabelas;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;

public class GerenciarNoticiasController {

    @FXML private TextField txtFiltroTitulo;
    @FXML private ComboBox<SituacaoNoticia> cbFiltroSituacao;
    @FXML private ComboBox<Categoria> cbFiltroCategoria;
    @FXML private TableView<Noticia> tblNoticias;
    @FXML private TableColumn<Noticia, String> colId;
    @FXML private TableColumn<Noticia, String> colTitulo;
    @FXML private TableColumn<Noticia, String> colCategoria;
    @FXML private TableColumn<Noticia, String> colAutor;
    @FXML private TableColumn<Noticia, String> colSituacao;
    @FXML private TableColumn<Noticia, String> colDestaque;
    @FXML private TableColumn<Noticia, String> colDataPublicacao;
    @FXML private Button btnEditar;
    @FXML private Button btnVisualizar;
    @FXML private Button btnPublicar;
    @FXML private Button btnArquivar;
    @FXML private Button btnDestaque;
    @FXML private Button btnExcluir;

    private final NoticiaService noticiaService = new NoticiaService();
    private final CategoriaService categoriaService = new CategoriaService();

    @FXML
    private void initialize() {
        configurarTabela();
        carregarFiltros();
        atualizarBotoes(null);
        tblNoticias.getSelectionModel().selectedItemProperty()
                .addListener((obs, antigo, novo) -> atualizarBotoes(novo));
        carregarNoticias();
    }

    private void configurarTabela() {
        Tabelas.coluna(colId, Noticia::getId);
        Tabelas.coluna(colTitulo, Noticia::getTitulo);
        Tabelas.coluna(colCategoria, n -> n.getCategoria() != null ? n.getCategoria().getNome() : "");
        Tabelas.coluna(colAutor, n -> n.getAutor() != null ? n.getAutor().getNome() : "");
        Tabelas.coluna(colSituacao, Noticia::getSituacao);
        Tabelas.coluna(colDestaque, Noticia::isDestaque);
        Tabelas.coluna(colDataPublicacao, n -> Formatos.dataHora(n.getDataPublicacao()));
    }

    private void carregarFiltros() {
        ComboBoxes.preencherComOpcaoTodos(cbFiltroSituacao, "Todas as situações", List.of(SituacaoNoticia.values()));
        try {
            ComboBoxes.preencherComOpcaoTodos(cbFiltroCategoria, "Todas as categorias", categoriaService.listarTodas());
        } catch (AppException e) {
            Mensagens.alertaErro(e.getMessage());
        }
    }

    private void carregarNoticias() {
        try {
            List<Noticia> lista = noticiaService.pesquisar(
                    txtFiltroTitulo.getText(),
                    cbFiltroSituacao.getValue(),
                    cbFiltroCategoria.getValue()
            );
            tblNoticias.getItems().setAll(lista);
            atualizarBotoes(tblNoticias.getSelectionModel().getSelectedItem());
        } catch (AppException e) {
            Mensagens.alertaErro(e.getMessage());
        }
    }

    private void atualizarBotoes(Noticia selecionada) {
        boolean semSelecao = selecionada == null;
        btnEditar.setDisable(semSelecao);
        btnVisualizar.setDisable(semSelecao);
        btnPublicar.setDisable(semSelecao || selecionada.getSituacao() == SituacaoNoticia.PUBLICADA);
        btnArquivar.setDisable(semSelecao || selecionada.getSituacao() == SituacaoNoticia.ARQUIVADA);
        btnDestaque.setDisable(semSelecao || selecionada.getSituacao() == SituacaoNoticia.ARQUIVADA);
        btnExcluir.setDisable(semSelecao);
    }

    private Noticia noticiaSelecionada() {
        return tblNoticias.getSelectionModel().getSelectedItem();
    }

    @FXML
    private void onNova() {
        NoticiaFormController form = Navegador.abrirConteudo("NoticiaFormView");
        form.configurar(null);
    }

    @FXML
    private void onFiltrar() {
        carregarNoticias();
    }

    @FXML
    private void onLimparFiltros() {
        txtFiltroTitulo.clear();
        cbFiltroSituacao.getSelectionModel().selectFirst();
        cbFiltroCategoria.getSelectionModel().selectFirst();
        carregarNoticias();
    }

    @FXML
    private void onEditar() {
        Noticia selecionada = noticiaSelecionada();
        if (selecionada == null) return;
        NoticiaFormController form = Navegador.abrirConteudo("NoticiaFormView");
        form.configurar(selecionada);
    }

    @FXML
    private void onVisualizar() {
        Noticia selecionada = noticiaSelecionada();
        if (selecionada == null) return;
        NoticiaDetalheController detalhe = Navegador.abrirConteudo("NoticiaDetalheView");
        detalhe.exibir(selecionada, () -> Navegador.abrirConteudo("GerenciarNoticiasView"));
    }

    @FXML
    private void onPublicar() {
        Noticia selecionada = noticiaSelecionada();
        if (selecionada == null) return;
        try {
            noticiaService.publicar(selecionada);
            carregarNoticias();
        } catch (AppException e) {
            Mensagens.alertaErro(e.getMessage());
        }
    }

    @FXML
    private void onArquivar() {
        Noticia selecionada = noticiaSelecionada();
        if (selecionada == null) return;
        try {
            noticiaService.arquivar(selecionada);
            carregarNoticias();
        } catch (AppException e) {
            Mensagens.alertaErro(e.getMessage());
        }
    }

    @FXML
    private void onAlternarDestaque() {
        Noticia selecionada = noticiaSelecionada();
        if (selecionada == null) return;
        try {
            noticiaService.alternarDestaque(selecionada);
            carregarNoticias();
        } catch (AppException e) {
            Mensagens.alertaErro(e.getMessage());
        }
    }

    @FXML
    private void onExcluir() {
        Noticia selecionada = noticiaSelecionada();
        if (selecionada == null) return;
        if (!selecionada.isRascunho()) {
            Mensagens.alertaErro("Somente notícias em rascunho podem ser excluídas. Para retirar do feed, arquive a notícia.");
            return;
        }
        if (!Mensagens.confirmar("Deseja realmente excluir o rascunho \"" + selecionada.getTitulo() + "\"?")) {
            return;
        }
        try {
            noticiaService.excluir(selecionada);
            carregarNoticias();
        } catch (AppException e) {
            Mensagens.alertaErro(e.getMessage());
        }
    }
}
