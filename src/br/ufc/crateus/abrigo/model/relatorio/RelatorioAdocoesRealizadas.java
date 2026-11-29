package br.ufc.crateus.abrigo.model.relatorio;

import br.ufc.crateus.abrigo.model.adocao.Adocao;
import br.ufc.crateus.abrigo.util.DataUtil;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Histórico completo de adoções, incluindo devoluções. */
public class RelatorioAdocoesRealizadas extends Relatorio {

    private final List<Adocao> adocoes;

    public RelatorioAdocoesRealizadas(List<Adocao> adocoes, String responsavel) {
        super("Adoções Realizadas", responsavel);
        this.adocoes = new ArrayList<>(adocoes);
    }

    @Override
    protected void montarConteudo(StringBuilder sb) {
        long devolvidas = adocoes.stream().filter(Adocao::isDevolvida).count();
        secao(sb, "Resumo");
        indicador(sb, "Total de adoções realizadas", adocoes.size());
        indicador(sb, "Adoções ativas", adocoes.size() - devolvidas);
        indicador(sb, "Devoluções registradas", devolvidas);
        indicador(sb, "Índice de permanência",
                adocoes.isEmpty() ? "-" : percentual((adocoes.size() - devolvidas) * 100.0 / adocoes.size()));

        secao(sb, "Histórico de adoções");
        if (adocoes.isEmpty()) {
            sb.append("  Nenhuma adoção registrada.\n");
            return;
        }
        sb.append(String.format("  %-4s %-11s %-14s %-22s %-14s %s%n",
                "ID", "Data", "Animal", "Adotante", "Aprovado por", "Situação"));
        adocoes.stream()
                .sorted(Comparator.comparing(Adocao::getDataAdocao).reversed())
                .forEach(a -> {
                    sb.append(String.format("  %-4d %-11s %-14s %-22s %-14s %s%n",
                            a.getId(), DataUtil.formatar(a.getDataAdocao()), limitar(a.getAnimal().getNome(), 14),
                            limitar(a.getAdotante().getNome(), 22),
                            limitar(a.getAprovadoPor() == null ? "-" : a.getAprovadoPor().getNome(), 14),
                            a.getSituacao()));
                    if (a.isDevolvida()) {
                        sb.append(String.format("       -> devolvido em %s: %s%n",
                                DataUtil.formatar(a.getDataDevolucao()), a.getMotivoDevolucao()));
                    }
                });
    }
}
