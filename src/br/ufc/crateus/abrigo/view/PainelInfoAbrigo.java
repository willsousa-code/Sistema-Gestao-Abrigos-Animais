package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.InfoAbrigo;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.Formulario;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;
import java.awt.BorderLayout;


public class PainelInfoAbrigo extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Usuario usuario;
    private final JTextField nome = Componentes.campo(30);
    private final JTextField endereco = Componentes.campo(30);
    private final JTextField cidade = Componentes.campo(30);
    private final JTextField telefone = Componentes.campo(30);
    private final JTextField email = Componentes.campo(30);
    private final JTextField horario = Componentes.campo(30);
    private final JTextField capacidade = Componentes.campo(30);
    private final JProgressBar ocupacao = new JProgressBar();

    public PainelInfoAbrigo(Sistema sistema, Usuario usuario) {
        super(new BorderLayout(0, 14));
        this.sistema = sistema;
        this.usuario = usuario;
        setOpaque(false);
        add(Componentes.cabecalho("Informações do abrigo", "Dados exibidos em \"Sobre o sistema\" e nos relatórios."),
                BorderLayout.NORTH);

        Formulario formulario = new Formulario()
                .adicionar("Nome do abrigo *", nome)
                .adicionar("Endereço *", endereco)
                .adicionar("Cidade *", cidade)
                .adicionar("Telefone *", telefone)
                .adicionar("E-mail *", email)
                .adicionar("Horário de funcionamento *", horario)
                .adicionar("Capacidade máxima *", capacidade)
                .adicionar("Ocupação atual", ocupacao);
        ocupacao.setStringPainted(true);
        ocupacao.setForeground(Tema.PRIMARIA);
        JPanel cartao = Componentes.cartao(new BorderLayout(0, 10));
        cartao.add(formulario.getPainel(), BorderLayout.CENTER);
        cartao.add(Componentes.linhaBotoes(new Botao("Salvar alterações", Tema.PRIMARIA).aoClicar(e -> salvar()),
                new Botao("Desfazer", Tema.TEXTO_SUAVE, true).aoClicar(e -> atualizar())), BorderLayout.SOUTH);
        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.setOpaque(false);
        envoltorio.add(cartao, BorderLayout.NORTH);
        add(envoltorio, BorderLayout.CENTER);
    }

    @Override
    public void atualizar() {
        InfoAbrigo info = sistema.abrigo().obterInformacoes();
        nome.setText(info.getNome());
        endereco.setText(info.getEndereco());
        cidade.setText(info.getCidade());
        telefone.setText(info.getTelefone());
        email.setText(info.getEmail());
        horario.setText(info.getHorarioFuncionamento());
        capacidade.setText(String.valueOf(info.getCapacidadeMaxima()));
        int ocupados = sistema.abrigo().ocupacaoAtual();
        ocupacao.setMaximum(Math.max(1, info.getCapacidadeMaxima()));
        ocupacao.setValue(ocupados);
        ocupacao.setString(ocupados + " de " + info.getCapacidadeMaxima() + " vagas ocupadas");
    }

    private void salvar() {
        if (Componentes.executar(this, () -> sistema.abrigo().atualizar(usuario, nome.getText(), endereco.getText(),
                cidade.getText(), telefone.getText(), email.getText(), horario.getText(), capacidade.getText()),
                "Informações do abrigo atualizadas.")) {
            atualizar();
        }
    }
}
