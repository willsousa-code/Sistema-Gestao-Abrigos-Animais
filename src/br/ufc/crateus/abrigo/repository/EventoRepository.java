package br.ufc.crateus.abrigo.repository;

import br.ufc.crateus.abrigo.model.atividade.Atividade;
import br.ufc.crateus.abrigo.model.atividade.StatusAtividade;

import java.util.Comparator;
import java.util.List;


public class EventoRepository extends RepositorioEmMemoria<Atividade> {

    @Override
    public Atividade salvar(Atividade evento) {
        if (!evento.isEvento()) {
            throw new IllegalArgumentException("Atividades de apoio devem ser salvas no AtividadeRepository.");
        }
        return super.salvar(evento);
    }

    public List<Atividade> listarOrdenadosPorData() {
        List<Atividade> eventos = listarTodos();
        eventos.sort(Comparator.comparing(Atividade::getDataHora));
        return eventos;
    }

    public List<Atividade> listarPorStatus(StatusAtividade status) {
        return filtrar(e -> e.getStatus() == status);
    }
}
