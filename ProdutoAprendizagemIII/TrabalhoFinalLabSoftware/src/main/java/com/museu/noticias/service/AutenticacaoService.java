package com.museu.noticias.service;

import com.museu.noticias.dao.UsuarioDao;
import com.museu.noticias.exception.NegocioException;
import com.museu.noticias.model.Leitor;
import com.museu.noticias.model.Usuario;
import com.museu.noticias.util.Formatos;
import com.museu.noticias.util.SenhaUtil;
import com.museu.noticias.util.Sessao;

public class AutenticacaoService {

    private final UsuarioDao usuarioDao;

    public AutenticacaoService() {
        this(new UsuarioDao());
    }

    public AutenticacaoService(UsuarioDao usuarioDao) {
        this.usuarioDao = usuarioDao;
    }

    public Usuario login(String email, String senha) {
        String emailLimpo = Formatos.texto(email).toLowerCase();
        if (emailLimpo.isEmpty() || senha == null || senha.isEmpty()) {
            throw new NegocioException("Informe e-mail e senha.");
        }

        Usuario usuario = usuarioDao.buscarPorEmail(emailLimpo)
                .orElseThrow(() -> new NegocioException("E-mail ou senha inválidos."));

        if (!SenhaUtil.verificar(senha, usuario.getSenhaHash())) {
            throw new NegocioException("E-mail ou senha inválidos.");
        }
        if (!usuario.isAtivo()) {
            throw new NegocioException("Usuário desativado. Procure o administrador.");
        }

        Sessao.iniciar(usuario);
        return usuario;
    }

    public void cadastrarLeitor(String nome, String email, String senha, String confirmacaoSenha) {
        String nomeLimpo = Validacao.textoObrigatorio(nome, "Nome completo", 100);
        String emailLimpo = Validacao.emailObrigatorio(email);
        Validacao.senhaValida(senha);

        if (!senha.equals(confirmacaoSenha)) {
            throw new NegocioException("A senha e a confirmação não coincidem.");
        }
        if (usuarioDao.existeEmail(emailLimpo, null)) {
            throw new NegocioException("E-mail já cadastrado.");
        }

        Leitor leitor = new Leitor();
        leitor.setNome(nomeLimpo);
        leitor.setEmail(emailLimpo);
        leitor.setSenhaHash(SenhaUtil.gerarHash(senha));
        leitor.setAtivo(true);
        usuarioDao.salvar(leitor);
    }

    public void logout() {
        Sessao.encerrar();
    }
}
