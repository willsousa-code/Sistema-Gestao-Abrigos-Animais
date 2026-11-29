package br.ufc.crateus.abrigo.model.relatorio;

import br.ufc.crateus.abrigo.model.adocao.Adocao;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.util.DataUtil;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * Taxa de adoção mês a mês.
 * <p>
 * Taxa do mês = adoções do mês ÷ animais que estavam no abrigo naquele mês × 100,
 * onde "no abrigo" = resgatado até o fim do mês e não adotado antes do início do mês.
 */
public class RelatorioTaxaAdocaoMensal extends Relatorio {

    private final List<Animal> animais;
    private final List<Adocao> adocoes;
    private final int meses;

    public RelatorioTaxaAdocaoMensal(List<Animal> animais, List<Adocao> adocoes, int meses, String responsavel) {
        super("Taxa de Adoção Mensal", responsavel);
        this.animais = new ArrayList<>(animais);
        this.adocoes = new ArrayList<>(adocoes);
        this.meses = meses;
    }

    /** Animais sob cuidado do abrigo durante o mês. Método estático reutilizado pelas estatísticas. */
    public static int animaisNoAbrigo(YearMonth mes, List<Animal> animais, List<Adocao> adocoes) {
        LocalDate inicio = mes.atDay(1);
        LocalDate fim = mes.atEndOfMonth();
        int total = 0;
        for (Animal animal : animais) {
            if (animal.getDataResgate() == null || animal.getDataResgate().isAfter(fim)) {
                continue;
            }
            boolean adotadoAntes = adocoes.stream().anyMatch(a -> a.getAnimal().equals(animal)
                    && a.getDataAdocao().isBefore(inicio)
                    && (!a.isDevolvida() || !a.getDataDevolucao().isBefore(inicio)));
            if (!adotadoAntes) {
                total++;
            }
        }
        return total;
    }

    public static int adocoesNoMes(YearMonth mes, List<Adocao> adocoes) {
        return (int) adocoes.stream().filter(a -> DataUtil.estaNoMes(a.getDataAdocao(), mes)).count();
    }

    public static double calcularTaxa(YearMonth mes, List<Animal> animais, List<Adocao> adocoes) {
        int base = animaisNoAbrigo(mes, animais, adocoes);
        return base == 0 ? 0 : adocoesNoMes(mes, adocoes) * 100.0 / base;
    }

    @Override
    protected void montarConteudo(StringBuilder sb) {
        secao(sb, "Metodologia");
        sb.append("  Taxa = adoções no mês / animais no abrigo no mês x 100\n");
        sb.append("  (animais resgatados até o fim do mês e ainda não adotados no início dele)\n");

        secao(sb, "Últimos " + meses + " meses");
        sb.append(String.format("  %-10s %9s %9s %9s %8s%n", "Mês", "Resgates", "No abrigo", "Adoções", "Taxa"));
        YearMonth atual = YearMonth.now();
        double soma = 0;
        for (int i = meses - 1; i >= 0; i--) {
            YearMonth mes = atual.minusMonths(i);
            int resgates = (int) animais.stream().filter(a -> DataUtil.estaNoMes(a.getDataResgate(), mes)).count();
            int base = animaisNoAbrigo(mes, animais, adocoes);
            int adotados = adocoesNoMes(mes, adocoes);
            double taxa = calcularTaxa(mes, animais, adocoes);
            soma += taxa;
            sb.append(String.format("  %-10s %9d %9d %9d %8s  %s%n", DataUtil.formatar(mes), resgates, base,
                    adotados, percentual(taxa), barra(taxa, 100, 25)));
        }
        secao(sb, "Resultado");
        indicador(sb, "Taxa média mensal no período", percentual(soma / meses));
    }
}
