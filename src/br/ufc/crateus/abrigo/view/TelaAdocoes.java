package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.adocao.Adocao;
import br.ufc.crateus.abrigo.model.adocao.Candidato;
import br.ufc.crateus.abrigo.model.adocao.ResultadoCompatibilidade;
import br.ufc.crateus.abrigo.model.adocao.SolicitacaoAdocao;
import br.ufc.crateus.abrigo.model.adocao.StatusSolicitacao;
import br.ufc.crateus.abrigo.model.adocao.TipoMoradia;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.animal.Especie;
import br.ufc.crateus.abrigo.model.animal.Porte;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.DadosCandidato;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.Formulario;
import br.ufc.crateus.abrigo.view.componentes.ModeloTabela;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;


public class TelaAdocoes extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Usuario usuario;

    private final JComboBox<Object> filtroStatus = Componentes.combo("Todas", (Object[]) StatusSolicitacao.values());
    private final ModeloTabela<SolicitacaoAdocao> solicitacoes = new ModeloTabela<>(
            new String[]{"Nº", "Data", "Animal", "Candidato", "Compatibilidade", "Status", "Avaliador", "Justificativa"},
            s -> new Object[]{s.getId(), DataUtil.formatar(s.getDataSolicitacao()), s.getAnimal().getNome(),
                    s.getCandidato().getNome(), s.getPontuacaoCompatibilidade() + "%", s.getStatus(),
                    s.getAvaliador() == null ? "-" : s.getAvaliador().getNome(), s.getJustificativa()});
    private final JTable tabelaSolicitacoes = Componentes.tabela(solicitacoes);

    private final ModeloTabela<Candidato> candidatos = new ModeloTabela<>(
            new String[]{"ID", "Nome", "Telefone", "Cidade", "Moradia", "Preferências", "Origem"},
            c -> new Object[]{c.getId(), c.getNome(), c.getTelefone(), c.getCidade(), c.getTipoMoradia(),
                    (c.getEspeciePreferida() == null ? "Qualquer espécie" : c.getEspeciePreferida().getDescricao())
                            + " / " + (c.getPortePreferido() == null ? "qualquer porte" : c.getPortePreferido()),
                    c.getUsuarioVinculado() == null ? "Externo" : "Voluntário"});
    private final JTable tabelaCandidatos = Componentes.tabela(candidatos);

    private final ModeloTabela<Adocao> adocoes = new ModeloTabela<>(
            new String[]{"Nº", "Data", "Animal", "Adotante", "Aprovado por", "Situação", "Devolução"},
            a -> new Object[]{a.getId(), DataUtil.formatar(a.getDataAdocao()), a.getAnimal().getNome(),
                    a.getAdotante().getNome(), a.getAprovadoPor() == null ? "-" : a.getAprovadoPor().getNome(),
                    a.getSituacao(), a.isDevolvida() ? DataUtil.formatar(a.getDataDevolucao()) + " - "
                    + a.getMotivoDevolucao() : "-"});
    private final JTable tabelaAdocoes = Componentes.tabela(adocoes);

    public TelaAdocoes(Sistema sistema, Usuario usuario) {
        super(new BorderLayout(0, 10));
        this.sistema = sistema;
        this.usuario = usuario;
        setOpaque(false);
        add(Componentes.cabecalho("Adoções", "Somente administradores podem aprovar ou rejeitar solicitações."),
                BorderLayout.NORTH);
        filtroStatus.setSelectedItem(StatusSolicitacao.PENDENTE);
        filtroStatus.addActionListener(e -> atualizar());

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Solicitações", criarAbaSolicitacoes());
        abas.addTab("Candidatos", criarAbaCandidatos());
        abas.addTab("Histórico de adoções", criarAbaHistorico());
        abas.addChangeListener(e -> atualizar());
        add(abas, BorderLayout.CENTER);
    }

    private JPanel aba() {
        JPanel painel = new JPanel(new BorderLayout(0, 10));
        painel.setOpaque(false);
        painel.setBorder(BorderFactory.createEmptyBorder(10, 4, 4, 4));
        return painel;
    }

    private JPanel criarAbaSolicitacoes() {
        JPanel painel = aba();
        painel.add(Componentes.linhaBotoes(Componentes.texto("Status:"), filtroStatus), BorderLayout.NORTH);
        tabelaSolicitacoes.getColumnModel().getColumn(0).setMaxWidth(45);
        PainelClinico.larguras(tabelaSolicitacoes, 40, 95, 100, 150, 120, 100, 120, 300);
        Componentes.duploClique(tabelaSolicitacoes, this::detalharSolicitacao);
        painel.add(Componentes.rolagem(tabelaSolicitacoes), BorderLayout.CENTER);
        painel.add(Componentes.linhaBotoes(
                new Botao("Aprovar adoção", Tema.SUCESSO).aoClicar(e -> aprovar()),
                new Botao("Rejeitar", Tema.ERRO).aoClicar(e -> rejeitar()),
                new Botao("Ver detalhes e compatibilidade", Tema.SECUNDARIA, true).aoClicar(e -> detalharSolicitacao()),
                new Botao("Ranking de candidatos do animal", Tema.PRIMARIA_ESCURA, true).aoClicar(e -> {
                    SolicitacaoAdocao s = solicitacaoSelecionada();
                    if (s != null) {
                        DialogoCompatibilidade.exibir(this, sistema, usuario, s.getAnimal());
                        atualizar();
                    }
                })), BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarAbaCandidatos() {
        JPanel painel = aba();
        tabelaCandidatos.getColumnModel().getColumn(0).setMaxWidth(45);
        painel.add(Componentes.rolagem(tabelaCandidatos), BorderLayout.CENTER);
        painel.add(Componentes.linhaBotoes(
                new Botao("Cadastrar candidato", Tema.PRIMARIA).aoClicar(e -> cadastrarCandidato()),
                new Botao("Registrar solicitação", Tema.SECUNDARIA).aoClicar(e -> solicitarParaCandidato()),
                new Botao("Animais mais compatíveis", Tema.PRIMARIA_ESCURA, true).aoClicar(e -> animaisCompativeis())),
                BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarAbaHistorico() {
        JPanel painel = aba();
        painel.add(Componentes.textoSuave("O histórico é preservado: devoluções são registradas sem apagar a adoção."),
                BorderLayout.NORTH);
        tabelaAdocoes.getColumnModel().getColumn(0).setMaxWidth(45);
        tabelaAdocoes.getColumnModel().getColumn(6).setPreferredWidth(280);
        painel.add(Componentes.rolagem(tabelaAdocoes), BorderLayout.CENTER);
        painel.add(Componentes.linhaBotoes(
                new Botao("Registrar devolução", Tema.ERRO, true).aoClicar(e -> registrarDevolucao())), BorderLayout.SOUTH);
        return painel;
    }

    @Override
    public void atualizar() {
        Componentes.executarComResultado(this, () -> sistema.adocoes().listarSolicitacoes(usuario,
                Componentes.selecionado(filtroStatus, StatusSolicitacao.class)), solicitacoes::setItens);
        Componentes.executarComResultado(this, () -> sistema.adocoes().listarCandidatos(usuario), candidatos::setItens);
        Componentes.executarComResultado(this, () -> sistema.adocoes().historicoAdocoes(usuario), adocoes::setItens);
    }

    
    private SolicitacaoAdocao solicitacaoSelecionada() {
        SolicitacaoAdocao s = solicitacoes.getItem(Componentes.linhaSelecionada(tabelaSolicitacoes));
        if (s == null) {
            Componentes.mostrarErro(this, "Selecione uma solicitação.");
        }
        return s;
    }

    private void aprovar() {
        SolicitacaoAdocao s = solicitacaoSelecionada();
        if (s == null) {
            return;
        }
        JTextArea justificativa = Componentes.areaTexto(3, 30);
        justificativa.setText("Entrevista e visita aprovadas.");
        new Formulario()
                .dica("Aprovar a adoção de <b>" + s.getAnimal().getNome() + "</b> por <b>" + s.getCandidato().getNome()
                        + "</b> (compatibilidade " + s.getPontuacaoCompatibilidade() + "%). As demais solicitações para "
                        + "este animal serão rejeitadas automaticamente.")
                .adicionar("Observação", justificativa)
                .exibir(this, "Aprovar adoção", () -> {
                    sistema.adocoes().aprovar(usuario, s.getId(), justificativa.getText());
                    Componentes.mostrarSucesso(this, "Adoção concluída! " + s.getAnimal().getNome() + " ganhou um lar.");
                });
        atualizar();
    }

    private void rejeitar() {
        SolicitacaoAdocao s = solicitacaoSelecionada();
        if (s == null) {
            return;
        }
        JTextArea justificativa = Componentes.areaTexto(3, 30);
        new Formulario()
                .dica("Rejeitar a solicitação de " + s.getCandidato().getNome() + " para " + s.getAnimal().getNome() + ".")
                .adicionar("Justificativa *", justificativa)
                .exibir(this, "Rejeitar solicitação", () -> {
                    sistema.adocoes().rejeitar(usuario, s.getId(), justificativa.getText());
                    Componentes.mostrarSucesso(this, "Solicitação rejeitada. O candidato foi notificado.");
                });
        atualizar();
    }

    private void detalharSolicitacao() {
        SolicitacaoAdocao s = solicitacaoSelecionada();
        if (s == null) {
            return;
        }
        ResultadoCompatibilidade r = sistema.compatibilidade().calcular(s.getCandidato(), s.getAnimal());
        Componentes.mostrarInfo(this, "Solicitação nº " + s.getId(),
                "Animal: " + s.getAnimal() + " - " + s.getAnimal().getStatusAdocao()
                        + "\nCandidato: " + s.getCandidato().getNome() + " (" + s.getCandidato().getTelefone() + ")"
                        + "\nPerfil: " + s.getCandidato().getResumoPreferencias()
                        + "\n\nMotivo: " + s.getMotivo()
                        + "\n\nCompatibilidade atual: " + r.getPontuacao() + "% (" + r.getClassificacao() + ")\n• "
                        + String.join("\n• ", r.getJustificativas()));
    }

   

    private Candidato candidatoSelecionado() {
        Candidato c = candidatos.getItem(Componentes.linhaSelecionada(tabelaCandidatos));
        if (c == null) {
            Componentes.mostrarErro(this, "Selecione um candidato.");
        }
        return c;
    }

    private void cadastrarCandidato() {
        JTextField nome = Componentes.campo(22);
        JTextField email = Componentes.campo(22);
        JTextField telefone = Componentes.campo(14);
        JTextField cidade = Componentes.campo("Crateús");
        JComboBox<Object> moradia = Componentes.combo(null, (Object[]) TipoMoradia.values());
        JComboBox<Object> especie = Componentes.combo("Indiferente", (Object[]) Especie.values());
        JComboBox<Object> porte = Componentes.combo("Indiferente", (Object[]) Porte.values());
        JCheckBox outros = new JCheckBox("Possui outros animais");
        JCheckBox criancas = new JCheckBox("Tem crianças em casa");
        JCheckBox experiencia = new JCheckBox("Tem experiência com animais");
        JCheckBox tratamento = new JCheckBox("Aceita animal em tratamento");
        new Formulario()
                .adicionar("Nome *", nome)
                .adicionar("E-mail", email)
                .adicionar("Telefone *", telefone)
                .adicionar("Cidade *", cidade)
                .adicionar("Moradia *", moradia)
                .adicionar("Espécie preferida", especie)
                .adicionar("Porte preferido", porte)
                .adicionar("", outros)
                .adicionar("", criancas)
                .adicionar("", experiencia)
                .adicionar("", tratamento)
                .exibir(this, "Cadastrar candidato à adoção", () -> {
                    sistema.adocoes().cadastrarCandidato(usuario, new DadosCandidato()
                            .setNome(nome.getText()).setEmail(email.getText()).setTelefone(telefone.getText())
                            .setCidade(cidade.getText()).setTipoMoradia(Componentes.selecionado(moradia, TipoMoradia.class))
                            .setEspeciePreferida(Componentes.selecionado(especie, Especie.class))
                            .setPortePreferido(Componentes.selecionado(porte, Porte.class))
                            .setPossuiOutrosAnimais(outros.isSelected()).setTemCriancas(criancas.isSelected())
                            .setExperiencia(experiencia.isSelected()).setAceitaAnimalEmTratamento(tratamento.isSelected()));
                    Componentes.mostrarSucesso(this, "Candidato cadastrado.");
                });
        atualizar();
    }

    private void solicitarParaCandidato() {
        Candidato c = candidatoSelecionado();
        if (c == null) {
            return;
        }
        JComboBox<Object> animal = Componentes.combo(null, sistema.animais().listarDisponiveis().toArray());
        JTextArea motivo = Componentes.areaTexto(3, 30);
        new Formulario()
                .dica("Registrar uma solicitação em nome de <b>" + c.getNome() + "</b>.")
                .adicionar("Animal *", animal)
                .adicionar("Motivo / observação *", motivo)
                .exibir(this, "Nova solicitação de adoção", () -> {
                    Animal escolhido = Componentes.selecionado(animal, Animal.class);
                    sistema.adocoes().solicitar(usuario, escolhido == null ? -1 : escolhido.getId(), c.getId(),
                            motivo.getText());
                    Componentes.mostrarSucesso(this, "Solicitação registrada.");
                });
        atualizar();
    }

    private void animaisCompativeis() {
        Candidato c = candidatoSelecionado();
        if (c == null) {
            return;
        }
        StringBuilder sb = new StringBuilder("Perfil: " + c.getResumoPreferencias() + "\n\n");
        for (ResultadoCompatibilidade r : sistema.compatibilidade().sugerirAnimais(c, 6)) {
            sb.append(String.format("%3d%%  %-6s  %s (%s, %s)%n", r.getPontuacao(), r.getClassificacao(),
                    r.getAnimal().getNome(), r.getAnimal().getEspecie(), r.getAnimal().getPorte()));
        }
        Componentes.mostrarInfo(this, "Animais mais compatíveis com " + c.getNome(), sb.toString());
    }

    private void registrarDevolucao() {
        Adocao a = adocoes.getItem(Componentes.linhaSelecionada(tabelaAdocoes));
        if (a == null) {
            Componentes.mostrarErro(this, "Selecione uma adoção.");
            return;
        }
        JTextArea motivo = Componentes.areaTexto(3, 30);
        new Formulario()
                .dica("Registrar a devolução de <b>" + a.getAnimal().getNome() + "</b> (adotado por "
                        + a.getAdotante().getNome() + " em " + DataUtil.formatar(a.getDataAdocao()) + ").")
                .adicionar("Motivo *", motivo)
                .exibir(this, "Registrar devolução", () -> {
                    sistema.adocoes().registrarDevolucao(usuario, a.getId(), motivo.getText());
                    Componentes.mostrarSucesso(this, "Devolução registrada. " + a.getAnimal().getNome()
                            + " voltou ao abrigo (" + a.getAnimal().getStatusAdocao() + ").");
                });
        atualizar();
    }
}
