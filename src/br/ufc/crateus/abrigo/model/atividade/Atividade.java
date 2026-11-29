package br.ufc.crateus.abrigo.model.atividade;

import br.ufc.crateus.abrigo.interfaces.Agendavel;
import br.ufc.crateus.abrigo.interfaces.Identificavel;
import br.ufc.crateus.abrigo.model.usuario.Voluntario;
import br.ufc.crateus.abrigo.util.GeradorId;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Base abstrata de eventos (feiras, campanhas, mutirões, eventos beneficentes)
 * e atividades de apoio. Centraliza controle de vagas e inscrições; cada
 * subclasse informa o seu tipo e os seus detalhes específicos.
 * <p>
 * Para criar um novo tipo de ação (ex.: campanha de arrecadação ou programa de
 * apadrinhamento) basta criar outra subclasse.
 */
public abstract class Atividade implements Identificavel, Agendavel {

    private final int id;
    private String titulo;
    private String descricao;
    private LocalDateTime dataHora;
    private String local;
    private int vagas;
    private StatusAtividade status;
    /** Composição: as inscrições pertencem à atividade. */
    private final List<Inscricao> inscricoes;
    private boolean alertaProximidadeEmitido;

    protected Atividade(String titulo, String descricao, LocalDateTime dataHora, String local, int vagas) {
        this.id = GeradorId.proximo(Atividade.class);
        this.titulo = titulo;
        this.descricao = descricao;
        this.dataHora = dataHora;
        this.local = local;
        this.vagas = vagas;
        this.status = StatusAtividade.ABERTA;
        this.inscricoes = new ArrayList<>();
    }

    /** Tipo concreto da atividade. */
    public abstract TipoAtividade getTipo();

    /** Informações próprias de cada tipo (meta, vacina, áreas...). */
    public abstract String getDetalhesEspecificos();

    /** Eventos aparecem na tela de eventos; atividades de apoio são sobrescritas. */
    public boolean isEvento() {
        return true;
    }

    // ---------------------------------------------------------------- inscrições

    public List<Inscricao> getInscricoesAtivas() {
        List<Inscricao> ativas = new ArrayList<>();
        for (Inscricao inscricao : inscricoes) {
            if (inscricao.isAtiva()) {
                ativas.add(inscricao);
            }
        }
        return ativas;
    }

    public int getVagasRestantes() {
        return Math.max(0, vagas - getInscricoesAtivas().size());
    }

    public boolean isInscrito(Voluntario voluntario) {
        return inscricoes.stream()
                .anyMatch(i -> i.isAtiva() && i.getVoluntario().equals(voluntario));
    }

    public boolean aceitaInscricoes() {
        return status == StatusAtividade.ABERTA && isFuturo() && getVagasRestantes() > 0;
    }

    /** Adiciona a inscrição; as validações ficam no serviço. */
    public void adicionarInscricao(Inscricao inscricao) {
        inscricoes.add(inscricao);
    }

    public List<Inscricao> getInscricoes() {
        return Collections.unmodifiableList(inscricoes);
    }

    // ---------------------------------------------------------------- getters/setters

    @Override
    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
        this.alertaProximidadeEmitido = false;
    }

    public String getLocal() {
        return local;
    }

    public void setLocal(String local) {
        this.local = local;
    }

    public int getVagas() {
        return vagas;
    }

    public void setVagas(int vagas) {
        this.vagas = vagas;
    }

    public StatusAtividade getStatus() {
        return status;
    }

    public void setStatus(StatusAtividade status) {
        this.status = status;
    }

    public boolean isAlertaProximidadeEmitido() {
        return alertaProximidadeEmitido;
    }

    public void marcarAlertaProximidadeEmitido() {
        this.alertaProximidadeEmitido = true;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Atividade outra && outra.id == id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return titulo;
    }
}
