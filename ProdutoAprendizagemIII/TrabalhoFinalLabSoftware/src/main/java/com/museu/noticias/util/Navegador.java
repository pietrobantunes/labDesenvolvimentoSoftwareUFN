package com.museu.noticias.util;

import com.museu.noticias.exception.AppException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public final class Navegador {

    private static final String PASTA_VIEWS = "/com/museu/noticias/view/";

    private static Stage janela;
    private static StackPane areaConteudo;

    private Navegador() {
    }

    public record Tela<C>(Parent raiz, C controller) {
    }

    public static void iniciar(Stage stage) {
        janela = stage;
    }

    public static void definirAreaConteudo(StackPane area) {
        areaConteudo = area;
    }

    public static <C> C abrirJanela(String nomeTela) {
        Tela<C> tela = carregar(nomeTela);
        janela.setScene(new Scene(tela.raiz()));
        janela.sizeToScene();
        janela.centerOnScreen();
        janela.show();
        return tela.controller();
    }

    public static <C> C abrirConteudo(String nomeTela) {
        Tela<C> tela = carregar(nomeTela);
        mostrar(tela.raiz());
        return tela.controller();
    }

    public static void mostrar(Node conteudo) {
        areaConteudo.getChildren().setAll(conteudo);
    }

    public static Node conteudoAtual() {
        return areaConteudo.getChildren().isEmpty() ? null : areaConteudo.getChildren().get(0);
    }

    public static <C> Tela<C> carregar(String nomeTela) {
        URL url = Navegador.class.getResource(PASTA_VIEWS + nomeTela + ".fxml");
        if (url == null) {
            throw new AppException("Tela não encontrada: " + nomeTela);
        }
        try {
            FXMLLoader loader = new FXMLLoader(url);
            Parent raiz = loader.load();
            return new Tela<>(raiz, loader.getController());
        } catch (IOException e) {
            throw new AppException("Erro ao carregar a tela " + nomeTela, e);
        }
    }
}
