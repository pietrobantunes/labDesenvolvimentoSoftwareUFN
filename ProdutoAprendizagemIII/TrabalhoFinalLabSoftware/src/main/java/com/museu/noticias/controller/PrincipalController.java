package com.museu.noticias.controller;

import com.museu.noticias.model.Usuario;
import com.museu.noticias.service.AutenticacaoService;
import com.museu.noticias.util.Navegador;
import com.museu.noticias.util.Sessao;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.StackPane;

import java.util.List;

public class PrincipalController {

    private static final String CSS_MENU_ATIVO = "botao-menu-ativo";

    @FXML private Label lblUsuarioLogado;
    @FXML private Label lblPerfil;
    @FXML private Button btnFeed;
    @FXML private Button btnNoticiasSalvas;
    @FXML private Button btnGerenciarNoticias;
    @FXML private Button btnCategorias;
    @FXML private Button btnUsuarios;
    @FXML private Button btnMeuPerfil;
    @FXML private Button btnSair;
    @FXML private Separator sepEditor;
    @FXML private Separator sepAdmin;
    @FXML private StackPane areaConteudo;

    private final AutenticacaoService autenticacaoService = new AutenticacaoService();
    private List<Button> botoesMenu;

    @FXML
    private void initialize() {
        Navegador.definirAreaConteudo(areaConteudo);
        botoesMenu = List.of(btnFeed, btnNoticiasSalvas, btnGerenciarNoticias, btnCategorias, btnUsuarios, btnMeuPerfil);
        atualizarCabecalho();
        aplicarPermissoes();
        onFeed();
    }

    public void atualizarCabecalho() {
        Usuario logado = Sessao.getUsuario();
        lblUsuarioLogado.setText(logado.getNome());
        lblPerfil.setText(logado.getPerfil().toString().toUpperCase());
    }

    private void aplicarPermissoes() {
        Usuario logado = Sessao.getUsuario();
        boolean editor = logado.podeGerenciarNoticias();
        boolean admin = logado.podeGerenciarCadastros();

        definirVisibilidade(sepEditor, editor);
        definirVisibilidade(btnGerenciarNoticias, editor);
        definirVisibilidade(sepAdmin, admin);
        definirVisibilidade(btnCategorias, admin);
        definirVisibilidade(btnUsuarios, admin);
    }

    private void definirVisibilidade(Node node, boolean visivel) {
        node.setVisible(visivel);
        node.setManaged(visivel);
    }

    private void marcarBotaoAtivo(Button ativo) {
        for (Button botao : botoesMenu) {
            botao.getStyleClass().remove(CSS_MENU_ATIVO);
        }
        if (ativo != null) {
            ativo.getStyleClass().add(CSS_MENU_ATIVO);
        }
    }

    @FXML
    private void onFeed() {
        marcarBotaoAtivo(btnFeed);
        Navegador.abrirConteudo("FeedView");
    }

    @FXML
    private void onNoticiasSalvas() {
        marcarBotaoAtivo(btnNoticiasSalvas);
        FeedController controller = Navegador.abrirConteudo("FeedView");
        controller.configurarModoSalvas();
    }

    @FXML
    private void onGerenciarNoticias() {
        marcarBotaoAtivo(btnGerenciarNoticias);
        Navegador.abrirConteudo("GerenciarNoticiasView");
    }

    @FXML
    private void onCategorias() {
        marcarBotaoAtivo(btnCategorias);
        Navegador.abrirConteudo("CategoriasView");
    }

    @FXML
    private void onUsuarios() {
        marcarBotaoAtivo(btnUsuarios);
        Navegador.abrirConteudo("UsuariosView");
    }

    @FXML
    private void onMeuPerfil() {
        marcarBotaoAtivo(btnMeuPerfil);
        MeuPerfilController controller = Navegador.abrirConteudo("MeuPerfilView");
        controller.aoAtualizarPerfil(this::atualizarCabecalho);
    }

    @FXML
    private void onSair() {
        autenticacaoService.logout();
        Navegador.abrirJanela("LoginView");
    }
}
