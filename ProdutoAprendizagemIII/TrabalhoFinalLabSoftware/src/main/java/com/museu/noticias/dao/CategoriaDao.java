package com.museu.noticias.dao;

import com.museu.noticias.model.Categoria;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class CategoriaDao extends JdbcDao<Categoria> {

    @Override
    protected String tabela() {
        return "categoria";
    }

    @Override
    protected String sqlSelect() {
        return "SELECT id, nome, descricao, ativa FROM categoria";
    }

    @Override
    protected String ordenacaoPadrao() {
        return "nome";
    }

    @Override
    protected Categoria mapear(ResultSet rs) throws SQLException {
        Categoria categoria = new Categoria();
        categoria.setId(rs.getInt("id"));
        categoria.setNome(rs.getString("nome"));
        categoria.setDescricao(rs.getString("descricao"));
        categoria.setAtiva(rs.getBoolean("ativa"));
        return categoria;
    }

    @Override
    protected void inserir(Categoria c) {
        c.setId(inserirRetornandoId("INSERT INTO categoria (nome, descricao, ativa) VALUES (?, ?, ?)",
                c.getNome(), c.getDescricao(), c.isAtiva()));
    }

    @Override
    protected void atualizar(Categoria c) {
        executar("UPDATE categoria SET nome = ?, descricao = ?, ativa = ? WHERE id = ?",
                c.getNome(), c.getDescricao(), c.isAtiva(), c.getId());
    }

    public List<Categoria> listarAtivas() {
        return consultar(sqlSelect() + " WHERE ativa = TRUE ORDER BY nome");
    }

    public boolean existeNome(String nome, Integer ignorarId) {
        return existe("SELECT 1 FROM categoria WHERE nome = ? AND id <> ?", nome, ignorarId == null ? 0 : ignorarId);
    }

    public boolean possuiNoticias(int categoriaId) {
        return existe("SELECT 1 FROM noticia WHERE categoria_id = ? LIMIT 1", categoriaId);
    }
}
