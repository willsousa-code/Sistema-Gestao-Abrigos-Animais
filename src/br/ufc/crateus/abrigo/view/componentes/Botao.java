package br.ufc.crateus.abrigo.view.componentes;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Botão arredondado com a cor do tema. Pode ser preenchido ou apenas contornado.
 * Herda de {@link JButton} e sobrescreve a pintura (polimorfismo na própria interface gráfica).
 */
public class Botao extends JButton {

    private static final long serialVersionUID = 1L;

    private final Color cor;
    private final boolean contorno;
    private boolean sobre;

    public Botao(String texto, Color cor) {
        this(texto, cor, false);
    }

    public Botao(String texto, Color cor, boolean contorno) {
        super(texto);
        this.cor = cor;
        this.contorno = contorno;
        setFont(Tema.FONTE_NEGRITO);
        setForeground(contorno ? cor : Color.WHITE);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                sobre = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                sobre = false;
                repaint();
            }
        });
    }

    /** Atalho para criar o botão já com a ação. */
    public Botao aoClicar(ActionListener acao) {
        addActionListener(acao);
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color base = isEnabled() ? cor : new Color(0xC9, 0xC1, 0xB9);
        if (getModel().isPressed()) {
            base = base.darker();
        } else if (sobre && isEnabled()) {
            base = contorno ? base : base.brighter();
        }
        int arco = 14;
        if (contorno) {
            g2.setColor(sobre ? Tema.PRIMARIA_CLARA : Tema.SUPERFICIE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arco, arco);
            g2.setColor(base);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arco, arco);
            setForeground(base);
        } else {
            g2.setColor(base);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arco, arco);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
