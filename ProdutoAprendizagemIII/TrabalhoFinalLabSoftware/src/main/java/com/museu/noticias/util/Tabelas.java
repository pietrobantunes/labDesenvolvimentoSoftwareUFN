package com.museu.noticias.util;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.TableColumn;

import java.util.function.Function;

public final class Tabelas {

    private Tabelas() {
    }

    public static <T> void coluna(TableColumn<T, String> coluna, Function<T, Object> valor) {
        coluna.setCellValueFactory(celula -> {
            Object conteudo = valor.apply(celula.getValue());
            if (conteudo instanceof Boolean b) {
                conteudo = Formatos.simNao(b);
            }
            return new SimpleStringProperty(conteudo == null ? "" : conteudo.toString());
        });
    }
}
