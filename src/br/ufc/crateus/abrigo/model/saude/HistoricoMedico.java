package br.ufc.crateus.abrigo.model.saude;

import br.ufc.crateus.abrigo.model.animal.Animal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Prontuário completo de um animal: agrega todos os registros médicos
 * (composição) em ordem cronológica, do mais recente para o mais antigo.
 */
public class HistoricoMedico {

    private final Animal animal;
    private final List<RegistroMedico> registros;

    public HistoricoMedico(Animal animal, List<? extends RegistroMedico> registros) {
        this.animal = animal;
        this.registros = new ArrayList<>(registros);
        Collections.sort(this.registros);
    }

    public Animal getAnimal() {
        return animal;
    }

    public List<RegistroMedico> getRegistros() {
        return Collections.unmodifiableList(registros);
    }

    /** Filtra os registros de um tipo específico (ex.: só vacinas). */
    public <T extends RegistroMedico> List<T> getRegistros(Class<T> tipo) {
        List<T> resultado = new ArrayList<>();
        for (RegistroMedico registro : registros) {
            if (tipo.isInstance(registro)) {
                resultado.add(tipo.cast(registro));
            }
        }
        return resultado;
    }

    public boolean isVazio() {
        return registros.isEmpty();
    }

    public int getTotal() {
        return registros.size();
    }
}
