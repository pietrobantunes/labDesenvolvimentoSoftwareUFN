package com.museu.noticias.util;

import com.museu.noticias.exception.AppException;
import javafx.scene.image.Image;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

public final class Imagens {

    private Imagens() {
    }

    public static Image carregar(String caminho) {
        if (caminho == null || caminho.isBlank()) return null;
        if (caminho.startsWith("http://") || caminho.startsWith("https://")) {
            return new Image(caminho, true);
        }
        Path arquivo = Path.of(caminho);
        return Files.exists(arquivo) ? new Image(arquivo.toUri().toString(), true) : null;
    }

    public static String copiarParaUploads(File origem) {
        String nome = origem.getName();
        String extensao = nome.contains(".") ? nome.substring(nome.lastIndexOf('.')) : "";
        Path pasta = Path.of(Config.get("app.uploads.dir", "uploads"));
        Path destino = pasta.resolve(UUID.randomUUID() + extensao.toLowerCase());
        try {
            Files.createDirectories(pasta);
            Files.copy(origem.toPath(), destino);
        } catch (IOException e) {
            throw new AppException("Não foi possível copiar a imagem", e);
        }
        return destino.toString().replace('\\', '/');
    }
}
