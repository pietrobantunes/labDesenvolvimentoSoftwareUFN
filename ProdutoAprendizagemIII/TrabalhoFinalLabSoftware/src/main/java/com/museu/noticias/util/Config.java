package com.museu.noticias.util;

import com.museu.noticias.exception.AppException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {

    private static final String ARQUIVO = "db.properties";
    private static Properties propriedades;

    private Config() {
    }

    public static String get(String chave) {
        String valor = carregar().getProperty(chave);
        if (valor == null) {
            throw new AppException("Propriedade '" + chave + "' não encontrada em " + ARQUIVO);
        }
        return valor.trim();
    }

    public static String get(String chave, String padrao) {
        return carregar().getProperty(chave, padrao).trim();
    }

    private static synchronized Properties carregar() {
        if (propriedades == null) {
            propriedades = new Properties();
            try (InputStream in = abrirArquivo()) {
                propriedades.load(in);
            } catch (IOException e) {
                throw new AppException("Erro ao ler " + ARQUIVO, e);
            }
        }
        return propriedades;
    }

    private static InputStream abrirArquivo() throws IOException {
        Path local = Path.of(ARQUIVO);
        if (Files.exists(local)) {
            return Files.newInputStream(local);
        }
        InputStream classpath = Config.class.getResourceAsStream("/" + ARQUIVO);
        if (classpath == null) {
            throw new AppException("Arquivo " + ARQUIVO + " não encontrado. Copie o db.properties.example para "
                    + Path.of("").toAbsolutePath().resolve(ARQUIVO) + " e ajuste as credenciais.");
        }
        return classpath;
    }
}
