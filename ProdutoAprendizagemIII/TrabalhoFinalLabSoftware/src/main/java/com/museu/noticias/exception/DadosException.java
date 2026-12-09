package com.museu.noticias.exception;

public class DadosException extends AppException {

    public DadosException(String mensagem, Throwable causa) {
        super(mensagem + ": " + causa.getMessage(), causa);
    }
}
