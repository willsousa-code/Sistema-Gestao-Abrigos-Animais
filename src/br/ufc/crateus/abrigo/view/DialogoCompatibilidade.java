package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.adocao.ResultadoCompatibilidade;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.ModeloTabela;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Window;
import java.util.List;


public final class DialogoCompatibilidade extends JDialog {

    private static final long serialVersionUID = 1L;

    private DialogoCompatibilidade(Window dono, Sistema sistema, Usuario usuario, Animal animal,
                                   List<ResultadoCompatibilidade> ranking) {
        super(dono, "Sugestão de adotantes - " + animal.getNome(), ModalityType.APPLICATION_MODAL);
        JPanel painel = new JPanel(new BorderLayout(0, 10));
        painel.setBackground(Tema.FUNDO);
        painel.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));
        painel.add(Componentes.cabecalho("Candidatos mais compatíveis com " + animal.getNome(),
                animal.getEspecie() + " • " + animal.getPorte() + " • " + animal.getIdadeFormatada() + " • "
                        + animal.getTemperamento() + "   |   Algoritmo: " + sistema.compatibilidade().getEstrategia().getNome()),
                BorderLayout.NORTH);

        ModeloTabela<ResultadoCompatibilidade> modelo = new ModeloTabela<>(
                new String[]{"Posição", "Candidato", "Compatibilidade", "Nível", "Perfil"},
                r -> new Object[]{ranking.indexOf(r) + 1 + "º", r.getCandidato().getNome(), r.getPontuacao() + "%",
                        r.getClassificacao(), r.getCandidato().getResumoPreferencias()});
        modelo.setItens(ranking);
        JTable tabela = Componentes.tabela(modelo);
        tabela.setAutoCreateRowSorter(false);
        tabela.getColumnModel().getColumn(0).setMaxWidth(70);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(380);

        JLabel explicacao = Componentes.texto("Selecione um candidato para ver a explicação da pontuação.");
        JPanel cartao = Componentes.cartao(new BorderLayout());
        cartao.add(explicacao);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            ResultadoCompatibilidade r = modelo.getItem(tabela.getSelectedRow());
            if (r != null) {
                explicacao.setText("<html><b>" + r.getCandidato().getNome() + " - " + r.getPontuacao() + "% ("
                        + r.getClassificacao() + ")</b><br>• " + String.join("<br>• ", r.getJustificativas()) + "</html>");
            }
        });
        JPanel centro = new JPanel(new BorderLayout(0, 10));
        centro.setOpaque(false);
        centro.add(Componentes.rolagem(tabela), BorderLayout.CENTER);
        centro.add(cartao, BorderLayout.SOUTH);
        painel.add(centro, BorderLayout.CENTER);

        Botao registrar = new Botao("Registrar solicitação para o candidato", Tema.PRIMARIA).aoClicar(e -> {
            ResultadoCompatibilidade r = modelo.getItem(tabela.getSelectedRow());
            if (r == null) {
                Componentes.mostrarErro(this, "Selecione um candidato.");
                return;
            }
            String motivo = Componentes.perguntar(this, "Observação / motivo da solicitação:", "Nova solicitação");
            if (motivo != null) {
                Componentes.executar(this, () -> sistema.adocoes().solicitar(usuario, animal.getId(),
                        r.getCandidato().getId(), motivo), "Solicitação registrada. Aprove-a em Aprovar adoções.");
            }
        });
        registrar.setEnabled(animal.isDisponivelParaAdocao());
        painel.add(Componentes.linhaBotoes(registrar,
                new Botao("Fechar", Tema.TEXTO_SUAVE, true).aoClicar(e -> dispose())), BorderLayout.SOUTH);
        setContentPane(painel);
        setSize(1000, 560);
        setLocationRelativeTo(dono);
    }

    public static void exibir(Component pai, Sistema sistema, Usuario usuario, Animal animal) {
        Componentes.executarComResultado(pai, () -> sistema.compatibilidade().sugerirAdotantes(usuario, animal.getId(), 10),
                ranking -> {
                    Window dono = pai instanceof Window w ? w : SwingUtilities.getWindowAncestor(pai);
                    new DialogoCompatibilidade(dono, sistema, usuario, animal, ranking).setVisible(true);
                });
    }
}
