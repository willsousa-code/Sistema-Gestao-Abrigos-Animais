package br.ufc.crateus.abrigo.view.componentes;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Logotipo do sistema: uma pegada desenhada com Java2D (não depende de imagens externas). */
public class LogoPata extends JComponent {

    private static final long serialVersionUID = 1L;

    private final Color cor;
    private final int tamanho;

    public LogoPata(int tamanho, Color cor) {
        this.tamanho = tamanho;
        this.cor = cor;
        setPreferredSize(new Dimension(tamanho, tamanho));
        setMinimumSize(getPreferredSize());
        setMaximumSize(getPreferredSize());
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(cor);
        double t = tamanho;
        int x0 = (getWidth() - tamanho) / 2;
        int y0 = (getHeight() - tamanho) / 2;
        // almofada principal
        g2.fillOval(x0 + (int) (t * 0.25), y0 + (int) (t * 0.45), (int) (t * 0.5), (int) (t * 0.42));
        // dedos
        int d = (int) (t * 0.2);
        g2.fillOval(x0 + (int) (t * 0.08), y0 + (int) (t * 0.30), d, (int) (d * 1.2));
        g2.fillOval(x0 + (int) (t * 0.27), y0 + (int) (t * 0.10), d, (int) (d * 1.25));
        g2.fillOval(x0 + (int) (t * 0.53), y0 + (int) (t * 0.10), d, (int) (d * 1.25));
        g2.fillOval(x0 + (int) (t * 0.72), y0 + (int) (t * 0.30), d, (int) (d * 1.2));
        g2.dispose();
    }
}
