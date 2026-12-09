package com.museu.noticias.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Formatos {

    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Formatos() {
    }

    public static String dataHora(LocalDateTime data) {
        return data == null ? "—" : DATA_HORA.format(data);
    }

    public static String simNao(boolean valor) {
        return valor ? "Sim" : "Não";
    }

    public static String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }

    public static String textoOuNulo(String valor) {
        String limpo = texto(valor);
        return limpo.isEmpty() ? null : limpo;
    }
}
