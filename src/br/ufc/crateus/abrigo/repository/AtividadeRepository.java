package br.ufc.crateus.abrigo.repository;

import br.ufc.crateus.abrigo.model.atividade.AtividadeApoio;

import java.util.Comparator;
import java.util.List;

/** Atividades de apoio do dia a dia, às quais os voluntários se candidatam. */
public class AtividadeRepository extends RepositorioEmMemoria<AtividadeApoio> {

    public List<AtividadeApoio> listarOrdenadasPorData() {
        List<AtividadeApoio> atividades = listarTodos();
        atividades.sort(Comparator.comparing(AtividadeApoio::getDataHora));
        return atividades;
    }
}
