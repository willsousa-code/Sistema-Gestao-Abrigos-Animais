package br.ufc.crateus.abrigo.view.componentes;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;

/** Cartão com um indicador numérico (KPI) e uma faixa colorida à esquerda. */
public class CartaoIndicador extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Color cor;
    private final JLabel valor;

    public CartaoIndicador(String rotulo, String valorInicial, Color cor) {
        super(new BorderLayout(0, 4));
        this.cor = cor;
        setBackground(Tema.SUPERFICIE);
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Tema.BORDA),
                BorderFactory.createEmptyBorder(14, 22, 14, 14)));
        JLabel titulo = new JLabel(rotulo);
        titulo.setFont(Tema.FONTE_PEQUENA);
        titulo.setForeground(Tema.TEXTO_SUAVE);
        valor = new JLabel(valorInicial);
        valor.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
        valor.setForeground(cor);
        add(titulo, BorderLayout.NORTH);
        add(valor, BorderLayout.CENTER);
    }

    public void setValor(String texto) {
        valor.setText(texto);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(cor);
        g.fillRect(0, 0, 6, getHeight());
    }
}
