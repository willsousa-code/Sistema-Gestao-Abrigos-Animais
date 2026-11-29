package br.ufc.crateus.abrigo.view.componentes;

import br.ufc.crateus.abrigo.exception.AbrigoException;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Monta formulários de cadastro (rótulo + campo) exibidos em caixa de diálogo
 * do {@link JOptionPane}. Se a ação de confirmação lançar uma exceção de regra
 * de negócio, o erro é mostrado e o formulário reaparece com os dados preenchidos.
 */
public class Formulario {

    private final JPanel painel = new JPanel(new GridBagLayout());
    private int linha;

    public Formulario() {
        painel.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));
    }

    /** Adiciona um campo; rótulos terminados em * indicam obrigatoriedade. */
    public Formulario adicionar(String rotulo, JComponent campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = linha++;
        c.insets = new Insets(4, 4, 4, 8);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        JLabel label = new JLabel(rotulo);
        label.setFont(Tema.FONTE_NEGRITO);
        painel.add(label, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        if (campo instanceof JTextArea area) {
            JScrollPane rolagem = new JScrollPane(area);
            rolagem.setPreferredSize(new Dimension(320, 70));
            painel.add(rolagem, c);
        } else {
            campo.setPreferredSize(new Dimension(320, campo.getPreferredSize().height));
            painel.add(campo, c);
        }
        return this;
    }

    /** Texto explicativo ocupando as duas colunas. */
    public Formulario dica(String texto) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = linha++;
        c.gridx = 0;
        c.gridwidth = 2;
        c.insets = new Insets(2, 4, 8, 4);
        c.anchor = GridBagConstraints.WEST;
        painel.add(Componentes.textoSuave("<html><div style='width:420px'>" + texto + "</div></html>"), c);
        return this;
    }

    public JPanel getPainel() {
        return painel;
    }

    /**
     * Exibe o formulário até a ação ser concluída sem erros ou o usuário cancelar.
     *
     * @return {@code true} se a ação foi concluída
     */
    public boolean exibir(Component pai, String titulo, AcaoSistema aoConfirmar) {
        while (true) {
            int opcao = JOptionPane.showConfirmDialog(pai, painel, titulo, JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (opcao != JOptionPane.OK_OPTION) {
                return false;
            }
            try {
                aoConfirmar.executar();
                return true;
            } catch (AbrigoException e) {
                Componentes.mostrarErro(pai, e);
            }
        }
    }
}
