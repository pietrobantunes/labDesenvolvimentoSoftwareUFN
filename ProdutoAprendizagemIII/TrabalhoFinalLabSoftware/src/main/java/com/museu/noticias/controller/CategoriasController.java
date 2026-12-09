package com.museu.noticias.controller;

import com.museu.noticias.exception.AppException;
import com.museu.noticias.model.Categoria;
import com.museu.noticias.service.CategoriaService;
import com.museu.noticias.util.Mensagens;
import com.museu.noticias.util.Tabelas;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class CategoriasController {

    @FXML private TableView<Categoria> tblCategorias;
    @FXML private TableColumn<Categoria, String> colId;
    @FXML private TableColumn<Categoria, String> colNome;
    @FXML private TableColumn<Categoria, String> colDescricao;
    @FXML private TableColumn<Categoria, String> colAtiva;
    @FXML private Label lblTituloForm;
    @FXML private Label lblMensagem;
    @FXML private TextField txtNome;
    @FXML private TextArea txtDescricao;
    @FXML private CheckBox chkAtiva;
    @FXML private Button btnExcluir;

    private final CategoriaService categoriaService = new CategoriaService();
    private Categoria categoriaEmEdicao;

    @FXML
    private void initialize() {
        Tabelas.coluna(colId, Categoria::getId);
        Tabelas.coluna(colNome, Categoria::getNome);
        Tabelas.coluna(colDescricao, Categoria::getDescricao);
        Tabelas.coluna(colAtiva, Categoria::isAtiva);

        tblCategorias.getSelectionModel().selectedItemProperty()
                .addListener((obs, antiga, nova) -> preencherFormulario(nova));

        limparFormulario();
        carregarTabela();
    }

    private void carregarTabela() {
        try {
            tblCategorias.getItems().setAll(categoriaService.listarTodas());
        } catch (AppException e) {
            Mensagens.erro(lblMensagem, e.getMessage());
        }
    }

    private void preencherFormulario(Categoria categoria) {
        if (categoria == null) {
            return;
        }
        Mensagens.ocultar(lblMensagem);
        categoriaEmEdicao = categoria;
        lblTituloForm.setText("Editar categoria");
        txtNome.setText(categoria.getNome());
        txtDescricao.setText(categoria.getDescricao() == null ? "" : categoria.getDescricao());
        chkAtiva.setSelected(categoria.isAtiva());
        btnExcluir.setDisable(false);
    }

    private void limparFormulario() {
        categoriaEmEdicao = null;
        tblCategorias.getSelectionModel().clearSelection();
        lblTituloForm.setText("Nova categoria");
        txtNome.clear();
        txtDescricao.clear();
        chkAtiva.setSelected(true);
        btnExcluir.setDisable(true);
    }

    @FXML
    private void onNovo() {
        Mensagens.ocultar(lblMensagem);
        limparFormulario();
    }

    @FXML
    private void onSalvar() {
        Mensagens.ocultar(lblMensagem);
        try {
            categoriaService.salvar(
                    categoriaEmEdicao,
                    txtNome.getText(),
                    txtDescricao.getText(),
                    chkAtiva.isSelected()
            );
            carregarTabela();
            limparFormulario();
            Mensagens.sucesso(lblMensagem, "Categoria salva com sucesso.");
        } catch (AppException e) {
            Mensagens.erro(lblMensagem, e.getMessage());
        }
    }

    @FXML
    private void onExcluir() {
        if (categoriaEmEdicao == null) {
            return;
        }
        if (!Mensagens.confirmar("Deseja realmente excluir a categoria \"" + categoriaEmEdicao.getNome() + "\"?")) {
            return;
        }
        Mensagens.ocultar(lblMensagem);
        try {
            categoriaService.excluir(categoriaEmEdicao);
            carregarTabela();
            limparFormulario();
            Mensagens.sucesso(lblMensagem, "Categoria excluída com sucesso.");
        } catch (AppException e) {
            Mensagens.erro(lblMensagem, e.getMessage());
        }
    }
}
