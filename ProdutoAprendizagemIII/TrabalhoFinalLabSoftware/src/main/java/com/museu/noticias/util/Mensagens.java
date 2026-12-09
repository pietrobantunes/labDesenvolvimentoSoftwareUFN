package com.museu.noticias.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

public final class Mensagens {

    private static final String CSS_ERRO = "mensagem-erro";
    private static final String CSS_SUCESSO = "mensagem-sucesso";

    private Mensagens() {
    }

    public static void erro(Label label, String texto) {
        exibir(label, texto, CSS_ERRO);
    }

    public static void sucesso(Label label, String texto) {
        exibir(label, texto, CSS_SUCESSO);
    }

    public static void ocultar(Label label) {
        label.setVisible(false);
        label.setManaged(false);
    }

    public static boolean confirmar(String pergunta) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, pergunta, ButtonType.YES, ButtonType.NO);
        alerta.setHeaderText(null);
        alerta.setTitle("Confirmação");
        return alerta.showAndWait().filter(ButtonType.YES::equals).isPresent();
    }

    public static void alertaErro(String texto) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, texto, ButtonType.OK);
        alerta.setHeaderText(null);
        alerta.setTitle("Erro");
        alerta.showAndWait();
    }

    private static void exibir(Label label, String texto, String classe) {
        label.getStyleClass().removeAll(CSS_ERRO, CSS_SUCESSO);
        label.getStyleClass().add(classe);
        label.setText(texto);
        label.setVisible(true);
        label.setManaged(true);
    }
}
