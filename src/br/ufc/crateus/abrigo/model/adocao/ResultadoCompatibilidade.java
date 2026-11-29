package br.ufc.crateus.abrigo.model.adocao;

import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.util.Constantes;

import java.util.Collections;
import java.util.List;


public class ResultadoCompatibilidade implements Comparable<ResultadoCompatibilidade> {

    private final Candidato candidato;
    private final Animal animal;
    private final int pontuacao;
    private final List<String> justificativas;

    public ResultadoCompatibilidade(Candidato candidato, Animal animal, int pontuacao, List<String> justificativas) {
        this.candidato = candidato;
        this.animal = animal;
        this.pontuacao = Math.max(0, Math.min(100, pontuacao));
        this.justificativas = List.copyOf(justificativas);
    }

    public String getClassificacao() {
        if (pontuacao >= Constantes.COMPATIBILIDADE_ALTA) {
            return "Alta";
        }
        if (pontuacao >= Constantes.COMPATIBILIDADE_MEDIA) {
            return "Média";
        }
        return "Baixa";
    }

    @Override
    public int compareTo(ResultadoCompatibilidade outro) {
        return Integer.compare(outro.pontuacao, this.pontuacao);
    }

    public Candidato getCandidato() {
        return candidato;
    }

    public Animal getAnimal() {
        return animal;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public List<String> getJustificativas() {
        return Collections.unmodifiableList(justificativas);
    }
}
