package com.museu.noticias.dao;

import com.museu.noticias.model.Categoria;
import com.museu.noticias.model.Noticia;
import com.museu.noticias.model.Perfil;
import com.museu.noticias.model.SituacaoNoticia;
import com.museu.noticias.model.Usuario;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class NoticiaDao extends JdbcDao<Noticia> {

    @Override
    protected String tabela() {
        return "noticia";
    }

    @Override
    protected String sqlSelect() {
        return """
                SELECT noticia.id, noticia.titulo, noticia.resumo, noticia.texto, noticia.imagem_capa,
                       noticia.situacao, noticia.destaque, noticia.data_criacao, noticia.data_publicacao,
                       c.id AS categoria_id, c.nome AS categoria_nome,
                       u.id AS autor_id, u.nome AS autor_nome, u.perfil AS autor_perfil
                FROM noticia
                JOIN categoria c ON c.id = noticia.categoria_id
                JOIN usuario u ON u.id = noticia.autor_id""";
    }

    @Override
    protected String ordenacaoPadrao() {
        return "noticia.data_criacao DESC";
    }

    @Override
    protected Noticia mapear(ResultSet rs) throws SQLException {
        Categoria categoria = new Categoria();
        categoria.setId(rs.getInt("categoria_id"));
        categoria.setNome(rs.getString("categoria_nome"));

        Usuario autor = Perfil.valueOf(rs.getString("autor_perfil")).novoUsuario();
        autor.setId(rs.getInt("autor_id"));
        autor.setNome(rs.getString("autor_nome"));

        Noticia n = new Noticia();
        n.setId(rs.getInt("id"));
        n.setTitulo(rs.getString("titulo"));
        n.setResumo(rs.getString("resumo"));
        n.setTexto(rs.getString("texto"));
        n.setImagemCapa(rs.getString("imagem_capa"));
        n.setSituacao(SituacaoNoticia.valueOf(rs.getString("situacao")));
        n.setDestaque(rs.getBoolean("destaque"));
        n.setDataCriacao(rs.getObject("data_criacao", LocalDateTime.class));
        n.setDataPublicacao(rs.getObject("data_publicacao", LocalDateTime.class));
        n.setCategoria(categoria);
        n.setAutor(autor);
        return n;
    }

    @Override
    protected void inserir(Noticia n) {
        n.setDataCriacao(LocalDateTime.now());
        n.setId(inserirRetornandoId("""
                        INSERT INTO noticia (titulo, resumo, texto, imagem_capa, categoria_id, autor_id,
                                             situacao, destaque, data_criacao, data_publicacao)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""",
                n.getTitulo(), n.getResumo(), n.getTexto(), n.getImagemCapa(), n.getCategoria().getId(),
                n.getAutor().getId(), n.getSituacao(), n.isDestaque(), n.getDataCriacao(), n.getDataPublicacao()));
    }

    @Override
    protected void atualizar(Noticia n) {
        executar("""
                        UPDATE noticia SET titulo = ?, resumo = ?, texto = ?, imagem_capa = ?, categoria_id = ?,
                                           situacao = ?, destaque = ?, data_publicacao = ?
                        WHERE id = ?""",
                n.getTitulo(), n.getResumo(), n.getTexto(), n.getImagemCapa(), n.getCategoria().getId(),
                n.getSituacao(), n.isDestaque(), n.getDataPublicacao(), n.getId());
    }

    public List<Noticia> listarFeed(String termo, Categoria categoria) {
        String like = Filtro.like(termo);
        Filtro filtro = new Filtro()
                .com("noticia.situacao = ?", SituacaoNoticia.PUBLICADA)
                .seInformado(categoria, "noticia.categoria_id = ?", categoria == null ? null : categoria.getId())
                .seInformado(termo, "(noticia.titulo LIKE ? OR noticia.resumo LIKE ? OR noticia.texto LIKE ?)",
                        like, like, like);
        return consultar(sqlSelect() + filtro.where()
                + " ORDER BY noticia.destaque DESC, noticia.data_publicacao DESC", filtro.parametros());
    }

    public List<Noticia> pesquisar(String titulo, SituacaoNoticia situacao, Categoria categoria) {
        Filtro filtro = new Filtro()
                .seInformado(titulo, "noticia.titulo LIKE ?", Filtro.like(titulo))
                .seInformado(situacao, "noticia.situacao = ?", situacao)
                .seInformado(categoria, "noticia.categoria_id = ?", categoria == null ? null : categoria.getId());
        return consultar(sqlSelect() + filtro.where() + " ORDER BY " + ordenacaoPadrao(), filtro.parametros());
    }

    public List<Noticia> listarSalvas(int usuarioId) {
        return consultar(sqlSelect() + """
                         JOIN noticia_salva s ON s.noticia_id = noticia.id
                        WHERE s.usuario_id = ? AND noticia.situacao = ?
                        ORDER BY s.data_salva DESC""",
                usuarioId, SituacaoNoticia.PUBLICADA);
    }

    public boolean estaSalva(int usuarioId, int noticiaId) {
        return existe("SELECT 1 FROM noticia_salva WHERE usuario_id = ? AND noticia_id = ?", usuarioId, noticiaId);
    }

    public void salvarParaUsuario(int usuarioId, int noticiaId) {
        executar("INSERT IGNORE INTO noticia_salva (usuario_id, noticia_id) VALUES (?, ?)", usuarioId, noticiaId);
    }

    public void removerDosSalvos(int usuarioId, int noticiaId) {
        executar("DELETE FROM noticia_salva WHERE usuario_id = ? AND noticia_id = ?", usuarioId, noticiaId);
    }
}
