package com.museu.noticias.controller;

import com.museu.noticias.exception.AppException;
import com.museu.noticias.service.AutenticacaoService;
import com.museu.noticias.util.Mensagens;
import com.museu.noticias.util.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class CadastroUsuarioController {

    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private PasswordField pwdSenha;
    @FXML private PasswordField pwdConfirmarSenha;
    @FXML private Label lblErro;

    private final AutenticacaoService autenticacaoService = new AutenticacaoService();

    @FXML
    private void onCadastrar() {
        Mensagens.ocultar(lblErro);
        try {
            autenticacaoService.cadastrarLeitor(
                    txtNome.getText(),
                    txtEmail.getText(),
                    pwdSenha.getText(),
                    pwdConfirmarSenha.getText()
            );
            Alert alerta = new Alert(Alert.AlertType.INFORMATION,
                    "Cadastro realizado com sucesso! Faça login para continuar.", ButtonType.OK);
            alerta.setHeaderText(null);
            alerta.setTitle("Conta criada");
            alerta.showAndWait();
            Navegador.abrirJanela("LoginView");
        } catch (AppException e) {
            Mensagens.erro(lblErro, e.getMessage());
        }
    }

    @FXML
    private void onVoltar() {
        Navegador.abrirJanela("LoginView");
    }
}
