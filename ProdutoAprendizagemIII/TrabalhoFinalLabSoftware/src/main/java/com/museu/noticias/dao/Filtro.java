package com.museu.noticias.dao;

import java.util.ArrayList;
import java.util.List;

class Filtro {

    private final List<String> condicoes = new ArrayList<>();
    private final List<Object> parametros = new ArrayList<>();

    Filtro com(String condicao, Object... valores) {
        condicoes.add(condicao);
        parametros.addAll(List.of(valores));
        return this;
    }

    Filtro seInformado(Object valor, String condicao, Object... valores) {
        boolean informado = valor != null && !(valor instanceof String s && s.isBlank());
        return informado ? com(condicao, valores) : this;
    }

    String where() {
        return condicoes.isEmpty() ? "" : " WHERE " + String.join(" AND ", condicoes);
    }

    Object[] parametros() {
        return parametros.toArray();
    }

    static String like(String termo) {
        return termo == null ? null : "%" + termo.trim() + "%";
    }
}
