package br.ufc.crateus.abrigo.repository;

import br.ufc.crateus.abrigo.model.adocao.Adocao;
import br.ufc.crateus.abrigo.model.adocao.Candidato;
import br.ufc.crateus.abrigo.model.animal.Animal;

import java.util.List;


public class AdocaoRepository extends RepositorioEmMemoria<Adocao> {

    public List<Adocao> listarPorAnimal(Animal animal) {
        return filtrar(a -> a.getAnimal().equals(animal));
    }

    public List<Adocao> listarPorCandidato(Candidato candidato) {
        return filtrar(a -> a.getAdotante().equals(candidato));
    }

    /** Indica se o animal já fez parte de alguma adoção (regra 1). */
    public boolean possuiHistorico(Animal animal) {
        return !listarPorAnimal(animal).isEmpty();
    }

    @Override
    public boolean remover(int id) {
        throw new UnsupportedOperationException("O histórico de adoções não pode ser apagado.");
    }
}
