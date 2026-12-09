package com.museu.noticias.controller;

import com.museu.noticias.exception.AppException;
import com.museu.noticias.model.Perfil;
import com.museu.noticias.model.Usuario;
import com.museu.noticias.service.UsuarioService;
import com.museu.noticias.util.Mensagens;
import com.museu.noticias.util.Tabelas;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;

public class UsuariosController {

    @FXML private TextField txtBusca;
    @FXML private ComboBox<Perfil> cbFiltroPerfil;
    @FXML private ComboBox<Perfil> cbPerfil;
    @FXML private TableView<Usuario> tblUsuarios;
    @FXML private TableColumn<Usuario, String> colId;
    @FXML private TableColumn<Usuario, String> colNome;
    @FXML private TableColumn<Usuario, String> colEmail;
    @FXML private TableColumn<Usuario, String> colPerfil;
    @FXML private TableColumn<Usuario, String> colAtivo;
    @FXML private Label lblTituloForm;
    @FXML private Label lblMensagem;
    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private PasswordField pwdSenha;
    @FXML private CheckBox chkAtivo;
    @FXML private Button btnAtivarDesativar;

    private final UsuarioService usuarioService = new UsuarioService();
    private Usuario usuarioEmEdicao;

    @FXML
    private void initialize() {
        Tabelas.coluna(colId, Usuario::getId);
        Tabelas.coluna(colNome, Usuario::getNome);
        Tabelas.coluna(colEmail, Usuario::getEmail);
        Tabelas.coluna(colPerfil, Usuario::getPerfil);
        Tabelas.coluna(colAtivo, Usuario::isAtivo);

        ComboBoxes.preencherComOpcaoTodos(cbFiltroPerfil, "Todos os perfis", List.of(Perfil.values()));
        cbPerfil.getItems().setAll(Perfil.values());

        tblUsuarios.getSelectionModel().selectedItemProperty()
                .addListener((obs, antigo, novo) -> preencherFormulario(novo));

        limparFormulario();
        carregarTabela();
    }

    private void carregarTabela() {
        try {
            tblUsuarios.getItems().setAll(
                    usuarioService.pesquisar(txtBusca.getText(), cbFiltroPerfil.getValue())
            );
        } catch (AppException e) {
            Mensagens.erro(lblMensagem, e.getMessage());
        }
    }

    private void preencherFormulario(Usuario usuario) {
        if (usuario == null) {
            return;
        }
        Mensagens.ocultar(lblMensagem);
        usuarioEmEdicao = usuario;
        lblTituloForm.setText("Editar usuário");
        txtNome.setText(usuario.getNome());
        txtEmail.setText(usuario.getEmail());
        pwdSenha.clear();
        pwdSenha.setPromptText("Deixe em branco para manter");
        cbPerfil.setValue(usuario.getPerfil());
        chkAtivo.setSelected(usuario.isAtivo());
        btnAtivarDesativar.setDisable(false);
        btnAtivarDesativar.setText(usuario.isAtivo() ? "Desativar" : "Ativar");
    }

    private void limparFormulario() {
        usuarioEmEdicao = null;
        tblUsuarios.getSelectionModel().clearSelection();
        lblTituloForm.setText("Novo usuário");
        txtNome.clear();
        txtEmail.clear();
        pwdSenha.clear();
        pwdSenha.setPromptText("Obrigatória no cadastro");
        cbPerfil.setValue(Perfil.LEITOR);
        chkAtivo.setSelected(true);
        btnAtivarDesativar.setDisable(true);
        btnAtivarDesativar.setText("Desativar");
    }

    @FXML
    private void onBuscar() {
        carregarTabela();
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
            usuarioService.salvar(
                    usuarioEmEdicao,
                    txtNome.getText(),
                    txtEmail.getText(),
                    pwdSenha.getText(),
                    cbPerfil.getValue(),
                    chkAtivo.isSelected()
            );
            carregarTabela();
            limparFormulario();
            Mensagens.sucesso(lblMensagem, "Usuário salvo com sucesso.");
        } catch (AppException e) {
            Mensagens.erro(lblMensagem, e.getMessage());
        }
    }

    @FXML
    private void onAtivarDesativar() {
        if (usuarioEmEdicao == null) {
            return;
        }
        String acao = usuarioEmEdicao.isAtivo() ? "desativar" : "ativar";
        if (!Mensagens.confirmar("Deseja realmente " + acao + " o usuário \"" + usuarioEmEdicao.getNome() + "\"?")) {
            return;
        }
        Mensagens.ocultar(lblMensagem);
        try {
            usuarioService.alternarAtivo(usuarioEmEdicao);
            carregarTabela();
            limparFormulario();
            Mensagens.sucesso(lblMensagem, "Status do usuário atualizado.");
        } catch (AppException e) {
            Mensagens.erro(lblMensagem, e.getMessage());
        }
    }
}
