package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.usuario.Permissao;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.Formulario;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.stream.Collectors;


public class PainelMeuPerfil extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Usuario usuario;
    private final JLabel dados = Componentes.texto("");
    private final JLabel permissoes = Componentes.texto("");

    public PainelMeuPerfil(Sistema sistema, Usuario usuario) {
        super(new BorderLayout(0, 14));
        this.sistema = sistema;
        this.usuario = usuario;
        setOpaque(false);
        add(Componentes.cabecalho("Meu perfil", "Informações da sua conta e permissões do seu perfil."),
                BorderLayout.NORTH);
        JPanel centro = new JPanel(new GridLayout(1, 2, 16, 0));
        centro.setOpaque(false);
        JPanel cartaoDados = Componentes.cartao(new BorderLayout(0, 10));
        cartaoDados.add(Componentes.subtitulo("Dados da conta"), BorderLayout.NORTH);
        cartaoDados.add(dados, BorderLayout.CENTER);
        cartaoDados.add(Componentes.linhaBotoes(
                new Botao("Editar dados", Tema.SECUNDARIA).aoClicar(e -> editar()),
                new Botao("Alterar senha", Tema.PRIMARIA, true).aoClicar(e -> alterarSenha())), BorderLayout.SOUTH);
        JPanel cartaoPermissoes = Componentes.cartao(new BorderLayout(0, 10));
        cartaoPermissoes.add(Componentes.subtitulo("O que o perfil " + usuario.getTipo() + " pode fazer"),
                BorderLayout.NORTH);
        cartaoPermissoes.add(permissoes, BorderLayout.CENTER);
        centro.add(cartaoDados);
        centro.add(cartaoPermissoes);
        add(centro, BorderLayout.CENTER);
    }

    @Override
    public void atualizar() {
        dados.setText("<html><table cellpadding=4>"
                + "<tr><td><b>Nome</b></td><td>" + usuario.getNome() + "</td></tr>"
                + "<tr><td><b>E-mail</b></td><td>" + usuario.getEmail() + "</td></tr>"
                + "<tr><td><b>Telefone</b></td><td>" + usuario.getTelefone() + "</td></tr>"
                + "<tr><td><b>Perfil</b></td><td>" + usuario.getTipo() + "</td></tr>"
                + "<tr><td><b>Detalhe</b></td><td>" + usuario.getDetalhePerfil() + "</td></tr>"
                + "<tr><td><b>Cadastro</b></td><td>" + DataUtil.formatar(usuario.getDataCadastro()) + "</td></tr>"
                + "</table></html>");
        permissoes.setText("<html>" + usuario.getPermissoes().stream()
                .sorted()
                .map(Permissao::getDescricao)
                .map(p -> "•  " + p)
                .collect(Collectors.joining("<br>")) + "</html>");
    }

    private void editar() {
        JTextField nome = Componentes.campo(usuario.getNome());
        JTextField telefone = Componentes.campo(usuario.getTelefone());
        new Formulario()
                .adicionar("Nome *", nome)
                .adicionar("Telefone *", telefone)
                .exibir(this, "Editar dados", () -> {
                    sistema.usuarios().atualizarPerfil(usuario, nome.getText(), telefone.getText());
                    Componentes.mostrarSucesso(this, "Dados atualizados.");
                });
        atualizar();
    }

    private void alterarSenha() {
        JPasswordField atual = Componentes.campoSenha();
        JPasswordField nova = Componentes.campoSenha();
        JPasswordField confirmacao = Componentes.campoSenha();
        new Formulario()
                .adicionar("Senha atual *", atual)
                .adicionar("Nova senha *", nova)
                .adicionar("Confirmar nova senha *", confirmacao)
                .exibir(this, "Alterar senha", () -> {
                    sistema.usuarios().alterarSenha(usuario, new String(atual.getPassword()),
                            new String(nova.getPassword()), new String(confirmacao.getPassword()));
                    Componentes.mostrarSucesso(this, "Senha alterada com sucesso.");
                });
    }
}
