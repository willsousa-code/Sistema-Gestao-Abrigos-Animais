package br.ufc.crateus.abrigo.repository;

import br.ufc.crateus.abrigo.interfaces.Filtro;
import br.ufc.crateus.abrigo.interfaces.Identificavel;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public abstract class RepositorioEmMemoria<T extends Identificavel> implements Repositorio<T> {

    private final Map<Integer, T> dados = new LinkedHashMap<>();

    @Override
    public T salvar(T entidade) {
        dados.put(entidade.getId(), entidade);
        return entidade;
    }

    @Override
    public Optional<T> buscarPorId(int id) {
        return Optional.ofNullable(dados.get(id));
    }

    @Override
    public List<T> listarTodos() {
        return new ArrayList<>(dados.values());
    }

    @Override
    public List<T> filtrar(Filtro<T> filtro) {
        List<T> resultado = new ArrayList<>();
        for (T item : dados.values()) {
            if (filtro.aceitar(item)) {
                resultado.add(item);
            }
        }
        return resultado;
    }

    @Override
    public boolean remover(int id) {
        return dados.remove(id) != null;
    }

    @Override
    public boolean existe(int id) {
        return dados.containsKey(id);
    }

    @Override
    public int contar() {
        return dados.size();
    }

    /** Remove todos os registros (usado ao reiniciar os dados). */
    public void limpar() {
        dados.clear();
    }
}
