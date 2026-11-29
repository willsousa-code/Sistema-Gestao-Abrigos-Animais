package br.ufc.crateus.abrigo.view.area;

import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.Constantes;
import br.ufc.crateus.abrigo.view.Atualizavel;
import br.ufc.crateus.abrigo.view.JanelaPrincipal;
import br.ufc.crateus.abrigo.view.TelaNotificacoes;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.CartaoIndicador;
import br.ufc.crateus.abrigo.view.componentes.LogoPata;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public abstract class AreaUsuario extends JPanel {

    private static final long serialVersionUID = 1L;

    public static final String INICIO = "Início";
    public static final String NOTIFICACOES = "Notificações";

    protected final transient JanelaPrincipal janela;
    protected final transient Sistema sistema;
    protected final transient Usuario usuario;

    private final CardLayout cartoes = new CardLayout();
    private final JPanel conteudo = new JPanel(cartoes);
    private final JPanel menu = new JPanel();
    private final transient Map<String, JComponent> telas = new LinkedHashMap<>();
    private final transient Map<String, JButton> botoesMenu = new LinkedHashMap<>();
    private final Botao botaoNotificacoes;
    private final Timer temporizador;

    protected AreaUsuario(JanelaPrincipal janela, Sistema sistema, Usuario usuario) {
        super(new BorderLayout());
        this.janela = janela;
        this.sistema = sistema;
        this.usuario = usuario;
        setBackground(Tema.FUNDO);

        botaoNotificacoes = new Botao("Notificações", Tema.PRIMARIA_ESCURA);
        botaoNotificacoes.addActionListener(e -> selecionar(NOTIFICACOES));
        add(criarBarraSuperior(), BorderLayout.NORTH);

        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Tema.BARRA_LATERAL);
        menu.setBorder(BorderFactory.createEmptyBorder(16, 10, 16, 10));
        JScrollPane rolagemMenu = new JScrollPane(menu);
        rolagemMenu.setBorder(BorderFactory.createEmptyBorder());
        rolagemMenu.setPreferredSize(new Dimension(255, 100));
        rolagemMenu.getViewport().setBackground(Tema.BARRA_LATERAL);
        add(rolagemMenu, BorderLayout.WEST);

        conteudo.setBackground(Tema.FUNDO);
        add(conteudo, BorderLayout.CENTER);

        adicionarItem(INICIO, new PainelInicio(this));
        registrarMenu();
        adicionarItem(NOTIFICACOES, new TelaNotificacoes(sistema, usuario, this::atualizarContador));
        adicionarItem("Meu perfil", new br.ufc.crateus.abrigo.view.PainelMeuPerfil(sistema, usuario));
        menu.add(Box.createVerticalGlue());
        JButton sair = criarBotaoMenu("Sair", null);
        sair.addActionListener(e -> janela.solicitarSaida());
        menu.add(sair);

        selecionar(INICIO);
        temporizador = new Timer(4000, e -> atualizarContador());
        temporizador.start();
    }

    

    
    protected abstract void registrarMenu();

   
    public abstract String getTituloArea();

    
    public abstract List<CartaoIndicador> criarIndicadores();

    

    
    public static AreaUsuario criar(JanelaPrincipal janela, Sistema sistema, Usuario usuario) {
        return switch (usuario.getTipo()) {
            case VOLUNTARIO -> new AreaVoluntario(janela, sistema, usuario);
            case VETERINARIO -> new AreaVeterinario(janela, sistema, usuario);
            case ADMINISTRADOR -> new AreaAdministrador(janela, sistema, usuario);
        };
    }

    

    private JPanel criarBarraSuperior() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Tema.PRIMARIA);
        barra.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        JPanel marca = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        marca.setOpaque(false);
        marca.add(new LogoPata(34, Color.WHITE));
        JLabel nome = new JLabel(Constantes.NOME_CURTO + "   |   " + getTituloArea());
        nome.setFont(Tema.FONTE_SUBTITULO);
        nome.setForeground(Color.WHITE);
        marca.add(nome);
        barra.add(marca, BorderLayout.WEST);

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        direita.setOpaque(false);
        JPanel identificacao = new JPanel(new GridLayout(2, 1));
        identificacao.setOpaque(false);
        JLabel usuarioNome = new JLabel(usuario.getNome(), SwingConstants.RIGHT);
        usuarioNome.setFont(Tema.FONTE_NEGRITO);
        usuarioNome.setForeground(Color.WHITE);
        JLabel perfil = new JLabel(usuario.getTipo().getDescricao() + " • " + usuario.getDetalhePerfil(),
                SwingConstants.RIGHT);
        perfil.setFont(Tema.FONTE_PEQUENA);
        perfil.setForeground(new Color(0xFF, 0xEB, 0xD9));
        identificacao.add(usuarioNome);
        identificacao.add(perfil);
        direita.add(identificacao);
        direita.add(botaoNotificacoes);
        direita.add(new Botao("Sair", Tema.PRIMARIA_ESCURA).aoClicar(e -> janela.solicitarSaida()));
        barra.add(direita, BorderLayout.EAST);
        return barra;
    }
 
    protected final void adicionarItem(String rotulo, JComponent tela) {
        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.setBackground(Tema.FUNDO);
        envoltorio.setBorder(BorderFactory.createEmptyBorder(20, 26, 20, 26));
        envoltorio.add(tela, BorderLayout.CENTER);
        telas.put(rotulo, tela);
        conteudo.add(envoltorio, rotulo);
        JButton botao = criarBotaoMenu(rotulo, rotulo);
        botoesMenu.put(rotulo, botao);
        menu.add(botao);
        menu.add(Box.createVerticalStrut(4));
    }

    private JButton criarBotaoMenu(String texto, String destino) {
        JButton botao = new JButton(texto);
        botao.setHorizontalAlignment(SwingConstants.LEFT);
        botao.setFont(Tema.FONTE_NEGRITO);
        botao.setForeground(new Color(0xF5, 0xE9, 0xDF));
        botao.setBackground(Tema.BARRA_LATERAL);
        botao.setFocusPainted(false);
        botao.setBorderPainted(false);
        botao.setOpaque(true);
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botao.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        botao.setAlignmentX(Component.LEFT_ALIGNMENT);
        botao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        if (destino != null) {
            botao.addActionListener(e -> selecionar(destino));
        }
        return botao;
    }

    public void selecionar(String rotulo) {
        JComponent tela = telas.get(rotulo);
        if (tela == null) {
            return;
        }
        if (tela instanceof Atualizavel atualizavel) {
            atualizavel.atualizar();
        }
        cartoes.show(conteudo, rotulo);
        botoesMenu.forEach((nome, botao) -> {
            boolean ativo = nome.equals(rotulo);
            botao.setBackground(ativo ? Tema.PRIMARIA : Tema.BARRA_LATERAL);
            botao.setForeground(ativo ? Color.WHITE : new Color(0xF5, 0xE9, 0xDF));
        });
        atualizarContador();
    }

    
    public void atualizarContador() {
        int naoLidas = sistema.notificacoes().contarNaoLidas(usuario);
        botaoNotificacoes.setText(naoLidas == 0 ? "Notificações" : "Notificações (" + naoLidas + ")");
        JButton item = botoesMenu.get(NOTIFICACOES);
        if (item != null) {
            item.setText(naoLidas == 0 ? NOTIFICACOES : NOTIFICACOES + "  (" + naoLidas + ")");
        }
    }

    public void encerrar() {
        temporizador.stop();
    }

    public Sistema getSistema() {
        return sistema;
    }

    public Usuario getUsuario() {
        return usuario;
    }
}
