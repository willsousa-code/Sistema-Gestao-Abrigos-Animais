package br.ufc.crateus.abrigo.model.relatorio;

import br.ufc.crateus.abrigo.model.atividade.Atividade;
import br.ufc.crateus.abrigo.model.atividade.StatusAtividade;
import br.ufc.crateus.abrigo.model.atividade.StatusInscricao;
import br.ufc.crateus.abrigo.model.atividade.TipoAtividade;
import br.ufc.crateus.abrigo.util.DataUtil;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Eventos já realizados, participação e próximos eventos agendados. */
public class RelatorioEventosRealizados extends Relatorio {

    private final List<Atividade> eventos;

    public RelatorioEventosRealizados(List<Atividade> eventos, String responsavel) {
        super("Eventos Realizados", responsavel);
        this.eventos = new ArrayList<>(eventos);
    }

    @Override
    protected void montarConteudo(StringBuilder sb) {
        List<Atividade> realizados = eventos.stream()
                .filter(e -> e.getStatus() == StatusAtividade.REALIZADA)
                .sorted(Comparator.comparing(Atividade::getDataHora).reversed())
                .toList();
        List<Atividade> proximos = eventos.stream()
                .filter(e -> e.getStatus() == StatusAtividade.ABERTA && e.isFuturo())
                .sorted(Comparator.comparing(Atividade::getDataHora))
                .toList();

        secao(sb, "Resumo");
        indicador(sb, "Eventos realizados", realizados.size());
        indicador(sb, "Eventos agendados", proximos.size());
        Map<TipoAtividade, Integer> porTipo = new EnumMap<>(TipoAtividade.class);
        realizados.forEach(e -> porTipo.merge(e.getTipo(), 1, Integer::sum));
        porTipo.forEach((tipo, qtd) -> indicador(sb, "  " + tipo.getDescricao(), qtd));

        secao(sb, "Eventos realizados");
        if (realizados.isEmpty()) {
            sb.append("  Nenhum evento realizado até o momento.\n");
        }
        for (Atividade e : realizados) {
            long participantes = e.getInscricoes().stream()
                    .filter(i -> i.getStatus() == StatusInscricao.PARTICIPOU).count();
            sb.append(String.format("  %s  %-24s %-28s%n", DataUtil.formatar(e.getDataHora().toLocalDate()),
                    e.getTipo().getDescricao(), limitar(e.getTitulo(), 28)));
            sb.append(String.format("              Local: %s | Participantes: %d | %s%n",
                    e.getLocal(), participantes, e.getDetalhesEspecificos()));
        }

        secao(sb, "Próximos eventos");
        if (proximos.isEmpty()) {
            sb.append("  Nenhum evento agendado.\n");
        }
        for (Atividade e : proximos) {
            sb.append(String.format("  %s  %-24s %-28s vagas: %d/%d%n", DataUtil.formatar(e.getDataHora()),
                    e.getTipo().getDescricao(), limitar(e.getTitulo(), 28),
                    e.getInscricoesAtivas().size(), e.getVagas()));
        }
    }
}
