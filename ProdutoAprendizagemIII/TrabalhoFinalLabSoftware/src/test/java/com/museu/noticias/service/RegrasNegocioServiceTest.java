package com.museu.noticias.service;

import com.museu.noticias.dao.CategoriaDao;
import com.museu.noticias.dao.NoticiaDao;
import com.museu.noticias.dao.UsuarioDao;
import com.museu.noticias.exception.NegocioException;
import com.museu.noticias.model.*;
import com.museu.noticias.util.SenhaUtil;
import com.museu.noticias.util.Sessao;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class RegrasNegocioServiceTest {

    @AfterEach
    void limparSessao() {
        Sessao.encerrar();
    }

    @Test
    void autocadastroDeveCriarLeitorEBloquearEmailDuplicadoESenhaCurta() {
        FakeUsuarioDao dao = new FakeUsuarioDao();
        AutenticacaoService service = new AutenticacaoService(dao);

        assertThrows(NegocioException.class,
                () -> service.cadastrarLeitor("Maria", "maria@museu.com", "123", "123"));

        service.cadastrarLeitor("Maria", "maria@museu.com", "123456", "123456");
        Usuario salvo = dao.buscarPorEmail("maria@museu.com").orElseThrow();
        assertEquals(Perfil.LEITOR, salvo.getPerfil());
        assertTrue(salvo.isAtivo());

        assertThrows(NegocioException.class,
                () -> service.cadastrarLeitor("Maria 2", "maria@museu.com", "123456", "123456"));
    }

    @Test
    void loginDeveBloquearUsuarioDesativado() {
        FakeUsuarioDao dao = new FakeUsuarioDao();
        Leitor leitor = new Leitor();
        leitor.setId(10);
        leitor.setNome("Inativo");
        leitor.setEmail("inativo@museu.com");
        leitor.setSenhaHash(SenhaUtil.gerarHash("123456"));
        leitor.setAtivo(false);
        dao.inserirParaTeste(leitor);

        AutenticacaoService service = new AutenticacaoService(dao);
        assertThrows(NegocioException.class, () -> service.login("inativo@museu.com", "123456"));
    }

    @Test
    void adminNaoPodeDesativarOuRebaixarPropriaConta() {
        FakeUsuarioDao dao = new FakeUsuarioDao();
        Administrador admin = new Administrador();
        admin.setId(1);
        admin.setNome("Admin");
        admin.setEmail("admin@museu.com");
        admin.setSenhaHash(SenhaUtil.gerarHash("admin123"));
        admin.setAtivo(true);
        dao.inserirParaTeste(admin);
        Sessao.iniciar(admin);

        UsuarioService service = new UsuarioService(dao);
        assertThrows(NegocioException.class, () -> service.alternarAtivo(admin));
        assertThrows(NegocioException.class,
                () -> service.salvar(admin, "Admin", "admin@museu.com", "", Perfil.EDITOR, true));
        assertThrows(NegocioException.class,
                () -> service.salvar(admin, "Admin", "admin@museu.com", "", Perfil.ADMINISTRADOR, false));
    }

    @Test
    void categoriaComNoticiasNaoPodeSerExcluida() {
        Administrador admin = new Administrador();
        admin.setId(1);
        Sessao.iniciar(admin);

        CategoriaDao dao = new CategoriaDao() {
            @Override
            public boolean possuiNoticias(int categoriaId) {
                return true;
            }

            @Override
            public void excluir(int id) {
                fail("Não deveria excluir categoria com notícias vinculadas");
            }
        };

        Categoria categoria = new Categoria();
        categoria.setId(2);
        categoria.setNome("Eventos");

        CategoriaService service = new CategoriaService(dao);
        assertThrows(NegocioException.class, () -> service.excluir(categoria));
    }

    @Test
    void noticiaArquivadaOuPublicadaNaoPodeSerExcluidaESomenteRascunhoPode() {
        Editor editor = new Editor();
        editor.setId(2);
        Sessao.iniciar(editor);

        List<Integer> excluidas = new ArrayList<>();
        NoticiaDao dao = new NoticiaDao() {
            @Override
            public void excluir(int id) {
                excluidas.add(id);
            }
        };

        NoticiaService service = new NoticiaService(dao);

        Noticia publicada = new Noticia();
        publicada.setId(5);
        publicada.setSituacao(SituacaoNoticia.PUBLICADA);
        assertThrows(NegocioException.class, () -> service.excluir(publicada));

        Noticia arquivada = new Noticia();
        arquivada.setId(6);
        arquivada.setSituacao(SituacaoNoticia.ARQUIVADA);
        assertThrows(NegocioException.class, () -> service.alternarDestaque(arquivada));

        Noticia rascunho = new Noticia();
        rascunho.setId(7);
        rascunho.setSituacao(SituacaoNoticia.RASCUNHO);
        service.excluir(rascunho);
        assertEquals(List.of(7), excluidas);
    }

    private static class FakeUsuarioDao extends UsuarioDao {
        private final Map<Integer, Usuario> banco = new LinkedHashMap<>();
        private int seq = 1;

        void inserirParaTeste(Usuario u) {
            if (u.getId() == null) {
                u.setId(seq++);
            } else {
                seq = Math.max(seq, u.getId() + 1);
            }
            banco.put(u.getId(), u);
        }

        @Override
        public void salvar(Usuario entidade) {
            inserirParaTeste(entidade);
        }

        @Override
        public Optional<Usuario> buscarPorEmail(String email) {
            return banco.values().stream()
                    .filter(u -> u.getEmail().equalsIgnoreCase(email))
                    .findFirst();
        }

        @Override
        public boolean existeEmail(String email, Integer ignorarId) {
            return banco.values().stream()
                    .anyMatch(u -> u.getEmail().equalsIgnoreCase(email) && !Objects.equals(u.getId(), ignorarId));
        }
    }
}
