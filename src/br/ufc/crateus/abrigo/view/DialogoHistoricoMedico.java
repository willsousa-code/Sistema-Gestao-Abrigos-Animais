package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.saude.HistoricoMedico;
import br.ufc.crateus.abrigo.model.saude.RegistroMedico;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.ModeloTabela;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;

public final class DialogoHistoricoMedico extends JDialog {

    private static final long serialVersionUID = 1L;

    private DialogoHistoricoMedico(Window dono, HistoricoMedico historico) {
        super(dono, "Histórico médico - " + historico.getAnimal().getNome(), ModalityType.APPLICATION_MODAL);
        JPanel painel = new JPanel(new BorderLayout(0, 10));
        painel.setBackground(Tema.FUNDO);
        painel.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));

        Animal animal = historico.getAnimal();
        painel.add(Componentes.cabecalho("Histórico médico de " + animal.getNome(),
                animal.getEspecie() + " • " + animal.getRaca() + " • Estado atual: " + animal.getEstadoSaude()
                        + " • " + historico.getTotal() + " registro(s)"), BorderLayout.NORTH);

        ModeloTabela<RegistroMedico> modelo = new ModeloTabela<>(
                new String[]{"Data", "Tipo", "Descrição", "Veterinário", "Observações"},
                r -> new Object[]{DataUtil.formatar(r.getData()), r.getTipoRegistro(), r.getResumo(),
                        r.getVeterinario() == null ? "-" : r.getVeterinario().getNome(), r.getObservacoes()});
        modelo.setItens(historico.getRegistros());
        JTable tabela = Componentes.tabela(modelo);
        tabela.setAutoCreateRowSorter(false);
        tabela.getColumnModel().getColumn(0).setMinWidth(95);
        tabela.getColumnModel().getColumn(1).setMinWidth(110);
        PainelClinico.larguras(tabela, 95, 110, 520, 150, 200);
        painel.add(Componentes.rolagem(tabela), BorderLayout.CENTER);

        JComboBox<Object> filtro = Componentes.combo("Todos os registros", "Consulta", "Vacina", "Medicamento",
                "Tratamento", "Cirurgia");
        filtro.addActionListener(e -> {
            Object tipo = filtro.getSelectedItem();
            modelo.setItens(filtro.getSelectedIndex() == 0 ? historico.getRegistros()
                    : historico.getRegistros().stream().filter(r -> r.getTipoRegistro().equals(tipo)).toList());
        });
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        esquerda.setOpaque(false);
        esquerda.add(Componentes.texto("Filtrar:"));
        esquerda.add(filtro);
        rodape.add(esquerda, BorderLayout.WEST);
        rodape.add(new Botao("Fechar", Tema.TEXTO_SUAVE, true).aoClicar(e -> dispose()), BorderLayout.EAST);
        painel.add(rodape, BorderLayout.SOUTH);

        setContentPane(painel);
        setSize(new Dimension(1120, 540));
        setLocationRelativeTo(dono);
    }

    public static void exibir(Component pai, Sistema sistema, Usuario usuario, Animal animal) {
        Componentes.executarComResultado(pai, () -> sistema.saude().obterHistorico(usuario, animal.getId()), historico -> {
            Window dono = pai instanceof Window w ? w : SwingUtilities.getWindowAncestor(pai);
            new DialogoHistoricoMedico(dono, historico).setVisible(true);
        });
    }
}
