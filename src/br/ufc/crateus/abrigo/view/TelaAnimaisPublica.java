package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.Constantes;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.LogoPata;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;


public class TelaAnimaisPublica extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final TelaAnimaisDisponiveis conteudo;

    public TelaAnimaisPublica(JanelaPrincipal janela, Sistema sistema) {
        super(new BorderLayout());
        setBackground(Tema.FUNDO);

        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Tema.PRIMARIA);
        barra.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        JPanel marca = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        marca.setOpaque(false);
        marca.add(new LogoPata(30, Color.WHITE));
        JLabel nome = new JLabel(Constantes.NOME_CURTO + "  •  Visitante");
        nome.setFont(Tema.FONTE_SUBTITULO);
        nome.setForeground(Color.WHITE);
        marca.add(nome);
        barra.add(marca, BorderLayout.WEST);
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setOpaque(false);
        acoes.add(new Botao("Fazer login", Tema.PRIMARIA_ESCURA).aoClicar(e -> janela.mostrarLogin(null)));
        acoes.add(new Botao("← Menu principal", Tema.PRIMARIA_ESCURA).aoClicar(e -> janela.mostrarInicio()));
        barra.add(acoes, BorderLayout.EAST);
        add(barra, BorderLayout.NORTH);

        conteudo = new TelaAnimaisDisponiveis(janela, sistema, null);
        conteudo.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));
        add(conteudo, BorderLayout.CENTER);
    }

    @Override
    public void atualizar() {
        conteudo.atualizar();
    }
}
