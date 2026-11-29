package br.ufc.crateus.abrigo.model.relatorio;

import br.ufc.crateus.abrigo.interfaces.GeradorRelatorio;
import br.ufc.crateus.abrigo.util.Constantes;
import br.ufc.crateus.abrigo.util.DataUtil;

import java.time.LocalDateTime;

/**
 * Base abstrata de todos os relatórios (padrão Template Method).
 * <p>
 * O método {@link #gerar()} é final e define a estrutura comum (cabeçalho,
 * conteúdo e rodapé); cada subclasse implementa apenas {@link #montarConteudo(StringBuilder)}.
 */
public abstract class Relatorio implements GeradorRelatorio {

    protected static final int LARGURA = 78;
    protected static final String LINHA_DUPLA = "=".repeat(LARGURA);
    protected static final String LINHA_SIMPLES = "-".repeat(LARGURA);

    private final String titulo;
    private final String responsavel;
    private final LocalDateTime dataGeracao;

    protected Relatorio(String titulo, String responsavel) {
        this.titulo = titulo;
        this.responsavel = responsavel;
        this.dataGeracao = LocalDateTime.now();
    }

    /** Conteúdo específico de cada relatório. */
    protected abstract void montarConteudo(StringBuilder sb);

    @Override
    public final String gerar() {
        StringBuilder sb = new StringBuilder();
        sb.append(LINHA_DUPLA).append('\n');
        sb.append(centralizar(Constantes.NOME_CURTO.toUpperCase() + " - " + titulo.toUpperCase())).append('\n');
        sb.append(LINHA_DUPLA).append('\n');
        sb.append("Gerado em: ").append(DataUtil.formatar(dataGeracao))
                .append("    Responsável: ").append(responsavel).append("\n\n");
        montarConteudo(sb);
        sb.append('\n').append(LINHA_DUPLA).append('\n');
        sb.append(centralizar("Fim do relatório")).append('\n');
        return sb.toString();
    }

    @Override
    public String getTitulo() {
        return titulo;
    }

    public LocalDateTime getDataGeracao() {
        return dataGeracao;
    }

    // ---------------------------------------------------------------- utilitários para as subclasses

    protected static String centralizar(String texto) {
        int espacos = Math.max(0, (LARGURA - texto.length()) / 2);
        return " ".repeat(espacos) + texto;
    }

    protected static void secao(StringBuilder sb, String nome) {
        sb.append('\n').append(nome.toUpperCase()).append('\n').append(LINHA_SIMPLES).append('\n');
    }

    protected static void indicador(StringBuilder sb, String rotulo, Object valor) {
        sb.append(String.format("  %-38s %s%n", rotulo + ":", valor));
    }

    /** Barra horizontal em texto, proporcional ao valor máximo. */
    protected static String barra(double valor, double maximo, int largura) {
        if (maximo <= 0) {
            return "";
        }
        int tamanho = (int) Math.round(valor / maximo * largura);
        return "█".repeat(Math.max(0, tamanho));
    }

    protected static String limitar(String texto, int tamanho) {
        if (texto == null) {
            return "-";
        }
        return texto.length() <= tamanho ? texto : texto.substring(0, tamanho - 1) + "…";
    }

    protected static String percentual(double valor) {
        return String.format("%.1f%%", valor);
    }
}
