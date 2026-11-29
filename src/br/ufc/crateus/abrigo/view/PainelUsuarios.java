package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.usuario.TipoUsuario;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.Formulario;
import br.ufc.crateus.abrigo.view.componentes.ModeloTabela;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.util.List;

public class PainelUsuarios extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Usuario usuario;
    private final JComboBox<Object> filtro = Componentes.combo("Todos os perfis", (Object[]) TipoUsuario.values());
    private final ModeloTabela<Usuario> modelo = new ModeloTabela<>(
            new String[]{"ID", "Nome", "E-mail", "Telefone", "Perfil", "Detalhe", "Cadastro", "Situação"},
            u -> new Object[]{u.getId(), u.getNome(), u.getEmail(), u.getTelefone(), u.getTipo(), u.getDetalhePerfil(),
                    DataUtil.formatar(u.getDataCadastro()), u.isAtivo() ? "Ativo" : "Desativado"});
    private final JTable tabela = Componentes.tabela(modelo);

    public PainelUsuarios(Sistema sistema, Usuario usuario) {
        super(new BorderLayout(0, 12));
        this.sistema = sistema;
        this.usuario = usuario;
        setOpaque(false);
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(Componentes.cabecalho("Gerenciar usuários",
                "Voluntários, veterinários e administradores. Administradores só podem ser criados aqui."), BorderLayout.WEST);
        topo.add(Componentes.linhaBotoes(Componentes.texto("Mostrar:"), filtro), BorderLayout.EAST);
        filtro.addActionListener(e -> atualizar());
        add(topo, BorderLayout.NORTH);
        tabela.getColumnModel().getColumn(0).setMaxWidth(45);
        add(Componentes.rolagem(tabela), BorderLayout.CENTER);
        add(Componentes.linhaBotoes(
                new Botao("Novo usuário", Tema.PRIMARIA).aoClicar(e -> novo()),
                new Botao("Ativar / desativar", Tema.ALERTA, true).aoClicar(e -> alternar()),
                new Botao("Redefinir senha", Tema.SECUNDARIA, true).aoClicar(e -> redefinirSenha()),
                new Botao("Remover", Tema.ERRO, true).aoClicar(e -> remover())), BorderLayout.SOUTH);
    }

    @Override
    public void atualizar() {
        TipoUsuario tipo = Componentes.selecionado(filtro, TipoUsuario.class);
        Componentes.executarComResultado(this, () -> sistema.usuarios().listarTodos(usuario), (List<Usuario> lista) ->
                modelo.setItens(tipo == null ? lista : lista.stream().filter(u -> u.getTipo() == tipo).toList()));
    }

    private Usuario selecionado() {
        Usuario u = modelo.getItem(Componentes.linhaSelecionada(tabela));
        if (u == null) {
            Componentes.mostrarErro(this, "Selecione um usuário.");
        }
        return u;
    }

    private void novo() {
        TipoUsuario tipo = (TipoUsuario) JOptionPane.showInputDialog(this, "Perfil do novo usuário:", "Novo usuário",
                JOptionPane.QUESTION_MESSAGE, null, TipoUsuario.values(), TipoUsuario.ADMINISTRADOR);
        if (tipo == null) {
            return;
        }
        JTextField nome = Componentes.campo(22);
        JTextField email = Componentes.campo(22);
        JTextField telefone = Componentes.campo(14);
        JPasswordField senha = Componentes.campoSenha();
        JTextField detalhe1 = Componentes.campo(18);
        JTextField detalhe2 = Componentes.campo(18);
        Formulario formulario = new Formulario()
                .adicionar("Nome *", nome)
                .adicionar("E-mail *", email)
                .adicionar("Telefone *", telefone)
                .adicionar("Senha inicial *", senha);
        switch (tipo) {
            case VOLUNTARIO -> formulario.adicionar("Disponibilidade", detalhe1).adicionar("Interesses", detalhe2);
            case VETERINARIO -> formulario.adicionar("CRMV *", detalhe1).adicionar("Especialidade", detalhe2);
            case ADMINISTRADOR -> formulario.adicionar("Cargo", detalhe1);
        }
        formulario.exibir(this, "Novo " + tipo.getDescricao().toLowerCase(), () -> {
            sistema.usuarios().cadastrarPeloAdministrador(usuario, tipo, nome.getText(), email.getText(),
                    new String(senha.getPassword()), telefone.getText(), detalhe1.getText(), detalhe2.getText());
            Componentes.mostrarSucesso(this, tipo.getDescricao() + " cadastrado(a) com sucesso.");
        });
        atualizar();
    }

    private void alternar() {
        Usuario u = selecionado();
        if (u != null && Componentes.confirmar(this, (u.isAtivo() ? "Desativar" : "Reativar") + " a conta de " + u.getNome() + "?")) {
            Componentes.executar(this, () -> sistema.usuarios().alterarStatus(usuario, u.getId(), !u.isAtivo()),
                    "Conta " + (u.isAtivo() ? "desativada" : "reativada") + ".");
            atualizar();
        }
    }

    private void redefinirSenha() {
        Usuario u = selecionado();
        if (u == null) {
            return;
        }
        JPasswordField senha = Componentes.campoSenha();
        new Formulario().adicionar("Nova senha *", senha).exibir(this, "Redefinir senha de " + u.getNome(), () -> {
            sistema.usuarios().redefinirSenha(usuario, u.getId(), new String(senha.getPassword()));
            Componentes.mostrarSucesso(this, "Senha redefinida.");
        });
    }

    private void remover() {
        Usuario u = selecionado();
        if (u != null && Componentes.confirmar(this, "Remover definitivamente a conta de " + u.getNome() + "?")) {
            Componentes.executar(this, () -> sistema.usuarios().remover(usuario, u.getId()), "Usuário removido.");
            atualizar();
        }
    }
}
