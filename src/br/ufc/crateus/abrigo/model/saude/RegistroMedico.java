package br.ufc.crateus.abrigo.model.saude;

import br.ufc.crateus.abrigo.interfaces.Identificavel;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.usuario.Veterinario;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.util.GeradorId;

import java.time.LocalDate;

public abstract class RegistroMedico implements Identificavel, Comparable<RegistroMedico> {

    private final int id;
    private final Animal animal;
    private final Veterinario veterinario;
    private LocalDate data;
    private String observacoes;

    protected RegistroMedico(Animal animal, Veterinario veterinario, LocalDate data, String observacoes) {
        this.id = GeradorId.proximo(RegistroMedico.class);
        this.animal = animal;
        this.veterinario = veterinario;
        this.data = data;
        this.observacoes = observacoes;
    }

    
    public abstract String getTipoRegistro();

   
    public abstract String getResumo();

   
    public String formatarLinha() {
        return String.format("%s | %-11s | %s | Vet.: %s",
                DataUtil.formatar(data), getTipoRegistro(), getResumo(),
                veterinario == null ? "-" : veterinario.getNome());
    }

    @Override
    public int compareTo(RegistroMedico outro) {
       
        return outro.data.compareTo(this.data);
    }

    @Override
    public int getId() {
        return id;
    }

    public Animal getAnimal() {
        return animal;
    }

    public Veterinario getVeterinario() {
        return veterinario;
    }

    public LocalDate getData() {
        return data;
    }

    protected void setData(LocalDate data) {
        this.data = data;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }
}
