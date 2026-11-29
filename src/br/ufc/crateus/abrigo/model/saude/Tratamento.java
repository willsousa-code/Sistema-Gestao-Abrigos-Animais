package br.ufc.crateus.abrigo.model.saude;

import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.usuario.Veterinario;
import br.ufc.crateus.abrigo.util.DataUtil;

import java.time.LocalDate;

/** Tratamento clínico. Quando marcado como crítico, bloqueia a adoção do animal (regra 6). */
public class Tratamento extends RegistroMedico {

    private String descricao;
    private String diagnostico;
    private LocalDate previsaoTermino;
    private LocalDate dataConclusao;
    private boolean critico;
    private StatusTratamento status;

    public Tratamento(Animal animal, Veterinario veterinario, String descricao, String diagnostico,
                      LocalDate dataInicio, LocalDate previsaoTermino, boolean critico, String observacoes) {
        super(animal, veterinario, dataInicio, observacoes);
        this.descricao = descricao;
        this.diagnostico = diagnostico;
        this.previsaoTermino = previsaoTermino;
        this.critico = critico;
        this.status = StatusTratamento.EM_ANDAMENTO;
    }

    @Override
    public String getTipoRegistro() {
        return "Tratamento";
    }

    @Override
    public String getResumo() {
        return String.format("%s%s - %s (%s%s)", critico ? "[CRÍTICO] " : "", descricao, diagnostico,
                status.getDescricao(),
                status == StatusTratamento.CONCLUIDO ? " em " + DataUtil.formatar(dataConclusao)
                        : previsaoTermino == null ? "" : ", previsão " + DataUtil.formatar(previsaoTermino));
    }

    public boolean isAtivo() {
        return status == StatusTratamento.EM_ANDAMENTO;
    }

    public void concluir() {
        this.status = StatusTratamento.CONCLUIDO;
        this.dataConclusao = LocalDate.now();
    }

    public void suspender() {
        this.status = StatusTratamento.SUSPENSO;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public LocalDate getDataInicio() {
        return getData();
    }

    public LocalDate getPrevisaoTermino() {
        return previsaoTermino;
    }

    public LocalDate getDataConclusao() {
        return dataConclusao;
    }

    public boolean isCritico() {
        return critico;
    }

    public void setCritico(boolean critico) {
        this.critico = critico;
    }

    public StatusTratamento getStatus() {
        return status;
    }
}
