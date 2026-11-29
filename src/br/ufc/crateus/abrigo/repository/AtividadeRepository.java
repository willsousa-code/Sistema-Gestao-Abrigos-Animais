package br.ufc.crateus.abrigo.repository;

import br.ufc.crateus.abrigo.model.atividade.AtividadeApoio;

import java.util.Comparator;
import java.util.List;

public class AtividadeRepository extends RepositorioEmMemoria<AtividadeApoio> {

    public List<AtividadeApoio> listarOrdenadasPorData() {
        List<AtividadeApoio> atividades = listarTodos();
        atividades.sort(Comparator.comparing(AtividadeApoio::getDataHora));
        return atividades;
    }
}
