package com.museu.noticias.controller;

import com.museu.noticias.exception.AppException;
import com.museu.noticias.model.Usuario;
import com.museu.noticias.service.UsuarioService;
import com.museu.noticias.util.Formatos;
import com.museu.noticias.util.Mensagens;
import com.museu.noticias.util.Sessao;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class MeuPerfilController {

    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private Label lblPerfil;
    @FXML private Label lblDataCadastro;
    @FXML private Label lblMensagemDados;
    @FXML private Label lblMensagemSenha;
    @FXML private PasswordField pwdSenhaAtual;
    @FXML private PasswordField pwdNovaSenha;
    @FXML private PasswordField pwdConfirmarSenha;

    private final UsuarioService usuarioService = new UsuarioService();
    private Runnable aoAtualizarPerfil;

    @FXML
    private void initialize() {
        Usuario logado = Sessao.getUsuario();
        txtNome.setText(logado.getNome());
        txtEmail.setText(logado.getEmail());
        lblPerfil.setText(logado.getPerfil().toString().toUpperCase());
        lblDataCadastro.setText("Cadastrado em: " + Formatos.dataHora(logado.getDataCadastro()));
    }

    public void aoAtualizarPerfil(Runnable callback) {
        this.aoAtualizarPerfil = callback;
    }

    @FXML
    private void onSalvarDados() {
        Mensagens.ocultar(lblMensagemDados);
        try {
            usuarioService.atualizarProprioPerfil(txtNome.getText(), txtEmail.getText());
            if (aoAtualizarPerfil != null) {
                aoAtualizarPerfil.run();
            }
            Mensagens.sucesso(lblMensagemDados, "Dados atualizados com sucesso.");
        } catch (AppException e) {
            Mensagens.erro(lblMensagemDados, e.getMessage());
        }
    }

    @FXML
    private void onAlterarSenha() {
        Mensagens.ocultar(lblMensagemSenha);
        try {
            usuarioService.alterarPropriaSenha(
                    pwdSenhaAtual.getText(),
                    pwdNovaSenha.getText(),
                    pwdConfirmarSenha.getText()
            );
            pwdSenhaAtual.clear();
            pwdNovaSenha.clear();
            pwdConfirmarSenha.clear();
            Mensagens.sucesso(lblMensagemSenha, "Senha alterada com sucesso.");
        } catch (AppException e) {
            Mensagens.erro(lblMensagemSenha, e.getMessage());
        }
    }
}
