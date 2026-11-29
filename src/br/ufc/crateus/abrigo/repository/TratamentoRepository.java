package br.ufc.crateus.abrigo.repository;

import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.saude.Tratamento;

import java.util.List;


public class TratamentoRepository extends RegistroMedicoRepository<Tratamento> {

    public List<Tratamento> listarAtivos() {
        return filtrar(Tratamento::isAtivo);
    }

    public List<Tratamento> listarAtivosDoAnimal(Animal animal) {
        return filtrar(t -> t.isAtivo() && t.getAnimal().equals(animal));
    }
}
