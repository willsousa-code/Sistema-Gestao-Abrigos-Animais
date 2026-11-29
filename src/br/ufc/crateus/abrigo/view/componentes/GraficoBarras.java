package br.ufc.crateus.abrigo.view.componentes;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;

/** Gráfico de barras verticais desenhado com Java2D, sem bibliotecas externas. */
public class GraficoBarras extends JPanel {

    private static final long serialVersionUID = 1L;

    private final String titulo;
    private final Color cor;
    private final String sufixo;
    private final transient Map<String, Double> dados = new LinkedHashMap<>();

    public GraficoBarras(String titulo, Color cor, String sufixo) {
        this.titulo = titulo;
        this.cor = cor;
        this.sufixo = sufixo;
        setBackground(Tema.SUPERFICIE);
        setPreferredSize(new Dimension(420, 260));
        setBorder(Componentes.bordaCartao(8));
    }

    public void setDados(Map<String, ? extends Number> novos) {
        dados.clear();
        novos.forEach((rotulo, valor) -> dados.put(rotulo, valor.doubleValue()));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setFont(Tema.FONTE_NEGRITO);
        g2.setColor(Tema.TEXTO);
        g2.drawString(titulo, 18, 28);

        int margemTopo = 50;
        int margemBase = 36;
        int margemLado = 24;
        int altura = getHeight() - margemTopo - margemBase;
        int largura = getWidth() - 2 * margemLado;
        if (dados.isEmpty() || altura <= 0) {
            g2.dispose();
            return;
        }
        double maximo = Math.max(1, dados.values().stream().mapToDouble(Double::doubleValue).max().orElse(1));
        int espaco = largura / dados.size();
        int larguraBarra = Math.max(12, (int) (espaco * 0.55));
        int base = margemTopo + altura;

        g2.setColor(Tema.BORDA);
        g2.drawLine(margemLado, base, margemLado + largura, base);

        g2.setFont(Tema.FONTE_PEQUENA);
        FontMetrics fm = g2.getFontMetrics();
        int i = 0;
        for (Map.Entry<String, Double> entrada : dados.entrySet()) {
            int x = margemLado + i * espaco + (espaco - larguraBarra) / 2;
            int h = (int) Math.round(entrada.getValue() / maximo * (altura - 18));
            g2.setColor(cor);
            g2.fillRoundRect(x, base - h, larguraBarra, h, 8, 8);
            g2.fillRect(x, base - Math.min(h, 4), larguraBarra, Math.min(h, 4));

            String valor = formatar(entrada.getValue()) + sufixo;
            g2.setColor(Tema.TEXTO);
            g2.drawString(valor, x + (larguraBarra - fm.stringWidth(valor)) / 2, base - h - 5);
            g2.setColor(Tema.TEXTO_SUAVE);
            String rotulo = entrada.getKey();
            g2.drawString(rotulo, x + (larguraBarra - fm.stringWidth(rotulo)) / 2, base + 18);
            i++;
        }
        g2.dispose();
    }

    private static String formatar(double valor) {
        return valor == Math.rint(valor) ? String.valueOf((long) valor) : String.format("%.1f", valor);
    }
}
