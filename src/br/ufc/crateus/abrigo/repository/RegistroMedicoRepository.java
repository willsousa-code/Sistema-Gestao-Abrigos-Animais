package br.ufc.crateus.abrigo.repository;

import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.saude.RegistroMedico;
import br.ufc.crateus.abrigo.model.usuario.Veterinario;

import java.util.List;

public abstract class RegistroMedicoRepository<T extends RegistroMedico> extends RepositorioEmMemoria<T> {

    public List<T> listarPorAnimal(Animal animal) {
        return filtrar(r -> r.getAnimal().equals(animal));
    }

    public List<T> listarPorVeterinario(Veterinario veterinario) {
        return filtrar(r -> veterinario.equals(r.getVeterinario()));
    }
}
