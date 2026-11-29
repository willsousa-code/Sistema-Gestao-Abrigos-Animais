package br.ufc.crateus.abrigo.repository;

import br.ufc.crateus.abrigo.model.adocao.Candidato;
import br.ufc.crateus.abrigo.model.adocao.SolicitacaoAdocao;
import br.ufc.crateus.abrigo.model.adocao.StatusSolicitacao;
import br.ufc.crateus.abrigo.model.animal.Animal;

import java.util.List;


public class SolicitacaoAdocaoRepository extends RepositorioEmMemoria<SolicitacaoAdocao> {

    public List<SolicitacaoAdocao> listarPorAnimal(Animal animal) {
        return filtrar(s -> s.getAnimal().equals(animal));
    }

    public List<SolicitacaoAdocao> listarPorCandidato(Candidato candidato) {
        return filtrar(s -> s.getCandidato().equals(candidato));
    }

    public List<SolicitacaoAdocao> listarPorStatus(StatusSolicitacao status) {
        return filtrar(s -> s.getStatus() == status);
    }

    public List<SolicitacaoAdocao> listarPendentesDoAnimal(Animal animal) {
        return filtrar(s -> s.getAnimal().equals(animal) && s.isPendente());
    }
}
