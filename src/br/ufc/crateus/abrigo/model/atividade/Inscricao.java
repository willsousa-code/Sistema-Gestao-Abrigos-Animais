package br.ufc.crateus.abrigo.model.atividade;

import br.ufc.crateus.abrigo.interfaces.Identificavel;
import br.ufc.crateus.abrigo.model.usuario.Voluntario;
import br.ufc.crateus.abrigo.util.GeradorId;

import java.time.LocalDate;

/** Inscrição de um voluntário em um evento ou atividade (associação entre os dois objetos). */
public class Inscricao implements Identificavel {

    private final int id;
    private final Voluntario voluntario;
    private final Atividade atividade;
    private final LocalDate dataInscricao;
    private StatusInscricao status;

    public Inscricao(Voluntario voluntario, Atividade atividade) {
        this.id = GeradorId.proximo(Inscricao.class);
        this.voluntario = voluntario;
        this.atividade = atividade;
        this.dataInscricao = LocalDate.now();
        this.status = StatusInscricao.CONFIRMADA;
    }

    public boolean isAtiva() {
        return status == StatusInscricao.CONFIRMADA || status == StatusInscricao.PARTICIPOU;
    }

    public void setStatus(StatusInscricao status) {
        this.status = status;
    }

    @Override
    public int getId() {
        return id;
    }

    public Voluntario getVoluntario() {
        return voluntario;
    }

    public Atividade getAtividade() {
        return atividade;
    }

    public LocalDate getDataInscricao() {
        return dataInscricao;
    }

    public StatusInscricao getStatus() {
        return status;
    }
}
