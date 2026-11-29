package br.ufc.crateus.abrigo.model.adocao;

import br.ufc.crateus.abrigo.interfaces.Identificavel;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.usuario.Administrador;
import br.ufc.crateus.abrigo.util.GeradorId;

import java.time.LocalDate;


public class SolicitacaoAdocao implements Identificavel {

    private final int id;
    private final Animal animal;
    private final Candidato candidato;
    private final LocalDate dataSolicitacao;
    private final String motivo;
    private final int pontuacaoCompatibilidade;

    private StatusSolicitacao status;
    private Administrador avaliador;
    private LocalDate dataDecisao;
    private String justificativa;

    public SolicitacaoAdocao(Animal animal, Candidato candidato, String motivo, int pontuacaoCompatibilidade) {
        this(animal, candidato, motivo, pontuacaoCompatibilidade, LocalDate.now());
    }

    /** Construtor com data, usado nos dados de exemplo. */
    public SolicitacaoAdocao(Animal animal, Candidato candidato, String motivo,
                             int pontuacaoCompatibilidade, LocalDate dataSolicitacao) {
        this.id = GeradorId.proximo(SolicitacaoAdocao.class);
        this.animal = animal;
        this.candidato = candidato;
        this.motivo = motivo;
        this.pontuacaoCompatibilidade = pontuacaoCompatibilidade;
        this.dataSolicitacao = dataSolicitacao;
        this.status = StatusSolicitacao.PENDENTE;
    }

    public void aprovar(Administrador admin, String justificativa) {
        registrarDecisao(StatusSolicitacao.APROVADA, admin, justificativa);
    }

    public void rejeitar(Administrador admin, String justificativa) {
        registrarDecisao(StatusSolicitacao.REJEITADA, admin, justificativa);
    }

    public void cancelar() {
        this.status = StatusSolicitacao.CANCELADA;
        this.dataDecisao = LocalDate.now();
        this.justificativa = "Cancelada pelo candidato";
    }

    private void registrarDecisao(StatusSolicitacao novoStatus, Administrador admin, String justificativa) {
        this.status = novoStatus;
        this.avaliador = admin;
        this.justificativa = justificativa;
        this.dataDecisao = LocalDate.now();
    }

    public boolean isPendente() {
        return status == StatusSolicitacao.PENDENTE;
    }

    @Override
    public int getId() {
        return id;
    }

    public Animal getAnimal() {
        return animal;
    }

    public Candidato getCandidato() {
        return candidato;
    }

    public LocalDate getDataSolicitacao() {
        return dataSolicitacao;
    }

    public String getMotivo() {
        return motivo;
    }

    public int getPontuacaoCompatibilidade() {
        return pontuacaoCompatibilidade;
    }

    public StatusSolicitacao getStatus() {
        return status;
    }

    public Administrador getAvaliador() {
        return avaliador;
    }

    public LocalDate getDataDecisao() {
        return dataDecisao;
    }

    public String getJustificativa() {
        return justificativa;
    }
}
