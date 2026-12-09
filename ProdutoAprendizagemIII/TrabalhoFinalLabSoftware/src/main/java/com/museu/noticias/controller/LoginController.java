package com.museu.noticias.controller;

import com.museu.noticias.exception.AppException;
import com.museu.noticias.service.AutenticacaoService;
import com.museu.noticias.util.Mensagens;
import com.museu.noticias.util.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField txtEmail;
    @FXML private PasswordField pwdSenha;
    @FXML private Label lblErro;

    private final AutenticacaoService autenticacaoService = new AutenticacaoService();

    @FXML
    private void onEntrar() {
        Mensagens.ocultar(lblErro);
        try {
            autenticacaoService.login(txtEmail.getText(), pwdSenha.getText());
            Navegador.abrirJanela("PrincipalView");
        } catch (AppException e) {
            Mensagens.erro(lblErro, e.getMessage());
        }
    }

    @FXML
    private void onAbrirCadastro() {
        Navegador.abrirJanela("CadastroUsuarioView");
    }
}
