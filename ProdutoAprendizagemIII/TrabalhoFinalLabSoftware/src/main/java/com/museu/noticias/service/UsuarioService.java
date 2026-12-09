package com.museu.noticias.service;

import com.museu.noticias.dao.UsuarioDao;
import com.museu.noticias.exception.NegocioException;
import com.museu.noticias.model.Perfil;
import com.museu.noticias.model.Usuario;
import com.museu.noticias.util.SenhaUtil;
import com.museu.noticias.util.Sessao;

import java.util.List;
import java.util.Objects;

public class UsuarioService {

    private final UsuarioDao usuarioDao;

    public UsuarioService() {
        this(new UsuarioDao());
    }

    public UsuarioService(UsuarioDao usuarioDao) {
        this.usuarioDao = usuarioDao;
    }

    public List<Usuario> pesquisar(String termo, Perfil perfil) {
        Sessao.exigir(Usuario::podeGerenciarCadastros);
        return usuarioDao.pesquisar(termo, perfil);
    }

    public Usuario salvar(Usuario usuario, String nome, String email, String senhaDigitada, Perfil perfil, boolean ativo) {
        Sessao.exigir(Usuario::podeGerenciarCadastros);

        String nomeLimpo = Validacao.textoObrigatorio(nome, "Nome", 100);
        String emailLimpo = Validacao.emailObrigatorio(email);
        Perfil perfilEscolhido = Validacao.obrigatorio(perfil, "Perfil");

        Integer idAtual = usuario == null ? null : usuario.getId();
        if (usuarioDao.existeEmail(emailLimpo, idAtual)) {
            throw new NegocioException("Já existe outro usuário cadastrado com este e-mail.");
        }

        boolean proprioUsuario = idAtual != null && Objects.equals(idAtual, Sessao.getUsuario().getId());
        if (proprioUsuario) {
            if (!ativo) {
                throw new NegocioException("Você não pode desativar a própria conta.");
            }
            if (perfilEscolhido != Perfil.ADMINISTRADOR) {
                throw new NegocioException("Você não pode remover o próprio perfil de administrador.");
            }
        }

        Usuario alvo = usuario == null ? perfilEscolhido.novoUsuario() : usuario.comPerfil(perfilEscolhido);
        alvo.setNome(nomeLimpo);
        alvo.setEmail(emailLimpo);
        alvo.setAtivo(ativo);

        boolean temSenha = senhaDigitada != null && !senhaDigitada.isEmpty();
        if (alvo.isNova() && !temSenha) {
            throw new NegocioException("Informe uma senha para o novo usuário.");
        }
        if (temSenha) {
            Validacao.senhaValida(senhaDigitada);
            alvo.setSenhaHash(SenhaUtil.gerarHash(senhaDigitada));
        }

        usuarioDao.salvar(alvo);

        if (proprioUsuario) {
            Sessao.iniciar(alvo);
        }
        return alvo;
    }

    public void alternarAtivo(Usuario usuario) {
        Sessao.exigir(Usuario::podeGerenciarCadastros);
        Validacao.obrigatorio(usuario, "Usuário");

        if (Objects.equals(usuario.getId(), Sessao.getUsuario().getId())) {
            throw new NegocioException("Você não pode desativar a própria conta.");
        }

        usuario.setAtivo(!usuario.isAtivo());
        usuarioDao.salvar(usuario);
    }

    public Usuario atualizarProprioPerfil(String nome, String email) {
        Usuario logado = Sessao.getUsuario();
        String nomeLimpo = Validacao.textoObrigatorio(nome, "Nome", 100);
        String emailLimpo = Validacao.emailObrigatorio(email);

        if (usuarioDao.existeEmail(emailLimpo, logado.getId())) {
            throw new NegocioException("Este e-mail já está em uso por outro usuário.");
        }

        logado.setNome(nomeLimpo);
        logado.setEmail(emailLimpo);
        usuarioDao.salvar(logado);
        return logado;
    }

    public void alterarPropriaSenha(String senhaAtual, String novaSenha, String confirmacaoSenha) {
        Usuario logado = Sessao.getUsuario();
        if (senhaAtual == null || senhaAtual.isEmpty()) {
            throw new NegocioException("Informe a senha atual.");
        }
        if (!SenhaUtil.verificar(senhaAtual, logado.getSenhaHash())) {
            throw new NegocioException("Senha atual incorreta.");
        }

        Validacao.senhaValida(novaSenha);
        if (!novaSenha.equals(confirmacaoSenha)) {
            throw new NegocioException("A nova senha e a confirmação não coincidem.");
        }

        logado.setSenhaHash(SenhaUtil.gerarHash(novaSenha));
        usuarioDao.salvar(logado);
    }
}
