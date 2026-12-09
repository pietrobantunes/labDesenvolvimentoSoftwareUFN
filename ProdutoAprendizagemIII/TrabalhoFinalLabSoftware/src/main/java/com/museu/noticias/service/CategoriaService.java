package com.museu.noticias.service;

import com.museu.noticias.dao.CategoriaDao;
import com.museu.noticias.exception.NegocioException;
import com.museu.noticias.model.Categoria;
import com.museu.noticias.model.Usuario;
import com.museu.noticias.util.Sessao;

import java.util.List;

public class CategoriaService {

    private final CategoriaDao categoriaDao;

    public CategoriaService() {
        this(new CategoriaDao());
    }

    public CategoriaService(CategoriaDao categoriaDao) {
        this.categoriaDao = categoriaDao;
    }

    public List<Categoria> listarTodas() {
        return categoriaDao.listarTodos();
    }

    public List<Categoria> listarAtivas() {
        return categoriaDao.listarAtivas();
    }

    public Categoria salvar(Categoria categoria, String nome, String descricao, boolean ativa) {
        Sessao.exigir(Usuario::podeGerenciarCadastros);

        String nomeLimpo = Validacao.textoObrigatorio(nome, "Nome", 60);
        String descricaoLimpa = Validacao.textoOpcional(descricao, "Descrição", 255);
        Integer idAtual = categoria == null ? null : categoria.getId();

        if (categoriaDao.existeNome(nomeLimpo, idAtual)) {
            throw new NegocioException("Já existe uma categoria com este nome.");
        }

        Categoria alvo = categoria == null ? new Categoria() : categoria;
        alvo.setNome(nomeLimpo);
        alvo.setDescricao(descricaoLimpa);
        alvo.setAtiva(ativa);
        categoriaDao.salvar(alvo);
        return alvo;
    }

    public void excluir(Categoria categoria) {
        Sessao.exigir(Usuario::podeGerenciarCadastros);
        Validacao.obrigatorio(categoria, "Categoria");

        if (categoriaDao.possuiNoticias(categoria.getId())) {
            throw new NegocioException(
                    "Esta categoria possui notícias vinculadas e não pode ser excluída. Desative-a se não quiser mais utilizá-la.");
        }
        categoriaDao.excluir(categoria.getId());
    }
}
