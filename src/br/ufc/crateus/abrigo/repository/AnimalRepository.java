package br.ufc.crateus.abrigo.repository;

import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.animal.StatusAdocao;
import br.ufc.crateus.abrigo.model.usuario.Voluntario;

import java.util.List;

/** Armazena os animais resgatados. */
public class AnimalRepository extends RepositorioEmMemoria<Animal> {

    public List<Animal> listarPorStatus(StatusAdocao status) {
        return filtrar(a -> a.getStatusAdocao() == status);
    }

    public List<Animal> listarPorResponsavel(Voluntario voluntario) {
        return filtrar(a -> voluntario.equals(a.getVoluntarioResponsavel()));
    }

    public List<Animal> listarEmTratamento() {
        return filtrar(a -> a.getEstadoSaude().isEmTratamento());
    }
}
