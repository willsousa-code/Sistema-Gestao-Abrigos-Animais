package br.ufc.crateus.abrigo.model.relatorio;

import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.animal.StatusAdocao;
import br.ufc.crateus.abrigo.util.DataUtil;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Quantidade e lista de animais resgatados, por situação e por mês de resgate. */
public class RelatorioAnimaisResgatados extends Relatorio {

    private final List<Animal> animais;

    public RelatorioAnimaisResgatados(List<Animal> animais, String responsavel) {
        super("Animais Resgatados", responsavel);
        this.animais = new ArrayList<>(animais);
    }

    @Override
    protected void montarConteudo(StringBuilder sb) {
        secao(sb, "Resumo");
        indicador(sb, "Total de animais resgatados", animais.size());

        Map<StatusAdocao, Integer> porStatus = new EnumMap<>(StatusAdocao.class);
        for (Animal animal : animais) {
            porStatus.merge(animal.getStatusAdocao(), 1, Integer::sum);
        }
        for (StatusAdocao status : StatusAdocao.values()) {
            indicador(sb, "  " + status.getDescricao(), porStatus.getOrDefault(status, 0));
        }

        secao(sb, "Resgates nos últimos 6 meses");
        YearMonth atual = YearMonth.now();
        int maximo = 1;
        int[] quantidades = new int[6];
        for (int i = 0; i < 6; i++) {
            YearMonth mes = atual.minusMonths(5 - i);
            quantidades[i] = (int) animais.stream().filter(a -> DataUtil.estaNoMes(a.getDataResgate(), mes)).count();
            maximo = Math.max(maximo, quantidades[i]);
        }
        for (int i = 0; i < 6; i++) {
            YearMonth mes = atual.minusMonths(5 - i);
            sb.append(String.format("  %-10s %3d  %s%n", DataUtil.formatar(mes), quantidades[i],
                    barra(quantidades[i], maximo, 30)));
        }

        secao(sb, "Lista de animais");
        sb.append(String.format("  %-4s %-12s %-7s %-16s %-9s %-8s %-18s %-11s %s%n",
                "ID", "Nome", "Espécie", "Raça", "Idade", "Porte", "Saúde", "Resgate", "Status"));
        animais.stream()
                .sorted(Comparator.comparing(Animal::getDataResgate).reversed())
                .forEach(a -> sb.append(String.format("  %-4d %-12s %-7s %-16s %-9s %-8s %-18s %-11s %s%n",
                        a.getId(), limitar(a.getNome(), 12), a.getEspecie(), limitar(a.getRaca(), 16),
                        a.getIdadeAnos() + " a", a.getPorte(), a.getEstadoSaude(),
                        DataUtil.formatar(a.getDataResgate()), a.getStatusAdocao())));
    }
}
