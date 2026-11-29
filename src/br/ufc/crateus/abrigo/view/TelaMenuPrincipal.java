package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.animal.StatusAdocao;
import br.ufc.crateus.abrigo.model.usuario.TipoUsuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.Constantes;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.LogoPata;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;


public class TelaMenuPrincipal extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final JLabel destaqueDisponiveis = new JLabel();
    private final JLabel destaqueAdotados = new JLabel();

    public TelaMenuPrincipal(JanelaPrincipal janela, Sistema sistema) {
        super(new GridLayout(1, 2));
        this.sistema = sistema;
        add(criarApresentacao());
        add(criarMenu(janela));
    }

    private JPanel criarApresentacao() {
        JPanel painel = new JPanel(new GridBagLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, Tema.PRIMARIA, getWidth(), getHeight(), Tema.PRIMARIA_ESCURA));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        JPanel coluna = new JPanel();
        coluna.setOpaque(false);
        coluna.setLayout(new BoxLayout(coluna, BoxLayout.Y_AXIS));

        LogoPata logo = new LogoPata(110, Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel nome = new JLabel(Constantes.NOME_CURTO);
        nome.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 46));
        nome.setForeground(Color.WHITE);
        JLabel descricao = new JLabel("<html><div style='width:380px'>" + Constantes.NOME_SISTEMA + "</div></html>");
        descricao.setFont(Tema.FONTE_SUBTITULO);
        descricao.setForeground(new Color(0xFF, 0xF1, 0xE4));
        JLabel frase = new JLabel("<html><div style='width:380px'>Cada resgate é uma nova chance. "
                + "Organize abrigos, cuide da saúde dos animais e encontre lares cheios de amor.</div></html>");
        frase.setFont(Tema.FONTE_NORMAL);
        frase.setForeground(Color.WHITE);
        for (JLabel destaque : new JLabel[]{destaqueDisponiveis, destaqueAdotados}) {
            destaque.setFont(Tema.FONTE_NEGRITO);
            destaque.setForeground(Color.WHITE);
        }

        coluna.add(logo);
        coluna.add(Box.createVerticalStrut(14));
        coluna.add(nome);
        coluna.add(Box.createVerticalStrut(4));
        coluna.add(descricao);
        coluna.add(Box.createVerticalStrut(22));
        coluna.add(frase);
        coluna.add(Box.createVerticalStrut(28));
        coluna.add(destaqueDisponiveis);
        coluna.add(Box.createVerticalStrut(6));
        coluna.add(destaqueAdotados);
        for (Component c : coluna.getComponents()) {
            ((javax.swing.JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        painel.add(coluna);
        return painel;
    }

    private JPanel criarMenu(JanelaPrincipal janela) {
        JPanel externo = new JPanel(new GridBagLayout());
        externo.setBackground(Tema.FUNDO);
        JPanel menu = new JPanel(new BorderLayout(0, 18));
        menu.setOpaque(false);
        menu.setPreferredSize(new Dimension(420, 470));

        JPanel topo = new JPanel(new GridLayout(2, 1));
        topo.setOpaque(false);
        topo.add(Componentes.titulo("Menu principal"));
        topo.add(Componentes.textoSuave("Escolha uma opção para continuar"));
        menu.add(topo, BorderLayout.NORTH);

        JPanel opcoes = new JPanel(new GridLayout(5, 1, 0, 12));
        opcoes.setOpaque(false);
        opcoes.add(opcao("1   Fazer login", Tema.PRIMARIA, false, () -> janela.mostrarLogin(null)));
        opcoes.add(opcao("2   Realizar cadastro", Tema.SECUNDARIA, false,
                () -> janela.mostrarCadastro(TipoUsuario.VOLUNTARIO)));
        opcoes.add(opcao("3   Visualizar animais disponíveis", Tema.PRIMARIA, true, janela::mostrarAnimaisDisponiveis));
        opcoes.add(opcao("4   Sobre o sistema", Tema.TEXTO_SUAVE, true, () -> TelaSobre.exibir(this, sistema)));
        opcoes.add(opcao("0   Encerrar programa", Tema.ERRO, true, janela::solicitarSaida));
        menu.add(opcoes, BorderLayout.CENTER);
        menu.add(Componentes.textoSuave(Constantes.INSTITUICAO), BorderLayout.SOUTH);
        externo.add(menu);
        return externo;
    }

    private Botao opcao(String texto, Color cor, boolean contorno, Runnable acao) {
        Botao botao = new Botao(texto, cor, contorno);
        botao.setHorizontalAlignment(SwingConstants.LEFT);
        botao.setFont(Tema.FONTE_SUBTITULO);
        botao.setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 22));
        botao.addActionListener(e -> acao.run());
        return botao;
    }

    @Override
    public void atualizar() {
        int disponiveis = sistema.animais().listarDisponiveis().size();
        int adotados = sistema.animais().pesquisar(null, null, null, null, null, StatusAdocao.ADOTADO, false).size();
        destaqueDisponiveis.setText("•  " + disponiveis + " animais esperando por um lar");
        destaqueAdotados.setText("•  " + adotados + " animais já adotados por aqui");
    }
}
