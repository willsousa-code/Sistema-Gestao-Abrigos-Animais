package br.ufc.crateus.abrigo.repository;

import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.saude.Vacina;

import java.time.LocalDate;
import java.util.List;


public class VacinaRepository extends RegistroMedicoRepository<Vacina> {

   
    public boolean existeVacinacao(Animal animal, String nomeVacina, LocalDate data) {
        return !filtrar(v -> v.getAnimal().equals(animal)
                && v.getNome().equalsIgnoreCase(nomeVacina.trim())
                && v.getDataAplicacao().equals(data)).isEmpty();
    }

    public List<Vacina> listarComReforcoAte(int dias) {
        return filtrar(v -> v.isProximaDoVencimento(dias) || v.isVencida());
    }
}
