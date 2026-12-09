
DROP DATABASE IF EXISTS museu_noticias;
CREATE DATABASE museu_noticias
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE museu_noticias;
CREATE TABLE usuario (
    id             INT          NOT NULL AUTO_INCREMENT,
    nome           VARCHAR(100) NOT NULL,
    email          VARCHAR(150) NOT NULL,
    senha_hash     VARCHAR(255) NOT NULL,
    perfil         ENUM('ADMINISTRADOR', 'EDITOR', 'LEITOR') NOT NULL DEFAULT 'LEITOR',
    ativo          BOOLEAN      NOT NULL DEFAULT TRUE,
    data_cadastro  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_usuario PRIMARY KEY (id),
    CONSTRAINT uk_usuario_email UNIQUE (email)
) ENGINE = InnoDB;
CREATE TABLE categoria (
    id         INT          NOT NULL AUTO_INCREMENT,
    nome       VARCHAR(60)  NOT NULL,
    descricao  VARCHAR(255) NULL,
    ativa      BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_categoria PRIMARY KEY (id),
    CONSTRAINT uk_categoria_nome UNIQUE (nome)
) ENGINE = InnoDB;
CREATE TABLE noticia (
    id                INT           NOT NULL AUTO_INCREMENT,
    titulo            VARCHAR(200)  NOT NULL,
    resumo            VARCHAR(500)  NOT NULL,
    texto             MEDIUMTEXT    NOT NULL,
    imagem_capa       VARCHAR(500)  NULL,
    categoria_id      INT           NOT NULL,
    autor_id          INT           NOT NULL,
    situacao          ENUM('RASCUNHO', 'PUBLICADA', 'ARQUIVADA') NOT NULL DEFAULT 'RASCUNHO',
    destaque          BOOLEAN       NOT NULL DEFAULT FALSE,
    data_criacao      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_publicacao   DATETIME      NULL,
    data_atualizacao  DATETIME      NULL ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_noticia PRIMARY KEY (id),
    CONSTRAINT fk_noticia_categoria FOREIGN KEY (categoria_id)
        REFERENCES categoria (id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_noticia_autor FOREIGN KEY (autor_id)
        REFERENCES usuario (id) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;
CREATE INDEX idx_noticia_feed ON noticia (situacao, destaque, data_publicacao);
CREATE INDEX idx_noticia_categoria ON noticia (categoria_id);
CREATE FULLTEXT INDEX ftx_noticia_busca ON noticia (titulo, resumo, texto);
CREATE TABLE noticia_salva (
    usuario_id   INT      NOT NULL,
    noticia_id   INT      NOT NULL,
    data_salva   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_noticia_salva PRIMARY KEY (usuario_id, noticia_id),
    CONSTRAINT fk_salva_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT fk_salva_noticia FOREIGN KEY (noticia_id)
        REFERENCES noticia (id) ON DELETE CASCADE
) ENGINE = InnoDB;
