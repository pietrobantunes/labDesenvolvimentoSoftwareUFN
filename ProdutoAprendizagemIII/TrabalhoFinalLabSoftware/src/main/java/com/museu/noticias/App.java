package com.museu.noticias;

import com.museu.noticias.util.Navegador;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Museu Treze de Maio — Módulo de Notícias");
        stage.setMinWidth(900);
        stage.setMinHeight(560);
        Navegador.iniciar(stage);
        Navegador.abrirJanela("LoginView");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
