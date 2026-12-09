package com.museu.noticias.controller;

import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;

import java.util.List;

final class ComboBoxes {

    private ComboBoxes() {
    }

    static <T> void preencherComOpcaoTodos(ComboBox<T> combo, String rotuloTodos, List<T> itens) {
        combo.getItems().clear();
        combo.getItems().add(null);
        combo.getItems().addAll(itens);
        combo.setCellFactory(list -> criarCelula(rotuloTodos));
        combo.setButtonCell(criarCelula(rotuloTodos));
        combo.getSelectionModel().selectFirst();
    }

    private static <T> ListCell<T> criarCelula(String rotuloTodos) {
        return new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                } else if (item == null) {
                    setText(rotuloTodos);
                } else {
                    setText(item.toString());
                }
            }
        };
    }
}
