package com.museu.noticias.dao;

import com.museu.noticias.model.Entidade;

import java.util.List;
import java.util.Optional;

public interface Dao<T extends Entidade> {

    Optional<T> buscarPorId(int id);

    List<T> listarTodos();

    void salvar(T entidade);

    void excluir(int id);
}
