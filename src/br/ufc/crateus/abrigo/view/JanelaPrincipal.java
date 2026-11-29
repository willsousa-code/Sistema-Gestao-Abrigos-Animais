package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.usuario.TipoUsuario;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.Constantes;
import br.ufc.crateus.abrigo.view.area.AreaUsuario;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;


public class JanelaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String INICIO = "inicio";
    private static final String LOGIN = "login";
    private static final String CADASTRO = "cadastro";
    private static final String ANIMAIS = "animais";
    private static final String AREA = "area";

    private final transient Sistema sistema;
    private final CardLayout cartoes = new CardLayout();
    private final JPanel conteudo = new JPanel(cartoes);
    private final TelaMenuPrincipal menuPrincipal;
    private final TelaLogin telaLogin;
    private final TelaCadastro telaCadastro;
    private final TelaAnimaisPublica telaAnimais;
    private AreaUsuario area;

    public JanelaPrincipal(Sistema sistema) {
        super(Constantes.NOME_CURTO + " - " + Constantes.NOME_SISTEMA);
        this.sistema = sistema;
        menuPrincipal = new TelaMenuPrincipal(this, sistema);
        telaLogin = new TelaLogin(this, sistema);
        telaCadastro = new TelaCadastro(this, sistema);
        telaAnimais = new TelaAnimaisPublica(this, sistema);

        conteudo.add(menuPrincipal, INICIO);
        conteudo.add(telaLogin, LOGIN);
        conteudo.add(telaCadastro, CADASTRO);
        conteudo.add(telaAnimais, ANIMAIS);
        setContentPane(conteudo);

        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                solicitarSaida();
            }
        });
        setMinimumSize(new Dimension(1100, 700));
        setSize(1320, 820);
        setLocationRelativeTo(null);
        mostrarInicio();
    }

    

    public void mostrarInicio() {
        menuPrincipal.atualizar();
        cartoes.show(conteudo, INICIO);
    }

    public void mostrarLogin(String emailSugerido) {
        telaLogin.preparar(emailSugerido);
        cartoes.show(conteudo, LOGIN);
    }

    public void mostrarCadastro(TipoUsuario tipo) {
        telaCadastro.preparar(tipo);
        cartoes.show(conteudo, CADASTRO);
    }

    public void mostrarAnimaisDisponiveis() {
        telaAnimais.atualizar();
        cartoes.show(conteudo, ANIMAIS);
    }

   
    public void entrar(Usuario usuario) {
        if (area != null) {
            area.encerrar();
            conteudo.remove(area);
        }
        area = AreaUsuario.criar(this, sistema, usuario);
        conteudo.add(area, AREA);
        cartoes.show(conteudo, AREA);
        conteudo.revalidate();
    }

   
    public void solicitarSaida() {
        TelaEncerramento.Opcao opcao = TelaEncerramento.exibir(this, sistema.isLogado());
        switch (opcao) {
            case LOGOUT -> logout();
            case ENCERRAR -> encerrar();
            default -> {
                
            }
        }
    }

    public void logout() {
        sistema.logout();
        if (area != null) {
            area.encerrar();
            conteudo.remove(area);
            area = null;
        }
        mostrarInicio();
    }

    public void encerrar() {
        sistema.logout();
        dispose();
        System.exit(0);
    }
}
