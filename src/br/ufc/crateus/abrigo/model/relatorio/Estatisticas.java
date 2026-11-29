package br.ufc.crateus.abrigo.model.relatorio;

import br.ufc.crateus.abrigo.model.animal.Especie;

import java.time.YearMonth;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Fotografia dos indicadores gerais do abrigo, exibida na tela de estatísticas.
 * Objeto somente leitura: os valores são definidos no construtor.
 */
public class Estatisticas {

    private final int animaisCadastrados;
    private final int animaisAdotados;
    private final int animaisDisponiveis;
    private final int animaisEmTratamento;
    private final int animaisCriticos;
    private final int voluntariosAtivos;
    private final int veterinariosAtivos;
    private final int totalAdocoes;
    private final int devolucoes;
    private final int eventosRealizados;
    private final int solicitacoesPendentes;
    private final Map<Especie, Integer> animaisPorEspecie;
    private final Map<YearMonth, Integer> adocoesPorMes;
    private final Map<YearMonth, Double> taxaMensal;

    public Estatisticas(int animaisCadastrados, int animaisAdotados, int animaisDisponiveis,
                        int animaisEmTratamento, int animaisCriticos, int voluntariosAtivos,
                        int veterinariosAtivos, int totalAdocoes, int devolucoes, int eventosRealizados,
                        int solicitacoesPendentes, Map<Especie, Integer> animaisPorEspecie,
                        Map<YearMonth, Integer> adocoesPorMes, Map<YearMonth, Double> taxaMensal) {
        this.animaisCadastrados = animaisCadastrados;
        this.animaisAdotados = animaisAdotados;
        this.animaisDisponiveis = animaisDisponiveis;
        this.animaisEmTratamento = animaisEmTratamento;
        this.animaisCriticos = animaisCriticos;
        this.voluntariosAtivos = voluntariosAtivos;
        this.veterinariosAtivos = veterinariosAtivos;
        this.totalAdocoes = totalAdocoes;
        this.devolucoes = devolucoes;
        this.eventosRealizados = eventosRealizados;
        this.solicitacoesPendentes = solicitacoesPendentes;
        this.animaisPorEspecie = new LinkedHashMap<>(animaisPorEspecie);
        this.adocoesPorMes = new LinkedHashMap<>(adocoesPorMes);
        this.taxaMensal = new LinkedHashMap<>(taxaMensal);
    }

    /** Taxa geral = animais adotados ÷ animais cadastrados (como no protótipo). */
    public double getTaxaAdocao() {
        return animaisCadastrados == 0 ? 0 : animaisAdotados * 100.0 / animaisCadastrados;
    }

    public int getAnimaisCadastrados() {
        return animaisCadastrados;
    }

    public int getAnimaisAdotados() {
        return animaisAdotados;
    }

    public int getAnimaisDisponiveis() {
        return animaisDisponiveis;
    }

    public int getAnimaisEmTratamento() {
        return animaisEmTratamento;
    }

    public int getAnimaisCriticos() {
        return animaisCriticos;
    }

    public int getVoluntariosAtivos() {
        return voluntariosAtivos;
    }

    public int getVeterinariosAtivos() {
        return veterinariosAtivos;
    }

    public int getTotalAdocoes() {
        return totalAdocoes;
    }

    public int getDevolucoes() {
        return devolucoes;
    }

    public int getEventosRealizados() {
        return eventosRealizados;
    }

    public int getSolicitacoesPendentes() {
        return solicitacoesPendentes;
    }

    public Map<Especie, Integer> getAnimaisPorEspecie() {
        return Collections.unmodifiableMap(animaisPorEspecie);
    }

    public Map<YearMonth, Integer> getAdocoesPorMes() {
        return Collections.unmodifiableMap(adocoesPorMes);
    }

    public Map<YearMonth, Double> getTaxaMensal() {
        return Collections.unmodifiableMap(taxaMensal);
    }
}
