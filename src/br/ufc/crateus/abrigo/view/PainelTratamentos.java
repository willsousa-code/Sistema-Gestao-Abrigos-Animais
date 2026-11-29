package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.saude.Medicamento;
import br.ufc.crateus.abrigo.model.saude.Tratamento;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.ModeloTabela;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.JPanel;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.GridLayout;


public class PainelTratamentos extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Usuario usuario;
    private final ModeloTabela<Tratamento> tratamentos = new ModeloTabela<>(
            new String[]{"Animal", "Tratamento", "Diagnóstico", "Início", "Previsão", "Gravidade", "Veterinário"},
            t -> new Object[]{t.getAnimal().getNome(), t.getDescricao(), t.getDiagnostico(),
                    DataUtil.formatar(t.getDataInicio()), DataUtil.formatar(t.getPrevisaoTermino()),
                    t.isCritico() ? "Crítico" : "Comum", t.getVeterinario().getNome()});
    private final ModeloTabela<Medicamento> medicamentos = new ModeloTabela<>(
            new String[]{"Animal", "Medicamento", "Dosagem", "Frequência", "Via", "Início", "Término"},
            m -> new Object[]{m.getAnimal().getNome(), m.getNome(), m.getDosagem(), m.getFrequencia(),
                    m.getViaAdministracao(), DataUtil.formatar(m.getDataInicio()),
                    m.getDataFim() == null ? "Contínuo" : DataUtil.formatar(m.getDataFim())});
    private final JTable tabelaTratamentos = Componentes.tabela(tratamentos);
    private final JTable tabelaMedicamentos = Componentes.tabela(medicamentos);

    public PainelTratamentos(Sistema sistema, Usuario usuario) {
        super(new BorderLayout(0, 12));
        this.sistema = sistema;
        this.usuario = usuario;
        setOpaque(false);
        add(Componentes.cabecalho("Tratamentos e medicamentos",
                "Tratamentos críticos deixam o animal indisponível para adoção até serem concluídos."), BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridLayout(2, 1, 0, 14));
        centro.setOpaque(false);
        centro.add(secao("Tratamentos em andamento", tabelaTratamentos,
                new Botao("Novo tratamento", Tema.PRIMARIA).aoClicar(e -> {
                    if (AcoesSaude.registrarTratamento(this, sistema, usuario, null)) {
                        atualizar();
                    }
                }),
                new Botao("Concluir tratamento", Tema.SUCESSO, true).aoClicar(e -> concluir()),
                new Botao("Registrar cirurgia", Tema.PRIMARIA_ESCURA, true).aoClicar(e -> {
                    Tratamento t = tratamentos.getItem(Componentes.linhaSelecionada(tabelaTratamentos));
                    if (AcoesSaude.registrarCirurgia(this, sistema, usuario, t == null ? null : t.getAnimal())) {
                        atualizar();
                    }
                })));
        centro.add(secao("Medicamentos em uso", tabelaMedicamentos,
                new Botao("Prescrever medicamento", Tema.PRIMARIA).aoClicar(e -> {
                    Tratamento t = tratamentos.getItem(Componentes.linhaSelecionada(tabelaTratamentos));
                    if (AcoesSaude.prescreverMedicamento(this, sistema, usuario, t == null ? null : t.getAnimal())) {
                        atualizar();
                    }
                }),
                new Botao("Encerrar prescrição", Tema.ERRO, true).aoClicar(e -> encerrar())));
        add(centro, BorderLayout.CENTER);
    }

    private static JPanel secao(String titulo, JTable tabela, Botao... botoes) {
        JPanel painel = new JPanel(new BorderLayout(0, 6));
        painel.setOpaque(false);
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(Componentes.subtitulo(titulo), BorderLayout.WEST);
        topo.add(Componentes.linhaBotoes(botoes), BorderLayout.EAST);
        painel.add(topo, BorderLayout.NORTH);
        painel.add(Componentes.rolagem(tabela), BorderLayout.CENTER);
        return painel;
    }

    @Override
    public void atualizar() {
        Componentes.executarComResultado(this, () -> sistema.saude().listarTratamentosAtivos(usuario), tratamentos::setItens);
        Componentes.executarComResultado(this, () -> sistema.medicamentos().listarEmUso(usuario), medicamentos::setItens);
    }

    private void concluir() {
        Tratamento t = tratamentos.getItem(Componentes.linhaSelecionada(tabelaTratamentos));
        if (t == null) {
            Componentes.mostrarErro(this, "Selecione um tratamento.");
            return;
        }
        if (AcoesSaude.concluirTratamento(this, sistema, usuario, t)) {
            atualizar();
        }
    }

    private void encerrar() {
        Medicamento m = medicamentos.getItem(Componentes.linhaSelecionada(tabelaMedicamentos));
        if (m == null) {
            Componentes.mostrarErro(this, "Selecione um medicamento.");
            return;
        }
        if (Componentes.confirmar(this, "Encerrar a prescrição de " + m.getNome() + " para " + m.getAnimal().getNome() + "?")) {
            Componentes.executar(this, () -> sistema.medicamentos().encerrar(usuario, m.getId()), "Prescrição encerrada.");
            atualizar();
        }
    }
}
