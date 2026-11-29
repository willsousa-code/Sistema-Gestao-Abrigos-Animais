package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.animal.Especie;
import br.ufc.crateus.abrigo.model.animal.EstadoSaude;
import br.ufc.crateus.abrigo.model.animal.Porte;
import br.ufc.crateus.abrigo.model.animal.StatusAdocao;
import br.ufc.crateus.abrigo.model.animal.Temperamento;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.model.usuario.Voluntario;
import br.ufc.crateus.abrigo.service.DadosAnimal;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.Formulario;
import br.ufc.crateus.abrigo.view.componentes.ModeloTabela;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class PainelGestaoAnimais extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Usuario usuario;
    private final JTextField nome = Componentes.campo(10);
    private final JTextField raca = Componentes.campo(8);
    private final JComboBox<Object> especie = Componentes.combo("Espécie", (Object[]) Especie.values());
    private final JComboBox<Object> porte = Componentes.combo("Porte", (Object[]) Porte.values());
    private final JComboBox<Object> saude = Componentes.combo("Saúde", (Object[]) EstadoSaude.values());
    private final JComboBox<Object> status = Componentes.combo("Status", (Object[]) StatusAdocao.values());
    private final JLabel resumo = Componentes.textoSuave("");
    private final ModeloTabela<Animal> modelo = new ModeloTabela<>(
            new String[]{"ID", "Nome", "Espécie", "Raça", "Idade", "Porte", "Saúde", "Resgate", "Status", "Responsável"},
            a -> new Object[]{a.getId(), a.getNome(), a.getEspecie(), a.getRaca(), a.getIdadeFormatada(), a.getPorte(),
                    a.getEstadoSaude(), DataUtil.formatar(a.getDataResgate()), a.getStatusAdocao(),
                    a.getVoluntarioResponsavel() == null ? "-" : a.getVoluntarioResponsavel().getNome()});
    private final JTable tabela = Componentes.tabela(modelo);

    public PainelGestaoAnimais(Sistema sistema, Usuario usuario) {
        super(new BorderLayout(0, 12));
        this.sistema = sistema;
        this.usuario = usuario;
        setOpaque(false);

        JPanel topo = new JPanel(new BorderLayout(0, 8));
        topo.setOpaque(false);
        topo.add(Componentes.cabecalho("Gerenciar animais", "Cadastro e manutenção de todos os animais do abrigo."),
                BorderLayout.NORTH);
        JPanel filtros = Componentes.cartao(new FlowLayout(FlowLayout.LEFT, 8, 2));
        filtros.setBorder(Componentes.bordaCartao(8));
        filtros.add(Componentes.texto("Nome:"));
        filtros.add(nome);
        filtros.add(Componentes.texto("Raça:"));
        filtros.add(raca);
        for (JComboBox<Object> combo : List.of(especie, porte, saude, status)) {
            filtros.add(combo);
            combo.addActionListener(e -> atualizar());
        }
        filtros.add(new Botao("Filtrar", Tema.SECUNDARIA).aoClicar(e -> atualizar()));
        filtros.add(new Botao("Limpar", Tema.TEXTO_SUAVE, true).aoClicar(e -> limpar()));
        nome.addActionListener(e -> atualizar());
        raca.addActionListener(e -> atualizar());
        topo.add(filtros, BorderLayout.CENTER);
        add(topo, BorderLayout.NORTH);

        tabela.getColumnModel().getColumn(0).setMaxWidth(45);
        PainelClinico.larguras(tabela, 40, 100, 70, 130, 110, 80, 140, 95, 110, 130);
        Componentes.duploClique(tabela, this::detalhes);
        JPanel centro = new JPanel(new BorderLayout(0, 4));
        centro.setOpaque(false);
        centro.add(Componentes.rolagem(tabela), BorderLayout.CENTER);
        centro.add(resumo, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        JPanel acoes = new JPanel(new GridLayout(2, 4, 8, 8));
        acoes.setOpaque(false);
        acoes.add(new Botao("Cadastrar animal", Tema.PRIMARIA).aoClicar(e -> cadastrar()));
        acoes.add(new Botao("Editar", Tema.SECUNDARIA).aoClicar(e -> editar()));
        acoes.add(new Botao("Alterar status", Tema.SECUNDARIA).aoClicar(e -> alterarStatus()));
        acoes.add(new Botao("Remover", Tema.ERRO).aoClicar(e -> remover()));
        acoes.add(new Botao("Detalhes", Tema.SECUNDARIA, true).aoClicar(e -> detalhes()));
        acoes.add(new Botao("Definir responsável", Tema.PRIMARIA_ESCURA, true).aoClicar(e -> definirResponsavel()));
        acoes.add(new Botao("Sugerir adotantes", Tema.PRIMARIA_ESCURA, true).aoClicar(e -> {
            Animal a = selecionado();
            if (a != null) {
                DialogoCompatibilidade.exibir(this, sistema, usuario, a);
                atualizar();
            }
        }));
        acoes.add(new Botao("Histórico médico", Tema.PRIMARIA_ESCURA, true).aoClicar(e -> {
            Animal a = selecionado();
            if (a != null) {
                DialogoHistoricoMedico.exibir(this, sistema, usuario, a);
            }
        }));
        add(acoes, BorderLayout.SOUTH);
    }

    @Override
    public void atualizar() {
        List<Animal> animais = sistema.animais().pesquisar(nome.getText(), Componentes.selecionado(especie, Especie.class),
                raca.getText(), Componentes.selecionado(porte, Porte.class),
                Componentes.selecionado(saude, EstadoSaude.class), Componentes.selecionado(status, StatusAdocao.class),
                false);
        modelo.setItens(animais);
        resumo.setText(animais.size() + " animal(is) • ocupação do abrigo: " + sistema.abrigo().ocupacaoAtual() + "/"
                + sistema.abrigo().obterInformacoes().getCapacidadeMaxima());
    }

    private void limpar() {
        nome.setText("");
        raca.setText("");
        for (JComboBox<Object> combo : List.of(especie, porte, saude, status)) {
            combo.setSelectedIndex(0);
        }
        atualizar();
    }

    private Animal selecionado() {
        Animal a = modelo.getItem(Componentes.linhaSelecionada(tabela));
        if (a == null) {
            Componentes.mostrarErro(this, "Selecione um animal na lista.");
        }
        return a;
    }

    private void detalhes() {
        Animal a = selecionado();
        if (a != null) {
            TelaDetalhesAnimal.exibir(this, sistema, usuario, a, null);
        }
    }

    
    private void formulario(Animal existente) {
        boolean edicao = existente != null;
        JTextField campoNome = Componentes.campo(edicao ? existente.getNome() : "");
        JComboBox<Object> campoEspecie = Componentes.combo(null, (Object[]) Especie.values());
        JTextField campoRaca = Componentes.campo(edicao ? existente.getRaca() : "SRD");
        JTextField campoIdade = Componentes.campo(edicao ? String.valueOf(existente.getIdadeAnos()) : "");
        JComboBox<Object> campoPorte = Componentes.combo(null, (Object[]) Porte.values());
        JComboBox<Object> campoTemperamento = Componentes.combo(null, (Object[]) Temperamento.values());
        JComboBox<Object> campoSexo = Componentes.combo(null, "Macho", "Fêmea", "Não informado");
        JCheckBox campoCastrado = new JCheckBox("Castrado(a)");
        JTextField campoResgate = Componentes.campo(DataUtil.formatar(edicao ? existente.getDataResgate() : LocalDate.now()));
        JTextField campoLocal = Componentes.campo(edicao ? existente.getLocalResgate() : "Crateús - CE");
        JComboBox<Object> campoSaude = Componentes.combo(null, (Object[]) EstadoSaude.values());
        JTextField campoDescricaoSaude = Componentes.campo(edicao ? existente.getDescricaoSaude() : "");
        JTextArea campoObservacoes = Componentes.areaTexto(3, 30);
        if (edicao) {
            campoEspecie.setSelectedItem(existente.getEspecie());
            campoPorte.setSelectedItem(existente.getPorte());
            campoTemperamento.setSelectedItem(existente.getTemperamento());
            campoSexo.setSelectedItem(existente.getSexo());
            campoCastrado.setSelected(existente.isCastrado());
            campoSaude.setSelectedItem(existente.getEstadoSaude());
            campoObservacoes.setText(existente.getObservacoes());
            campoSaude.setEnabled(false);
            campoDescricaoSaude.setEnabled(false);
        }
        Formulario formulario = new Formulario()
                .adicionar("Nome *", campoNome)
                .adicionar("Espécie *", campoEspecie)
                .adicionar("Raça *", campoRaca)
                .adicionar("Idade (anos) *", campoIdade)
                .adicionar("Porte *", campoPorte)
                .adicionar("Temperamento", campoTemperamento)
                .adicionar("Sexo", campoSexo)
                .adicionar("", campoCastrado)
                .adicionar("Data de resgate *", campoResgate)
                .adicionar("Local do resgate", campoLocal)
                .adicionar("Estado de saúde (triagem) *", campoSaude)
                .adicionar("Situação clínica", campoDescricaoSaude)
                .adicionar("Observações", campoObservacoes);
        if (edicao) {
            formulario.dica("Informações médicas só podem ser alteradas por veterinários.");
        } else {
            formulario.dica("Animais em <b>tratamento crítico</b> entram como indisponíveis para adoção.");
        }
        formulario.exibir(this, edicao ? "Editar " + existente.getNome() : "Cadastrar animal resgatado", () -> {
            DadosAnimal dados = new DadosAnimal()
                    .setNome(campoNome.getText())
                    .setEspecie(Componentes.selecionado(campoEspecie, Especie.class))
                    .setRaca(campoRaca.getText())
                    .setIdade(campoIdade.getText())
                    .setPorte(Componentes.selecionado(campoPorte, Porte.class))
                    .setTemperamento(Componentes.selecionado(campoTemperamento, Temperamento.class))
                    .setSexo(String.valueOf(campoSexo.getSelectedItem()))
                    .setCastrado(campoCastrado.isSelected())
                    .setDataResgate(DataUtil.converterData(campoResgate.getText(), "Data de resgate"))
                    .setLocalResgate(campoLocal.getText())
                    .setEstadoSaude(Componentes.selecionado(campoSaude, EstadoSaude.class))
                    .setDescricaoSaude(campoDescricaoSaude.getText())
                    .setObservacoes(campoObservacoes.getText());
            if (edicao) {
                sistema.animais().editar(usuario, existente.getId(), dados);
                Componentes.mostrarSucesso(this, "Dados de " + existente.getNome() + " atualizados.");
            } else {
                Animal novo = sistema.animais().cadastrar(usuario, dados);
                Componentes.mostrarSucesso(this, novo.getNome() + " cadastrado(a) com o ID #" + novo.getId()
                        + " (status: " + novo.getStatusAdocao() + ").\nTodos os usuários foram notificados.");
            }
        });
        atualizar();
    }

    private void cadastrar() {
        formulario(null);
    }

    private void editar() {
        Animal a = selecionado();
        if (a != null) {
            formulario(a);
        }
    }

    private void alterarStatus() {
        Animal a = selecionado();
        if (a == null) {
            return;
        }
        StatusAdocao[] opcoes = {StatusAdocao.DISPONIVEL, StatusAdocao.INDISPONIVEL};
        StatusAdocao novo = (StatusAdocao) JOptionPane.showInputDialog(this,
                "Status atual de " + a.getNome() + ": " + a.getStatusAdocao() + "\nNovo status:", "Alterar status",
                JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[0]);
        if (novo != null) {
            Componentes.executar(this, () -> sistema.animais().alterarStatus(usuario, a.getId(), novo),
                    "Status de " + a.getNome() + " alterado para: " + a.getStatusAdocao());
            atualizar();
        }
    }

    private void remover() {
        Animal a = selecionado();
        if (a != null && Componentes.confirmar(this, "Remover definitivamente o registro de " + a.getNome() + "?")) {
            Componentes.executar(this, () -> sistema.animais().remover(usuario, a.getId()), "Registro removido.");
            atualizar();
        }
    }

    private void definirResponsavel() {
        Animal a = selecionado();
        if (a == null) {
            return;
        }
        List<Object> opcoes = new ArrayList<>();
        opcoes.add("Nenhum (remover responsável)");
        sistema.usuarios().listarVoluntarios().stream().filter(Usuario::isAtivo).forEach(opcoes::add);
        Object escolha = JOptionPane.showInputDialog(this, "Voluntário responsável por " + a.getNome() + ":",
                "Definir responsável", JOptionPane.QUESTION_MESSAGE, null, opcoes.toArray(),
                a.getVoluntarioResponsavel() == null ? opcoes.get(0) : a.getVoluntarioResponsavel());
        if (escolha != null) {
            Voluntario voluntario = escolha instanceof Voluntario v ? v : null;
            Componentes.executar(this, () -> sistema.animais().definirResponsavel(usuario, a.getId(), voluntario),
                    "Responsável atualizado.");
            atualizar();
        }
    }
}
