package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.saude.Vacina;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.Constantes;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.ModeloTabela;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import java.awt.BorderLayout;


public class PainelVacinacao extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Usuario usuario;
    private final JCheckBox somenteAVencer = new JCheckBox("Somente reforços próximos (" + Constantes.DIAS_ALERTA_VACINA
            + " dias) ou vencidos");
    private final ModeloTabela<Vacina> modelo = new ModeloTabela<>(
            new String[]{"Animal", "Vacina", "Aplicação", "Próxima dose", "Situação", "Lote", "Veterinário"},
            v -> new Object[]{v.getAnimal().getNome(), v.getNome(), DataUtil.formatar(v.getDataAplicacao()),
                    DataUtil.formatar(v.getDataProximaDose()), situacao(v), v.getLote(), v.getVeterinario().getNome()});
    private final JTable tabela = Componentes.tabela(modelo);

    public PainelVacinacao(Sistema sistema, Usuario usuario) {
        super(new BorderLayout(0, 12));
        this.sistema = sistema;
        this.usuario = usuario;
        setOpaque(false);
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(Componentes.cabecalho("Vacinação", "Registre aplicações e acompanhe as datas de reforço."),
                BorderLayout.WEST);
        somenteAVencer.setOpaque(false);
        somenteAVencer.addActionListener(e -> atualizar());
        topo.add(somenteAVencer, BorderLayout.EAST);
        add(topo, BorderLayout.NORTH);
        add(Componentes.rolagem(tabela), BorderLayout.CENTER);
        add(Componentes.linhaBotoes(
                new Botao("Registrar vacinação", Tema.PRIMARIA).aoClicar(e -> {
                    if (AcoesSaude.registrarVacina(this, sistema, usuario, null)) {
                        atualizar();
                    }
                }),
                new Botao("Aplicar reforço do selecionado", Tema.SECUNDARIA, true).aoClicar(e -> reforco())),
                BorderLayout.SOUTH);
    }

    private static String situacao(Vacina v) {
        if (v.getDataProximaDose() == null) {
            return "Dose única";
        }
        if (v.isVencida()) {
            return "Vencida";
        }
        if (v.isProximaDoVencimento(Constantes.DIAS_ALERTA_VACINA)) {
            return "Pendente (" + DataUtil.diasAte(v.getDataProximaDose()) + " dias)";
        }
        return "Em dia";
    }

    @Override
    public void atualizar() {
        if (somenteAVencer.isSelected()) {
            modelo.setItens(sistema.vacinas().listarProximasDoVencimento(Constantes.DIAS_ALERTA_VACINA));
        } else {
            Componentes.executarComResultado(this, () -> sistema.vacinas().listarTodas(usuario), modelo::setItens);
        }
    }

    private void reforco() {
        Vacina v = modelo.getItem(Componentes.linhaSelecionada(tabela));
        if (v == null) {
            Componentes.mostrarErro(this, "Selecione uma vacina.");
            return;
        }
        if (AcoesSaude.registrarVacina(this, sistema, usuario, v.getAnimal())) {
            atualizar();
        }
    }
}
