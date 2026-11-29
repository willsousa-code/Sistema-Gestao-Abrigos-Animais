package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.notificacao.Notificacao;
import br.ufc.crateus.abrigo.model.usuario.Permissao;
import br.ufc.crateus.abrigo.model.usuario.TipoUsuario;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.Formulario;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Component;


public class TelaNotificacoes extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Usuario usuario;
    private final transient Runnable aoAlterar;
    private final DefaultListModel<Notificacao> modelo = new DefaultListModel<>();
    private final JList<Notificacao> lista = new JList<>(modelo);
    private final JLabel resumo = Componentes.textoSuave("");

    public TelaNotificacoes(Sistema sistema, Usuario usuario, Runnable aoAlterar) {
        super(new BorderLayout(0, 12));
        this.sistema = sistema;
        this.usuario = usuario;
        this.aoAlterar = aoAlterar;
        setOpaque(false);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(Componentes.cabecalho("Notificações", "Novos animais, eventos, vacinas, adoções e avisos do abrigo."),
                BorderLayout.WEST);
        topo.add(resumo, BorderLayout.EAST);
        add(topo, BorderLayout.NORTH);

        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setCellRenderer(new Renderizador());
        lista.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    marcarSelecionada();
                }
            }
        });
        add(Componentes.rolagem(lista), BorderLayout.CENTER);

        JPanel botoes = Componentes.linhaBotoes(
                new Botao("Marcar como lida", Tema.SECUNDARIA).aoClicar(e -> marcarSelecionada()),
                new Botao("Marcar todas como lidas", Tema.SECUNDARIA, true).aoClicar(e -> marcarTodas()));
        if (usuario.possuiPermissao(Permissao.ENVIAR_AVISO)) {
            botoes.add(new Botao("Enviar aviso geral", Tema.PRIMARIA).aoClicar(e -> enviarAviso()));
        }
        add(botoes, BorderLayout.SOUTH);
    }

    @Override
    public void atualizar() {
        modelo.clear();
        sistema.notificacoes().listarPara(usuario).forEach(modelo::addElement);
        resumo.setText(sistema.notificacoes().contarNaoLidas(usuario) + " não lida(s) de " + modelo.size());
    }

    private void marcarSelecionada() {
        Notificacao n = lista.getSelectedValue();
        if (n == null) {
            Componentes.mostrarErro(this, "Selecione uma notificação.");
            return;
        }
        Componentes.executar(this, () -> sistema.notificacoes().marcarComoLida(usuario, n.getId()), null);
        atualizar();
        aoAlterar.run();
    }

    private void marcarTodas() {
        Componentes.executar(this, () -> sistema.notificacoes().marcarTodasComoLidas(usuario), null);
        atualizar();
        aoAlterar.run();
    }

    private void enviarAviso() {
        JTextField titulo = Componentes.campo(24);
        JTextArea mensagem = Componentes.areaTexto(4, 30);
        JComboBox<Object> publico = Componentes.combo("Todos os usuários", (Object[]) TipoUsuario.values());
        new Formulario()
                .adicionar("Título *", titulo)
                .adicionar("Mensagem *", mensagem)
                .adicionar("Enviar para", publico)
                .exibir(this, "Aviso geral do abrigo", () -> {
                    sistema.notificacoes().enviarAvisoGeral(usuario, titulo.getText(), mensagem.getText(),
                            Componentes.selecionado(publico, TipoUsuario.class));
                    Componentes.mostrarSucesso(this, "Aviso enviado.");
                });
        atualizar();
        aoAlterar.run();
    }

    
    private class Renderizador implements ListCellRenderer<Notificacao> {
        @Override
        public Component getListCellRendererComponent(JList<? extends Notificacao> l, Notificacao n, int indice,
                                                      boolean selecionado, boolean foco) {
            boolean lida = n.isLidaPor(usuario);
            JPanel painel = new JPanel(new BorderLayout(10, 2));
            painel.setBackground(selecionado ? Tema.SELECAO : lida ? Tema.SUPERFICIE : Tema.PRIMARIA_CLARA);
            painel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDA),
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)));
            JLabel marcador = new JLabel(lida ? "   " : "[!]");
            marcador.setFont(Tema.FONTE_NEGRITO);
            marcador.setForeground(Tema.PRIMARIA_ESCURA);
            JLabel titulo = new JLabel(n.getTitulo());
            titulo.setFont(lida ? Tema.FONTE_NORMAL : Tema.FONTE_NEGRITO);
            titulo.setForeground(Tema.TEXTO);
            JLabel mensagem = Componentes.textoSuave("<html><div style='width:720px'>" + n.getMensagem() + "</div></html>");
            JLabel info = Componentes.textoSuave(n.getTipo().getDescricao() + "  •  " + DataUtil.formatar(n.getDataHora())
                    + "  •  Para: " + n.getPublico());
            JPanel textos = new JPanel(new BorderLayout(0, 2));
            textos.setOpaque(false);
            textos.add(titulo, BorderLayout.NORTH);
            textos.add(mensagem, BorderLayout.CENTER);
            textos.add(info, BorderLayout.SOUTH);
            painel.add(marcador, BorderLayout.WEST);
            painel.add(textos, BorderLayout.CENTER);
            return painel;
        }
    }
}
