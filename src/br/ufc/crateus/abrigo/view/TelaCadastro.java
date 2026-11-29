package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.usuario.TipoUsuario;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

public class TelaCadastro extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient JanelaPrincipal janela;
    private final transient Sistema sistema;

    private final JToggleButton opcaoVoluntario = new JToggleButton("Voluntário");
    private final JToggleButton opcaoVeterinario = new JToggleButton("Veterinário");
    private final CardLayout cartoesEspecificos = new CardLayout();
    private final JPanel painelEspecifico = new JPanel(cartoesEspecificos);

    private final JTextField nome = Componentes.campo(24);
    private final JTextField email = Componentes.campo(24);
    private final JTextField telefone = Componentes.campo(24);
    private final JPasswordField senha = Componentes.campoSenha();
    private final JPasswordField confirmacao = Componentes.campoSenha();
    private final JTextField disponibilidade = Componentes.campo(24);
    private final JTextField interesses = Componentes.campo(24);
    private final JTextField crmv = Componentes.campo(24);
    private final JTextField especialidade = Componentes.campo(24);

    public TelaCadastro(JanelaPrincipal janela, Sistema sistema) {
        super(new GridBagLayout());
        this.janela = janela;
        this.sistema = sistema;
        setBackground(Tema.FUNDO);

        JPanel cartao = Componentes.cartao(new BorderLayout(0, 16));
        cartao.setBorder(Componentes.bordaCartao(28));
        cartao.setPreferredSize(new Dimension(560, 640));

        JPanel topo = new JPanel(new BorderLayout(0, 12));
        topo.setOpaque(false);
        topo.add(Componentes.cabecalho("Criar conta", "Campos com * são obrigatórios"), BorderLayout.NORTH);
        topo.add(criarSeletorPerfil(), BorderLayout.CENTER);
        cartao.add(topo, BorderLayout.NORTH);

        JPanel campos = new JPanel(new GridBagLayout());
        campos.setOpaque(false);
        int linha = 0;
        linha = campo(campos, linha, "Nome completo *", nome);
        linha = campo(campos, linha, "E-mail *", email);
        linha = campo(campos, linha, "Telefone *", telefone);
        linha = campo(campos, linha, "Senha * (mín. 6)", senha);
        linha = campo(campos, linha, "Confirmar senha *", confirmacao);

        JPanel voluntario = new JPanel(new GridBagLayout());
        voluntario.setOpaque(false);
        campo(voluntario, campo(voluntario, 0, "Disponibilidade", disponibilidade), "Áreas de interesse", interesses);
        JPanel veterinario = new JPanel(new GridBagLayout());
        veterinario.setOpaque(false);
        campo(veterinario, campo(veterinario, 0, "CRMV *", crmv), "Especialidade", especialidade);
        painelEspecifico.setOpaque(false);
        painelEspecifico.add(voluntario, TipoUsuario.VOLUNTARIO.name());
        painelEspecifico.add(veterinario, TipoUsuario.VETERINARIO.name());

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = linha;
        c.gridx = 0;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        campos.add(painelEspecifico, c);
        cartao.add(campos, BorderLayout.CENTER);

        Botao cadastrar = new Botao("CADASTRAR", Tema.PRIMARIA).aoClicar(e -> cadastrar());
        Botao jaTenho = new Botao("Já tenho conta", Tema.SECUNDARIA, true).aoClicar(e -> janela.mostrarLogin(null));
        Botao voltar = new Botao("Voltar", Tema.TEXTO_SUAVE, true).aoClicar(e -> janela.mostrarInicio());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        botoes.add(voltar);
        botoes.add(jaTenho);
        botoes.add(cadastrar);
        cartao.add(botoes, BorderLayout.SOUTH);
        add(cartao);
    }

    private JPanel criarSeletorPerfil() {
        JPanel painel = new JPanel(new BorderLayout(0, 6));
        painel.setOpaque(false);
        painel.add(Componentes.subtitulo("Cadastre-se como:"), BorderLayout.NORTH);
        JPanel opcoes = new JPanel(new GridLayout(1, 2, 10, 0));
        opcoes.setOpaque(false);
        ButtonGroup grupo = new ButtonGroup();
        for (JToggleButton botao : new JToggleButton[]{opcaoVoluntario, opcaoVeterinario}) {
            botao.setFont(Tema.FONTE_NEGRITO);
            botao.setFocusPainted(false);
            botao.setBackground(Tema.SUPERFICIE);
            botao.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Tema.PRIMARIA, 2),
                    BorderFactory.createEmptyBorder(8, 8, 8, 8)));
            grupo.add(botao);
            opcoes.add(botao);
        }
        opcaoVoluntario.addActionListener(e -> selecionar(TipoUsuario.VOLUNTARIO));
        opcaoVeterinario.addActionListener(e -> selecionar(TipoUsuario.VETERINARIO));
        painel.add(opcoes, BorderLayout.CENTER);
        return painel;
    }

    private static int campo(JPanel painel, int linha, String rotulo, javax.swing.JComponent campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = linha;
        c.insets = new Insets(5, 0, 5, 12);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        JLabel label = Componentes.texto(rotulo);
        label.setPreferredSize(new Dimension(150, 24));
        painel.add(label, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        painel.add(campo, c);
        return linha + 1;
    }

    private void selecionar(TipoUsuario tipo) {
        cartoesEspecificos.show(painelEspecifico, tipo.name());
        boolean vol = tipo == TipoUsuario.VOLUNTARIO;
        opcaoVoluntario.setSelected(vol);
        opcaoVeterinario.setSelected(!vol);
        opcaoVoluntario.setBackground(vol ? Tema.PRIMARIA_CLARA : Tema.SUPERFICIE);
        opcaoVeterinario.setBackground(vol ? Tema.SUPERFICIE : Tema.PRIMARIA_CLARA);
    }

    /** Limpa o formulário e pré-seleciona o perfil. */
    public void preparar(TipoUsuario tipo) {
        for (JTextField campo : new JTextField[]{nome, email, telefone, senha, confirmacao, disponibilidade,
                interesses, crmv, especialidade}) {
            campo.setText("");
        }
        selecionar(tipo == TipoUsuario.VETERINARIO ? TipoUsuario.VETERINARIO : TipoUsuario.VOLUNTARIO);
        nome.requestFocusInWindow();
    }

    private void cadastrar() {
        String senhaTexto = new String(senha.getPassword());
        String confirmacaoTexto = new String(confirmacao.getPassword());
        Usuario[] criado = new Usuario[1];
        boolean ok = Componentes.executar(this, () -> {
            if (opcaoVeterinario.isSelected()) {
                criado[0] = sistema.usuarios().cadastrarVeterinario(nome.getText(), email.getText(), senhaTexto,
                        confirmacaoTexto, telefone.getText(), crmv.getText(), especialidade.getText());
            } else {
                criado[0] = sistema.usuarios().cadastrarVoluntario(nome.getText(), email.getText(), senhaTexto,
                        confirmacaoTexto, telefone.getText(), disponibilidade.getText(), interesses.getText());
            }
        }, null);
        if (ok) {
            Componentes.mostrarSucesso(this, "Cadastro de " + criado[0].getTipo().getDescricao().toLowerCase()
                    + " realizado com sucesso!\nFaça login para acessar o sistema.");
            janela.mostrarLogin(criado[0].getEmail());
        }
    }
}
