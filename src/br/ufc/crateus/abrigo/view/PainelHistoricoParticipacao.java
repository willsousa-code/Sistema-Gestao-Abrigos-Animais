package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.atividade.Inscricao;
import br.ufc.crateus.abrigo.model.atividade.StatusInscricao;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.view.componentes.CartaoIndicador;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.ModeloTabela;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;


public class PainelHistoricoParticipacao extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Usuario usuario;
    private final CartaoIndicador total = new CartaoIndicador("Inscrições", "0", Tema.INFO);
    private final CartaoIndicador participou = new CartaoIndicador("Participações", "0", Tema.SUCESSO);
    private final CartaoIndicador futuras = new CartaoIndicador("Agendadas", "0", Tema.PRIMARIA);
    private final ModeloTabela<Inscricao> modelo = new ModeloTabela<>(
            new String[]{"Data", "Ação", "Tipo", "Local", "Situação da inscrição"},
            i -> new Object[]{DataUtil.formatar(i.getAtividade().getDataHora()), i.getAtividade().getTitulo(),
                    i.getAtividade().getTipo(), i.getAtividade().getLocal(), i.getStatus()});

    public PainelHistoricoParticipacao(Sistema sistema, Usuario usuario) {
        super(new BorderLayout(0, 12));
        this.sistema = sistema;
        this.usuario = usuario;
        setOpaque(false);
        JPanel topo = new JPanel(new BorderLayout(0, 10));
        topo.setOpaque(false);
        topo.add(Componentes.cabecalho("Histórico de participações", "Sua trajetória nas ações do abrigo."),
                BorderLayout.NORTH);
        JPanel cartoes = new JPanel(new GridLayout(1, 3, 12, 0));
        cartoes.setOpaque(false);
        cartoes.add(total);
        cartoes.add(participou);
        cartoes.add(futuras);
        topo.add(cartoes, BorderLayout.CENTER);
        add(topo, BorderLayout.NORTH);
        add(Componentes.rolagem(Componentes.tabela(modelo)), BorderLayout.CENTER);
    }

    @Override
    public void atualizar() {
        Componentes.executarComResultado(this, () -> sistema.atividades().historicoParticipacao(usuario), lista -> {
            modelo.setItens(lista);
            total.setValor(String.valueOf(lista.size()));
            participou.setValor(String.valueOf(contar(lista, StatusInscricao.PARTICIPOU)));
            futuras.setValor(String.valueOf(lista.stream()
                    .filter(i -> i.getStatus() == StatusInscricao.CONFIRMADA && i.getAtividade().isFuturo()).count()));
        });
    }

    private static long contar(List<Inscricao> lista, StatusInscricao status) {
        return lista.stream().filter(i -> i.getStatus() == status).count();
    }
}
