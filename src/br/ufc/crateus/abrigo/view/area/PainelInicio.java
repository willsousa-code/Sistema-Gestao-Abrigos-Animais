package br.ufc.crateus.abrigo.view.area;

import br.ufc.crateus.abrigo.model.atividade.Atividade;
import br.ufc.crateus.abrigo.model.notificacao.Notificacao;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.view.Atualizavel;
import br.ufc.crateus.abrigo.view.componentes.CartaoIndicador;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Tela inicial de qualquer área. Os indicadores vêm de {@link AreaUsuario#criarIndicadores()},
 * que cada perfil implementa de um jeito (polimorfismo).
 */
public class PainelInicio extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient AreaUsuario area;
    private final JPanel indicadores = new JPanel();
    private final JPanel ultimasNotificacoes = new JPanel();
    private final JPanel proximosEventos = new JPanel();

    public PainelInicio(AreaUsuario area) {
        super(new BorderLayout(0, 18));
        this.area = area;
        setOpaque(false);

        String data = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd 'de' MMMM 'de' yyyy",
                Locale.of("pt", "BR")));
        JPanel topo = new JPanel(new BorderLayout(0, 16));
        topo.setOpaque(false);
        topo.add(Componentes.cabecalho("Olá, " + area.getUsuario().getNome().split(" ")[0] + "!",
                Character.toUpperCase(data.charAt(0)) + data.substring(1) + "  •  " + area.getTituloArea()),
                BorderLayout.NORTH);
        indicadores.setOpaque(false);
        topo.add(indicadores, BorderLayout.CENTER);
        add(topo, BorderLayout.NORTH);

        JPanel listas = new JPanel(new GridLayout(1, 2, 18, 0));
        listas.setOpaque(false);
        listas.add(caixa("Últimas notificações", ultimasNotificacoes));
        listas.add(caixa("Próximos eventos e atividades", proximosEventos));
        add(listas, BorderLayout.CENTER);
    }

    private JPanel caixa(String titulo, JPanel lista) {
        JPanel caixa = Componentes.cartao(new BorderLayout(0, 10));
        caixa.add(Componentes.subtitulo(titulo), BorderLayout.NORTH);
        lista.setOpaque(false);
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        caixa.add(lista, BorderLayout.CENTER);
        return caixa;
    }

    @Override
    public void atualizar() {
        indicadores.removeAll();
        List<CartaoIndicador> cartoes = area.criarIndicadores();
        indicadores.setLayout(new GridLayout(1, Math.max(1, cartoes.size()), 14, 0));
        cartoes.forEach(indicadores::add);

        ultimasNotificacoes.removeAll();
        List<Notificacao> notificacoes = area.getSistema().notificacoes().listarPara(area.getUsuario());
        notificacoes.stream().limit(6).forEach(n -> ultimasNotificacoes.add(linha(
                (n.isLidaPor(area.getUsuario()) ? "" : "[!] ") + n.getTitulo(), n.getMensagem(),
                n.isLidaPor(area.getUsuario()) ? Tema.TEXTO_SUAVE : Tema.PRIMARIA_ESCURA)));
        if (notificacoes.isEmpty()) {
            ultimasNotificacoes.add(Componentes.textoSuave("Nenhuma notificação."));
        }

        proximosEventos.removeAll();
        List<Atividade> eventos = new java.util.ArrayList<>(area.getSistema().eventos().listarDisponiveis());
        eventos.addAll(area.getSistema().atividades().listarApoioDisponiveis());
        eventos.sort(java.util.Comparator.comparing(Atividade::getDataHora));
        eventos.stream().limit(6).forEach(e -> proximosEventos.add(linha(
                DataUtil.formatar(e.getDataHora()) + "  •  " + e.getTitulo(),
                e.getTipo().getDescricao() + " - " + e.getLocal() + " (" + e.getVagasRestantes() + " vagas)",
                Tema.SECUNDARIA)));
        if (eventos.isEmpty()) {
            proximosEventos.add(Componentes.textoSuave("Nenhum evento agendado."));
        }
        revalidate();
        repaint();
    }

    private static JPanel linha(String titulo, String descricao, java.awt.Color cor) {
        JPanel linha = new JPanel(new BorderLayout());
        linha.setOpaque(false);
        linha.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDA),
                BorderFactory.createEmptyBorder(6, 2, 6, 2)));
        JLabel t = new JLabel(titulo);
        t.setFont(Tema.FONTE_NEGRITO);
        t.setForeground(cor);
        linha.add(t, BorderLayout.NORTH);
        linha.add(Componentes.textoSuave("<html><div style='width:380px'>" + descricao + "</div></html>"),
                BorderLayout.CENTER);
        linha.setAlignmentX(Component.LEFT_ALIGNMENT);
        linha.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, linha.getPreferredSize().height + 6));
        return linha;
    }
}
