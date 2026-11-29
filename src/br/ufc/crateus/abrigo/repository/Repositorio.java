package br.ufc.crateus.abrigo.repository;

import br.ufc.crateus.abrigo.interfaces.Filtro;
import br.ufc.crateus.abrigo.interfaces.Identificavel;

import java.util.List;
import java.util.Optional;


public interface Repositorio<T extends Identificavel> {

    T salvar(T entidade);

    Optional<T> buscarPorId(int id);

    List<T> listarTodos();

    List<T> filtrar(Filtro<T> filtro);

    boolean remover(int id);

    boolean existe(int id);

    int contar();
}
