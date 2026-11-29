package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.util.Constantes;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.LogoPata;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;


public final class TelaEncerramento extends JDialog {

    private static final long serialVersionUID = 1L;

    
    public enum Opcao { LOGOUT, ENCERRAR, CANCELAR }

    private Opcao escolha = Opcao.CANCELAR;

    private TelaEncerramento(JFrame dono, boolean logado) {
        super(dono, "Encerramento", true);
        JPanel painel = new JPanel(new BorderLayout(0, 16));
        painel.setBackground(Tema.FUNDO);
        painel.setBorder(BorderFactory.createEmptyBorder(26, 34, 22, 34));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        LogoPata logo = new LogoPata(56, Tema.PRIMARIA);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        textos.add(logo);
        JLabel obrigado = Componentes.subtitulo("Obrigado por utilizar o");
        JLabel nome = Componentes.subtitulo(Constantes.NOME_SISTEMA + ".");
        nome.setForeground(Tema.PRIMARIA_ESCURA);
        JLabel ate = Componentes.texto("Esperamos vê-lo novamente!");
        for (JLabel rotulo : new JLabel[]{obrigado, nome, ate}) {
            rotulo.setAlignmentX(Component.CENTER_ALIGNMENT);
            textos.add(rotulo);
        }
        painel.add(textos, BorderLayout.CENTER);

        Botao logout = new Botao("Fazer logout", Tema.SECUNDARIA).aoClicar(e -> fechar(Opcao.LOGOUT));
        logout.setEnabled(logado);
        Botao encerrar = new Botao("Encerrar sistema", Tema.ERRO).aoClicar(e -> fechar(Opcao.ENCERRAR));
        Botao cancelar = new Botao("Cancelar", Tema.TEXTO_SUAVE, true).aoClicar(e -> fechar(Opcao.CANCELAR));
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        botoes.setOpaque(false);
        botoes.add(logout);
        botoes.add(encerrar);
        botoes.add(cancelar);
        painel.add(botoes, BorderLayout.SOUTH);

        setContentPane(painel);
        pack();
        setResizable(false);
        setLocationRelativeTo(dono);
    }

    private void fechar(Opcao opcao) {
        escolha = opcao;
        dispose();
    }

    public static Opcao exibir(JFrame dono, boolean logado) {
        TelaEncerramento tela = new TelaEncerramento(dono, logado);
        tela.setVisible(true);
        return tela.escolha;
    }
}
