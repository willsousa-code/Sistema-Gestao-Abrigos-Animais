package br.ufc.crateus.abrigo.model.saude;

import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.usuario.Veterinario;

import java.time.LocalDate;

/** Procedimento cirúrgico realizado no animal. */
public class Cirurgia extends RegistroMedico {

    private final String procedimento;
    private String anestesia;
    private int duracaoMinutos;
    private String resultado;

    public Cirurgia(Animal animal, Veterinario veterinario, String procedimento, LocalDate data,
                    String anestesia, int duracaoMinutos, String resultado, String observacoes) {
        super(animal, veterinario, data, observacoes);
        this.procedimento = procedimento;
        this.anestesia = anestesia;
        this.duracaoMinutos = duracaoMinutos;
        this.resultado = resultado;
    }

    @Override
    public String getTipoRegistro() {
        return "Cirurgia";
    }

    @Override
    public String getResumo() {
        return String.format("%s (%d min, anestesia: %s) - %s", procedimento, duracaoMinutos,
                anestesia == null || anestesia.isBlank() ? "-" : anestesia,
                resultado == null || resultado.isBlank() ? "sem intercorrências" : resultado);
    }

    public String getProcedimento() {
        return procedimento;
    }

    public String getAnestesia() {
        return anestesia;
    }

    public int getDuracaoMinutos() {
        return duracaoMinutos;
    }

    public String getResultado() {
        return resultado;
    }
}
