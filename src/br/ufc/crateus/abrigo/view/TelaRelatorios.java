package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.service.TipoRelatorio;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;


public class TelaRelatorios extends JPanel {

    private static final long serialVersionUID = 1L;

    public TelaRelatorios(Sistema sistema, Usuario usuario) {
        super(new BorderLayout(16, 12));
        setOpaque(false);
        add(Componentes.cabecalho("Relatórios", "Escolha uma opção para gerar o relatório. É possível exportar em .txt."),
                BorderLayout.NORTH);
        VisorRelatorio visor = new VisorRelatorio(sistema);

        JPanel menu = new JPanel(new GridLayout(TipoRelatorio.values().length, 1, 0, 8));
        menu.setOpaque(false);
        int numero = 1;
        for (TipoRelatorio tipo : TipoRelatorio.values()) {
            Botao botao = new Botao(numero++ + " - " + tipo.getDescricao(), Tema.PRIMARIA, true);
            botao.setHorizontalAlignment(SwingConstants.LEFT);
            botao.addActionListener(e -> Componentes.executarComResultado(this,
                    () -> sistema.relatorios().gerar(usuario, tipo), visor::exibir));
            menu.add(botao);
        }
        JPanel coluna = new JPanel(new BorderLayout());
        coluna.setOpaque(false);
        coluna.setPreferredSize(new Dimension(270, 100));
        coluna.add(menu, BorderLayout.NORTH);
        coluna.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
        add(coluna, BorderLayout.WEST);
        add(visor, BorderLayout.CENTER);
    }
}
