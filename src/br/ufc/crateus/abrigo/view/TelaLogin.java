package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.exception.AbrigoException;
import br.ufc.crateus.abrigo.model.usuario.TipoUsuario;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.LogoPata;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;


public class TelaLogin extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient JanelaPrincipal janela;
    private final transient Sistema sistema;
    private final JTextField email = Componentes.campo(22);
    private final JPasswordField senha = Componentes.campoSenha();

    public TelaLogin(JanelaPrincipal janela, Sistema sistema) {
        super(new GridBagLayout());
        this.janela = janela;
        this.sistema = sistema;
        setBackground(Tema.FUNDO);

        JPanel cartao = new JPanel();
        cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));
        cartao.setBackground(Tema.SUPERFICIE);
        cartao.setBorder(Componentes.bordaCartao(30));
        cartao.setPreferredSize(new Dimension(440, 600));

        LogoPata logo = new LogoPata(54, Tema.PRIMARIA);
        JLabel titulo = Componentes.titulo("Sistema de Gerenciamento de Abrigos");
        titulo.setFont(Tema.FONTE_SUBTITULO);
        JLabel subtitulo = Componentes.textoSuave("Entre com sua conta para continuar");

        Botao entrar = new Botao("ENTRAR", Tema.PRIMARIA).aoClicar(e -> entrar());
        Botao cadastrar = new Botao("CADASTRAR-SE", Tema.SECUNDARIA, true)
                .aoClicar(e -> janela.mostrarCadastro(TipoUsuario.VOLUNTARIO));
        JPanel botoes = new JPanel(new GridLayout(1, 2, 10, 0));
        botoes.setOpaque(false);
        botoes.add(entrar);
        botoes.add(cadastrar);

        JPanel cadastroRapido = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        cadastroRapido.setOpaque(false);
        cadastroRapido.add(Componentes.textoSuave("Cadastre-se como:  "));
        cadastroRapido.add(link("(1) Voluntário", () -> janela.mostrarCadastro(TipoUsuario.VOLUNTARIO)));
        cadastroRapido.add(Componentes.textoSuave("   "));
        cadastroRapido.add(link("(2) Veterinário", () -> janela.mostrarCadastro(TipoUsuario.VETERINARIO)));

        JLabel contas = Componentes.textoSuave("<html><b>Contas de demonstração</b><br>"
                + "Administrador: admin@abrigo.org / admin123<br>"
                + "Veterinário: vet@abrigo.org / vet123<br>"
                + "Voluntário: voluntario@abrigo.org / vol123</html>");
        contas.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Tema.BORDA),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        contas.setOpaque(true);
        contas.setBackground(Tema.ZEBRA);

        Botao voltar = new Botao("← Voltar ao menu principal", Tema.TEXTO_SUAVE, true).aoClicar(e -> janela.mostrarInicio());

        email.addActionListener(e -> senha.requestFocusInWindow());
        senha.addActionListener(e -> entrar());

        adicionar(cartao, logo, 10);
        adicionar(cartao, titulo, 2);
        adicionar(cartao, subtitulo, 20);
        adicionar(cartao, Componentes.subtitulo("E-mail"), 4);
        adicionar(cartao, email, 12);
        adicionar(cartao, Componentes.subtitulo("Senha"), 4);
        adicionar(cartao, senha, 18);
        adicionar(cartao, botoes, 18);
        adicionar(cartao, Componentes.texto("Ainda não possui conta?"), 4);
        adicionar(cartao, cadastroRapido, 18);
        adicionar(cartao, contas, 14);
        adicionar(cartao, voltar, 0);
        add(cartao);
    }

    private static void adicionar(JPanel painel, JComponent componente, int espacoDepois) {
        componente.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (componente instanceof JTextField || componente instanceof JPanel) {
            componente.setMaximumSize(new Dimension(Integer.MAX_VALUE, componente.getPreferredSize().height));
        }
        painel.add(componente);
        painel.add(Box.createVerticalStrut(espacoDepois));
    }

    private static JButton link(String texto, Runnable acao) {
        JButton botao = new JButton("<html><u>" + texto + "</u></html>");
        botao.setForeground(Tema.PRIMARIA_ESCURA);
        botao.setFont(Tema.FONTE_NEGRITO);
        botao.setBorder(BorderFactory.createEmptyBorder());
        botao.setContentAreaFilled(false);
        botao.setFocusPainted(false);
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botao.addActionListener(e -> acao.run());
        return botao;
    }

   
    public void preparar(String emailSugerido) {
        email.setText(emailSugerido == null ? "" : emailSugerido);
        senha.setText("");
        (emailSugerido == null ? email : senha).requestFocusInWindow();
    }

    private void entrar() {
        try {
            Usuario usuario = sistema.login(email.getText(), new String(senha.getPassword()));
            senha.setText("");
            janela.entrar(usuario);
        } catch (AbrigoException e) {
            Componentes.mostrarErro(this, e);
            senha.setText("");
        }
    }
}
