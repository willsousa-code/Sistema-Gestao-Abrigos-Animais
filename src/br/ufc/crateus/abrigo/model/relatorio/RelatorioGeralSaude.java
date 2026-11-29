package br.ufc.crateus.abrigo.model.relatorio;

import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.animal.EstadoSaude;
import br.ufc.crateus.abrigo.model.saude.Consulta;
import br.ufc.crateus.abrigo.model.saude.Medicamento;
import br.ufc.crateus.abrigo.model.saude.Tratamento;
import br.ufc.crateus.abrigo.model.saude.Vacina;
import br.ufc.crateus.abrigo.util.DataUtil;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Panorama de saúde do abrigo: estados, tratamentos, medicamentos, vacinas a vencer e consultas agendadas. */
public class RelatorioGeralSaude extends Relatorio {

    private final List<Animal> animais;
    private final List<Tratamento> tratamentosAtivos;
    private final List<Medicamento> medicamentosEmUso;
    private final List<Vacina> vacinasAVencer;
    private final List<Consulta> consultasAgendadas;

    public RelatorioGeralSaude(List<Animal> animais, List<Tratamento> tratamentosAtivos,
                               List<Medicamento> medicamentosEmUso, List<Vacina> vacinasAVencer,
                               List<Consulta> consultasAgendadas, String responsavel) {
        super("Relatório Geral de Saúde", responsavel);
        this.animais = new ArrayList<>(animais);
        this.tratamentosAtivos = new ArrayList<>(tratamentosAtivos);
        this.medicamentosEmUso = new ArrayList<>(medicamentosEmUso);
        this.vacinasAVencer = new ArrayList<>(vacinasAVencer);
        this.consultasAgendadas = new ArrayList<>(consultasAgendadas);
    }

    @Override
    protected void montarConteudo(StringBuilder sb) {
        Map<EstadoSaude, Integer> porEstado = new EnumMap<>(EstadoSaude.class);
        animais.forEach(a -> porEstado.merge(a.getEstadoSaude(), 1, Integer::sum));
        secao(sb, "Estado de saúde dos animais");
        for (EstadoSaude estado : EstadoSaude.values()) {
            indicador(sb, estado.getDescricao(), porEstado.getOrDefault(estado, 0));
        }

        secao(sb, "Tratamentos em andamento (" + tratamentosAtivos.size() + ")");
        tratamentosAtivos.forEach(t -> sb.append(String.format("  %-12s %s%n",
                limitar(t.getAnimal().getNome(), 12), t.getResumo())));

        secao(sb, "Medicamentos em uso (" + medicamentosEmUso.size() + ")");
        medicamentosEmUso.forEach(m -> sb.append(String.format("  %-12s %s%n",
                limitar(m.getAnimal().getNome(), 12), m.getResumo())));

        secao(sb, "Vacinas com reforço próximo ou vencido (" + vacinasAVencer.size() + ")");
        vacinasAVencer.forEach(v -> sb.append(String.format("  %-12s %-24s %s%s%n",
                limitar(v.getAnimal().getNome(), 12), limitar(v.getNome(), 24),
                DataUtil.formatar(v.getDataProximaDose()), v.isVencida() ? "  (VENCIDA)" : "")));

        secao(sb, "Consultas agendadas (" + consultasAgendadas.size() + ")");
        consultasAgendadas.forEach(c -> sb.append(String.format("  %s  %-12s %s%n",
                DataUtil.formatar(c.getDataHora()), limitar(c.getAnimal().getNome(), 12), c.getMotivo())));
    }
}
