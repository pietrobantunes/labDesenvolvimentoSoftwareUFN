package com.museu.noticias.service;

import com.museu.noticias.dao.NoticiaDao;
import com.museu.noticias.exception.NegocioException;
import com.museu.noticias.model.Categoria;
import com.museu.noticias.model.Noticia;
import com.museu.noticias.model.SituacaoNoticia;
import com.museu.noticias.model.Usuario;
import com.museu.noticias.util.Imagens;
import com.museu.noticias.util.Sessao;

import java.io.File;
import java.util.List;

public class NoticiaService {

    private final NoticiaDao noticiaDao;

    public NoticiaService() {
        this(new NoticiaDao());
    }

    public NoticiaService(NoticiaDao noticiaDao) {
        this.noticiaDao = noticiaDao;
    }

    public List<Noticia> listarFeed(String termo, Categoria categoria) {
        Sessao.getUsuario();
        return noticiaDao.listarFeed(termo, categoria);
    }

    public List<Noticia> listarSalvas() {
        return noticiaDao.listarSalvas(Sessao.getUsuario().getId());
    }

    public List<Noticia> pesquisar(String titulo, SituacaoNoticia situacao, Categoria categoria) {
        Sessao.exigir(Usuario::podeGerenciarNoticias);
        return noticiaDao.pesquisar(titulo, situacao, categoria);
    }

    public boolean estaSalva(Noticia noticia) {
        Validacao.obrigatorio(noticia, "Notícia");
        return noticiaDao.estaSalva(Sessao.getUsuario().getId(), noticia.getId());
    }

    public boolean alternarSalva(Noticia noticia) {
        Validacao.obrigatorio(noticia, "Notícia");
        int usuarioId = Sessao.getUsuario().getId();
        if (noticiaDao.estaSalva(usuarioId, noticia.getId())) {
            noticiaDao.removerDosSalvos(usuarioId, noticia.getId());
            return false;
        }
        noticiaDao.salvarParaUsuario(usuarioId, noticia.getId());
        return true;
    }

    public Noticia salvar(Noticia noticia, String titulo, String resumo, String texto,
                          Categoria categoria, SituacaoNoticia situacao, boolean destaque,
                          File novaImagem, boolean removerImagem) {
        Sessao.exigir(Usuario::podeGerenciarNoticias);

        String tituloLimpo = Validacao.textoObrigatorio(titulo, "Título", 200);
        String resumoLimpo = Validacao.textoObrigatorio(resumo, "Resumo", 500);
        String textoLimpo = Validacao.textoObrigatorio(texto, "Texto", 0);
        Categoria categoriaEscolhida = Validacao.obrigatorio(categoria, "Categoria");
        SituacaoNoticia situacaoEscolhida = Validacao.obrigatorio(situacao, "Situação");

        Noticia alvo = noticia == null ? new Noticia() : noticia;
        if (alvo.isNova()) {
            alvo.setAutor(Sessao.getUsuario());
        }

        alvo.setTitulo(tituloLimpo);
        alvo.setResumo(resumoLimpo);
        alvo.setTexto(textoLimpo);
        alvo.setCategoria(categoriaEscolhida);
        alvo.setDestaque(destaque);
        alvo.alterarSituacao(situacaoEscolhida);

        if (novaImagem != null) {
            alvo.setImagemCapa(Imagens.copiarParaUploads(novaImagem));
        } else if (removerImagem) {
            alvo.setImagemCapa(null);
        }

        noticiaDao.salvar(alvo);
        return alvo;
    }

    public void publicar(Noticia noticia) {
        Sessao.exigir(Usuario::podeGerenciarNoticias);
        Validacao.obrigatorio(noticia, "Notícia");
        noticia.alterarSituacao(SituacaoNoticia.PUBLICADA);
        noticiaDao.salvar(noticia);
    }

    public void arquivar(Noticia noticia) {
        Sessao.exigir(Usuario::podeGerenciarNoticias);
        Validacao.obrigatorio(noticia, "Notícia");
        noticia.alterarSituacao(SituacaoNoticia.ARQUIVADA);
        noticiaDao.salvar(noticia);
    }

    public void alternarDestaque(Noticia noticia) {
        Sessao.exigir(Usuario::podeGerenciarNoticias);
        Validacao.obrigatorio(noticia, "Notícia");

        if (noticia.getSituacao() == SituacaoNoticia.ARQUIVADA && !noticia.isDestaque()) {
            throw new NegocioException("Notícia arquivada não pode ser marcada como destaque.");
        }
        noticia.setDestaque(!noticia.isDestaque());
        noticiaDao.salvar(noticia);
    }

    public void excluir(Noticia noticia) {
        Sessao.exigir(Usuario::podeGerenciarNoticias);
        Validacao.obrigatorio(noticia, "Notícia");

        if (!noticia.isRascunho()) {
            throw new NegocioException("Somente notícias em rascunho podem ser excluídas. Para retirar do feed, arquive a notícia.");
        }
        noticiaDao.excluir(noticia.getId());
    }
}
