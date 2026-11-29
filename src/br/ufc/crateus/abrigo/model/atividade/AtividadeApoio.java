package br.ufc.crateus.abrigo.model.atividade;

import br.ufc.crateus.abrigo.model.animal.Animal;

import java.time.LocalDateTime;

/**
 * Atividade de apoio do dia a dia (passeios, banho, socialização, transporte),
 * à qual voluntários se candidatam. Pode estar ligada a um animal específico.
 */
public class AtividadeApoio extends Atividade {

    private String tarefa;
    private Animal animal;

    public AtividadeApoio(String titulo, String descricao, LocalDateTime dataHora, String local,
                          int vagas, String tarefa, Animal animal) {
        super(titulo, descricao, dataHora, local, vagas);
        this.tarefa = tarefa;
        this.animal = animal;
    }

    @Override
    public TipoAtividade getTipo() {
        return TipoAtividade.APOIO;
    }

    @Override
    public String getDetalhesEspecificos() {
        return "Tarefa: " + tarefa + (animal == null ? "" : " | Animal: " + animal.getNome());
    }

    @Override
    public boolean isEvento() {
        return false;
    }

    public String getTarefa() {
        return tarefa;
    }

    public void setTarefa(String tarefa) {
        this.tarefa = tarefa;
    }

    public Animal getAnimal() {
        return animal;
    }

    public void setAnimal(Animal animal) {
        this.animal = animal;
    }
}
