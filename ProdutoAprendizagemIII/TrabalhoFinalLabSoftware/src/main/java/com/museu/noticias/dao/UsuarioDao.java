package com.museu.noticias.dao;

import com.museu.noticias.model.Perfil;
import com.museu.noticias.model.Usuario;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class UsuarioDao extends JdbcDao<Usuario> {

    @Override
    protected String tabela() {
        return "usuario";
    }

    @Override
    protected String sqlSelect() {
        return "SELECT id, nome, email, senha_hash, perfil, ativo, data_cadastro FROM usuario";
    }

    @Override
    protected String ordenacaoPadrao() {
        return "nome";
    }

    @Override
    protected Usuario mapear(ResultSet rs) throws SQLException {
        Usuario usuario = Perfil.valueOf(rs.getString("perfil")).novoUsuario();
        usuario.setId(rs.getInt("id"));
        usuario.setNome(rs.getString("nome"));
        usuario.setEmail(rs.getString("email"));
        usuario.setSenhaHash(rs.getString("senha_hash"));
        usuario.setAtivo(rs.getBoolean("ativo"));
        usuario.setDataCadastro(rs.getObject("data_cadastro", LocalDateTime.class));
        return usuario;
    }

    @Override
    protected void inserir(Usuario u) {
        int id = inserirRetornandoId(
                "INSERT INTO usuario (nome, email, senha_hash, perfil, ativo) VALUES (?, ?, ?, ?, ?)",
                u.getNome(), u.getEmail(), u.getSenhaHash(), u.getPerfil(), u.isAtivo());
        u.setId(id);
        u.setDataCadastro(LocalDateTime.now());
    }

    @Override
    protected void atualizar(Usuario u) {
        executar("UPDATE usuario SET nome = ?, email = ?, senha_hash = ?, perfil = ?, ativo = ? WHERE id = ?",
                u.getNome(), u.getEmail(), u.getSenhaHash(), u.getPerfil(), u.isAtivo(), u.getId());
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        return consultarUm(sqlSelect() + " WHERE email = ?", email);
    }

    public List<Usuario> pesquisar(String termo, Perfil perfil) {
        String like = Filtro.like(termo);
        Filtro filtro = new Filtro()
                .seInformado(termo, "(nome LIKE ? OR email LIKE ?)", like, like)
                .seInformado(perfil, "perfil = ?", perfil);
        return consultar(sqlSelect() + filtro.where() + " ORDER BY nome", filtro.parametros());
    }

    public boolean existeEmail(String email, Integer ignorarId) {
        return existe("SELECT 1 FROM usuario WHERE email = ? AND id <> ?", email, ignorarId == null ? 0 : ignorarId);
    }

    public boolean existeAdministrador() {
        return existe("SELECT 1 FROM usuario WHERE perfil = ?", Perfil.ADMINISTRADOR);
    }
}
