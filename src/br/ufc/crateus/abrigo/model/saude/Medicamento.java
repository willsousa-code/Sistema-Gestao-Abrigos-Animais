package br.ufc.crateus.abrigo.model.saude;

import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.usuario.Veterinario;
import br.ufc.crateus.abrigo.util.DataUtil;

import java.time.LocalDate;

/** Prescrição de medicamento com dosagem, frequência e período de uso. */
public class Medicamento extends RegistroMedico {

    private final String nome;
    private String dosagem;
    private String frequencia;
    private String viaAdministracao;
    private LocalDate dataFim;
    private boolean encerrado;

    public Medicamento(Animal animal, Veterinario veterinario, String nome, String dosagem,
                       String frequencia, String viaAdministracao, LocalDate dataInicio,
                       LocalDate dataFim, String observacoes) {
        super(animal, veterinario, dataInicio, observacoes);
        this.nome = nome;
        this.dosagem = dosagem;
        this.frequencia = frequencia;
        this.viaAdministracao = viaAdministracao;
        this.dataFim = dataFim;
    }

    @Override
    public String getTipoRegistro() {
        return "Medicamento";
    }

    @Override
    public String getResumo() {
        return String.format("%s %s, %s (%s) até %s", nome, dosagem, frequencia,
                viaAdministracao == null || viaAdministracao.isBlank() ? "via oral" : viaAdministracao,
                dataFim == null ? "uso contínuo" : DataUtil.formatar(dataFim));
    }

    /** Em uso hoje: já começou e não terminou. */
    public boolean isEmUso() {
        LocalDate hoje = LocalDate.now();
        return !encerrado && !getData().isAfter(hoje) && (dataFim == null || !dataFim.isBefore(hoje));
    }

    /** Encerra a prescrição antecipadamente (a data de término passa a ser hoje). */
    public void encerrar() {
        this.encerrado = true;
        this.dataFim = LocalDate.now().isBefore(getData()) ? getData() : LocalDate.now();
    }

    public boolean isEncerrado() {
        return encerrado;
    }

    public String getNome() {
        return nome;
    }

    public LocalDate getDataInicio() {
        return getData();
    }

    public String getDosagem() {
        return dosagem;
    }

    public String getFrequencia() {
        return frequencia;
    }

    public String getViaAdministracao() {
        return viaAdministracao;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }
}
