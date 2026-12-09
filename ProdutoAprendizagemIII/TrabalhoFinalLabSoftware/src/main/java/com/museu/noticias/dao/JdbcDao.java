package com.museu.noticias.dao;

import com.museu.noticias.exception.DadosException;
import com.museu.noticias.model.Entidade;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class JdbcDao<T extends Entidade> implements Dao<T> {

    protected abstract String tabela();

    protected abstract String sqlSelect();

    protected abstract String ordenacaoPadrao();

    protected abstract T mapear(ResultSet rs) throws SQLException;

    protected abstract void inserir(T entidade);

    protected abstract void atualizar(T entidade);

    @Override
    public Optional<T> buscarPorId(int id) {
        return consultarUm(sqlSelect() + " WHERE " + tabela() + ".id = ?", id);
    }

    @Override
    public List<T> listarTodos() {
        return consultar(sqlSelect() + " ORDER BY " + ordenacaoPadrao());
    }

    @Override
    public void salvar(T entidade) {
        if (entidade.isNova()) {
            inserir(entidade);
        } else {
            atualizar(entidade);
        }
    }

    @Override
    public void excluir(int id) {
        executar("DELETE FROM " + tabela() + " WHERE id = ?", id);
    }

    protected List<T> consultar(String sql, Object... parametros) {
        try (Connection con = ConexaoFactory.abrir();
             PreparedStatement ps = preparar(con, sql, parametros);
             ResultSet rs = ps.executeQuery()) {
            List<T> resultado = new ArrayList<>();
            while (rs.next()) {
                resultado.add(mapear(rs));
            }
            return resultado;
        } catch (SQLException e) {
            throw new DadosException("Erro ao consultar " + tabela(), e);
        }
    }

    protected Optional<T> consultarUm(String sql, Object... parametros) {
        return consultar(sql, parametros).stream().findFirst();
    }

    protected boolean existe(String sql, Object... parametros) {
        try (Connection con = ConexaoFactory.abrir();
             PreparedStatement ps = preparar(con, sql, parametros);
             ResultSet rs = ps.executeQuery()) {
            return rs.next();
        } catch (SQLException e) {
            throw new DadosException("Erro ao consultar " + tabela(), e);
        }
    }

    protected int executar(String sql, Object... parametros) {
        try (Connection con = ConexaoFactory.abrir();
             PreparedStatement ps = preparar(con, sql, parametros)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DadosException("Erro ao gravar em " + tabela(), e);
        }
    }

    protected int inserirRetornandoId(String sql, Object... parametros) {
        try (Connection con = ConexaoFactory.abrir();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            vincular(ps, parametros);
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                chaves.next();
                return chaves.getInt(1);
            }
        } catch (SQLException e) {
            throw new DadosException("Erro ao inserir em " + tabela(), e);
        }
    }

    private PreparedStatement preparar(Connection con, String sql, Object... parametros) throws SQLException {
        PreparedStatement ps = con.prepareStatement(sql);
        vincular(ps, parametros);
        return ps;
    }

    private void vincular(PreparedStatement ps, Object... parametros) throws SQLException {
        for (int i = 0; i < parametros.length; i++) {
            Object valor = parametros[i];
            ps.setObject(i + 1, valor instanceof Enum<?> e ? e.name() : valor);
        }
    }
}
