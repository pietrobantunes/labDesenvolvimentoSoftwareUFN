package com.museu.noticias.dao;

import com.museu.noticias.util.Config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexaoFactory {

    private ConexaoFactory() {
    }

    public static Connection abrir() throws SQLException {
        return DriverManager.getConnection(Config.get("db.url"), Config.get("db.user"), Config.get("db.password"));
    }
}
