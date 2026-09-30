/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import beans.Pessoa;
import java.sql.Connection;
import conexao.Conexao;
import java.util.List;
import java.sql.*;
import java.sql.SQLException;
import java.util.ArrayList;

public class PessoaDAO {

    private Conexao conexao;
    private Connection conn;

    public PessoaDAO() {
        this.conexao = new Conexao();
        this.conn = this.conexao.getConexao();
    }

    public void inserir(Pessoa pessoa) {
        try {
            String sql = "INSERT INTO pessoa(nome, sexo, idioma) VALUES (?,?,?);";
            PreparedStatement stmt = this.conn.prepareStatement(sql);
            stmt.setString(1, pessoa.getNome());
            stmt.setString(2, pessoa.getSexo());
            stmt.setString(3, pessoa.getIdioma());

            stmt.execute();
        } catch (SQLException ex) {
            System.out.println("Erro ao inserir pessoa:" + ex.getMessage());
        }
    }

    public Pessoa getPessoa(int id) {
        String sql = "SELECT * FROM pessoa WHERE id = ?";

        try {
            PreparedStatement stat = conn.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);
            stat.setInt(1, id);
            ResultSet rs = stat.executeQuery();
            Pessoa p = new Pessoa();
            rs.first();
            p.setId(id);
            p.setNome(rs.getString("nome"));
            p.setSexo(rs.getString("sexo"));
            p.setIdioma(rs.getString("idioma"));
            return p;
        } catch (SQLException ex) {
            System.out.println("Erro ao consultar pessoa:" + ex.getMessage());
            return null;
        }
    }

    public void editar(Pessoa pessoa) {
        try {
            String sql = "UPDATE pessoa set nome=?, sexo=?, idioma=? WHERE id=?";

            PreparedStatement stat = conn.prepareStatement(sql);
            stat.setString(1, pessoa.getNome());
            stat.setString(2, pessoa.getSexo());
            stat.setString(3, pessoa.getIdioma());
            stat.setInt(4, pessoa.getId());
            stat.execute();
        } catch (SQLException ex) {
            System.out.println("Erro ao atualizar pessoa:" + ex.getMessage());
        }
    }

    public void excluir(int id) {
        try {
            String sql = "delete from pessoa WHERE id=?";

            PreparedStatement stat = conn.prepareStatement(sql);
            stat.setInt(1, id);
            stat.execute();
        } catch (SQLException ex) {
            System.out.println("Erro ao excluir pessoa: " + ex.getMessage());
        }
    }
}
