package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.animal.StatusAdocao;
import br.ufc.crateus.abrigo.model.atividade.Atividade;
import br.ufc.crateus.abrigo.model.atividade.EventoBeneficente;
import br.ufc.crateus.abrigo.model.atividade.Inscricao;
import br.ufc.crateus.abrigo.model.atividade.StatusAtividade;
import br.ufc.crateus.abrigo.model.atividade.TipoAtividade;
import br.ufc.crateus.abrigo.model.usuario.Permissao;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.model.usuario.Voluntario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.util.Validador;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.Formulario;
import br.ufc.crateus.abrigo.view.componentes.ModeloTabela;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class TelaEventos extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Usuario usuario;
    private final boolean gestor;
    private final ListaAtividades eventos;
    private final ListaAtividades apoio;

    public TelaEventos(Sistema sistema, Usuario usuario) {
        super(new BorderLayout(0, 10));
        this.sistema = sistema;
        this.usuario = usuario;
        this.gestor = usuario.possuiPermissao(Permissao.GERENCIAR_EVENTOS);
        setOpaque(false);
        add(Componentes.cabecalho(gestor ? "Gerenciar eventos e atividades" : "Eventos do abrigo",
                gestor ? "Cadastre eventos, acompanhe inscrições, registre presença e conclua as ações."
                        : "Selecione um evento para ver os detalhes e clique em PARTICIPAR."), BorderLayout.NORTH);

        eventos = new ListaAtividades(() -> new ArrayList<>(sistema.eventos().listarTodos()), true);
        apoio = new ListaAtividades(() -> new ArrayList<>(sistema.atividades().listarApoio()), false);
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Eventos e campanhas", eventos);
        abas.addTab("Atividades de apoio", apoio);
        abas.addChangeListener(e -> atualizar());
        add(abas, BorderLayout.CENTER);
    }

    @Override
    public void atualizar() {
        eventos.atualizar();
        apoio.atualizar();
    }

    
    private class ListaAtividades extends JPanel {

        private static final long serialVersionUID = 1L;

        private final transient Supplier<List<Atividade>> fonte;
        private final boolean deEventos;
        private final JCheckBox mostrarEncerradas = new JCheckBox("Mostrar realizadas e canceladas");
        private final JLabel detalhes = Componentes.texto("Selecione uma atividade para ver os detalhes.");
        private final ModeloTabela<Atividade> modelo = new ModeloTabela<>(
                new String[]{"Nº", "Data", "Título", "Tipo", "Local", "Vagas", "Situação", "Minha inscrição"},
                a -> new Object[]{a.getId(), DataUtil.formatar(a.getDataHora()), a.getTitulo(), a.getTipo(),
                        a.getLocal(), a.getInscricoesAtivas().size() + "/" + a.getVagas(), a.getStatus(),
                        usuario instanceof Voluntario v && a.isInscrito(v) ? "Confirmada" : "-"});
        private final JTable tabela = Componentes.tabela(modelo);

        ListaAtividades(Supplier<List<Atividade>> fonte, boolean deEventos) {
            super(new BorderLayout(0, 10));
            this.fonte = fonte;
            this.deEventos = deEventos;
            setBorder(BorderFactory.createEmptyBorder(10, 4, 4, 4));
            setOpaque(false);
            mostrarEncerradas.setSelected(gestor);
            mostrarEncerradas.setOpaque(false);
            mostrarEncerradas.addActionListener(e -> atualizar());

            tabela.getColumnModel().getColumn(0).setMaxWidth(45);
            PainelClinico.larguras(tabela, 40, 130, 250, 170, 150, 60, 160, 120);
            tabela.getSelectionModel().addListSelectionListener(e -> mostrarDetalhes());
            JPanel cartaoDetalhes = Componentes.cartao(new BorderLayout());
            cartaoDetalhes.add(detalhes, BorderLayout.CENTER);
            cartaoDetalhes.setPreferredSize(new Dimension(100, 150));

            JPanel centro = new JPanel(new BorderLayout(0, 10));
            centro.setOpaque(false);
            centro.add(Componentes.rolagem(tabela), BorderLayout.CENTER);
            centro.add(cartaoDetalhes, BorderLayout.SOUTH);
            add(centro, BorderLayout.CENTER);

            JPanel rodape = new JPanel(new BorderLayout());
            rodape.setOpaque(false);
            JPanel botoes;
            if (gestor) {
                botoes = Componentes.linhaBotoes(
                        new Botao(deEventos ? "Novo evento" : "Nova atividade", Tema.PRIMARIA).aoClicar(e -> nova()),
                        new Botao("Participantes", Tema.SECUNDARIA).aoClicar(e -> participantes()),
                        new Botao("Marcar como realizada", Tema.SUCESSO, true).aoClicar(e -> realizar()),
                        new Botao("Encerrar/reabrir inscrições", Tema.ALERTA, true).aoClicar(e -> alternarInscricoes()),
                        new Botao("Cancelar", Tema.ERRO, true).aoClicar(e -> cancelar()));
                if (deEventos) {
                    botoes.add(new Botao("Editar", Tema.SECUNDARIA, true).aoClicar(e -> editar()));
                    botoes.add(new Botao("Arrecadação", Tema.INFO, true).aoClicar(e -> arrecadacao()));
                }
            } else {
                botoes = Componentes.linhaBotoes(
                        new Botao("PARTICIPAR", Tema.PRIMARIA).aoClicar(e -> participar()),
                        new Botao("Cancelar minha inscrição", Tema.ERRO, true).aoClicar(e -> cancelarInscricao()));
            }
            rodape.add(botoes, BorderLayout.CENTER);
            rodape.add(mostrarEncerradas, BorderLayout.EAST);
            add(rodape, BorderLayout.SOUTH);
        }

        void atualizar() {
            Atividade anterior = modelo.getItem(Componentes.linhaSelecionada(tabela));
            List<Atividade> lista = fonte.get();
            if (!mostrarEncerradas.isSelected()) {
                lista.removeIf(a -> a.getStatus() == StatusAtividade.REALIZADA
                        || a.getStatus() == StatusAtividade.CANCELADA || !a.isFuturo());
            }
            modelo.setItens(lista);
            if (anterior != null) {
                int indice = lista.indexOf(anterior);
                if (indice >= 0) {
                    int linha = tabela.convertRowIndexToView(indice);
                    tabela.setRowSelectionInterval(linha, linha);
                }
            }
            mostrarDetalhes();
        }

        private void mostrarDetalhes() {
            Atividade a = modelo.getItem(Componentes.linhaSelecionada(tabela));
            if (a == null) {
                detalhes.setText("Selecione uma atividade para ver os detalhes.");
                return;
            }
            detalhes.setText("<html><b style='font-size:13px'>" + a.getTitulo() + "</b>  <span style='color:#7A716A'>("
                    + a.getTipo() + ")</span><br>"
                    + "<b>Quando:</b> " + DataUtil.formatar(a.getDataHora()) + "   <b>Onde:</b> " + a.getLocal() + "<br>"
                    + "<b>Vagas:</b> " + a.getVagasRestantes() + " restante(s) de " + a.getVagas()
                    + "   <b>Situação:</b> " + a.getStatus() + "<br>"
                    + a.getDetalhesEspecificos() + "<br>"
                    + "<span style='color:#7A716A'>" + (a.getDescricao() == null ? "" : a.getDescricao())
                    + "</span></html>");
        }

        private Atividade selecionada() {
            Atividade a = modelo.getItem(Componentes.linhaSelecionada(tabela));
            if (a == null) {
                Componentes.mostrarErro(this, "Selecione uma atividade na lista.");
            }
            return a;
        }

       

        private void participar() {
            Atividade a = selecionada();
            if (a != null && Componentes.executar(this, () -> sistema.atividades().inscrever(usuario, a.getId()),
                    "Inscrição confirmada em \"" + a.getTitulo() + "\"!")) {
                atualizar();
            }
        }

        private void cancelarInscricao() {
            Atividade a = selecionada();
            if (a != null && Componentes.confirmar(this, "Cancelar sua inscrição em \"" + a.getTitulo() + "\"?")) {
                Componentes.executar(this, () -> sistema.atividades().cancelarInscricao(usuario, a.getId()),
                        "Inscrição cancelada.");
                atualizar();
            }
        }

       
        private void nova() {
            if (deEventos) {
                novoEvento();
            } else {
                novaAtividadeApoio();
            }
            atualizar();
        }

        private void novoEvento() {
            TipoAtividade[] tipos = {TipoAtividade.FEIRA_ADOCAO, TipoAtividade.CAMPANHA_VACINACAO,
                    TipoAtividade.MUTIRAO_LIMPEZA, TipoAtividade.EVENTO_BENEFICENTE};
            TipoAtividade tipo = (TipoAtividade) JOptionPane.showInputDialog(this, "Tipo de evento:", "Novo evento",
                    JOptionPane.QUESTION_MESSAGE, null, tipos, tipos[0]);
            if (tipo == null) {
                return;
            }
            JTextField titulo = Componentes.campo(tipo.getDescricao());
            JTextArea descricao = Componentes.areaTexto(3, 30);
            JTextField dataHora = Componentes.campo(DataUtil.formatar(LocalDateTime.now().plusDays(7)
                    .withHour(9).withMinute(0)));
            JTextField local = Componentes.campo("Sede do abrigo");
            JTextField vagas = Componentes.campo("10");
            JTextField extra1 = Componentes.campo(18);
            JTextField extra2 = Componentes.campo(18);
            Formulario formulario = new Formulario()
                    .adicionar("Título *", titulo)
                    .adicionar("Descrição", descricao)
                    .adicionar("Data e hora * (dd/mm/aaaa hh:mm)", dataHora)
                    .adicionar("Local *", local)
                    .adicionar("Vagas para voluntários *", vagas);
            switch (tipo) {
                case FEIRA_ADOCAO -> formulario.adicionar("Animais previstos", extra1);
                case CAMPANHA_VACINACAO -> formulario.adicionar("Vacina ofertada *", extra1)
                        .adicionar("Meta de animais", extra2);
                case MUTIRAO_LIMPEZA -> formulario.adicionar("Áreas *", extra1).adicionar("Materiais", extra2);
                default -> formulario.adicionar("Meta de arrecadação (R$)", extra1);
            }
            formulario.exibir(this, "Novo evento - " + tipo.getDescricao(), () -> {
                sistema.eventos().cadastrar(usuario, tipo, titulo.getText(), descricao.getText(),
                        DataUtil.converterDataHora(dataHora.getText(), "Data e hora"), local.getText(),
                        Validador.inteiroNaoNegativo(vagas.getText(), "Vagas"), extra1.getText(), extra2.getText());
                Componentes.mostrarSucesso(this, "Evento cadastrado! Todos os usuários foram notificados.");
            });
        }

        private void novaAtividadeApoio() {
            JTextField titulo = Componentes.campo(24);
            JTextField tarefa = Componentes.campo("Passeio e socialização");
            JTextArea descricao = Componentes.areaTexto(3, 30);
            JTextField dataHora = Componentes.campo(DataUtil.formatar(LocalDateTime.now().plusDays(2)
                    .withHour(8).withMinute(0)));
            JTextField local = Componentes.campo("Sede do abrigo");
            JTextField vagas = Componentes.campo("3");
            List<Object> opcoes = new ArrayList<>();
            opcoes.add("Nenhum animal específico");
            opcoes.addAll(sistema.animais().pesquisar(null, null, null, null, null, null, false).stream()
                    .filter(a -> a.getStatusAdocao() != StatusAdocao.ADOTADO).toList());
            JComboBox<Object> animal = Componentes.combo(null, opcoes.toArray());
            new Formulario()
                    .adicionar("Título *", titulo)
                    .adicionar("Tarefa *", tarefa)
                    .adicionar("Descrição", descricao)
                    .adicionar("Data e hora *", dataHora)
                    .adicionar("Local *", local)
                    .adicionar("Vagas *", vagas)
                    .adicionar("Animal", animal)
                    .exibir(this, "Nova atividade de apoio", () -> {
                        Animal escolhido = Componentes.selecionado(animal, Animal.class);
                        sistema.atividades().cadastrarApoio(usuario, titulo.getText(), descricao.getText(),
                                DataUtil.converterDataHora(dataHora.getText(), "Data e hora"), local.getText(),
                                Validador.inteiroNaoNegativo(vagas.getText(), "Vagas"), tarefa.getText(),
                                escolhido == null ? null : escolhido.getId());
                        Componentes.mostrarSucesso(this, "Atividade cadastrada! Os voluntários foram notificados.");
                    });
        }

        private void editar() {
            Atividade a = selecionada();
            if (a == null) {
                return;
            }
            JTextField titulo = Componentes.campo(a.getTitulo());
            JTextArea descricao = Componentes.areaTexto(3, 30);
            descricao.setText(a.getDescricao());
            JTextField dataHora = Componentes.campo(DataUtil.formatar(a.getDataHora()));
            JTextField local = Componentes.campo(a.getLocal());
            JTextField vagas = Componentes.campo(String.valueOf(a.getVagas()));
            new Formulario()
                    .adicionar("Título *", titulo)
                    .adicionar("Descrição", descricao)
                    .adicionar("Data e hora *", dataHora)
                    .adicionar("Local *", local)
                    .adicionar("Vagas *", vagas)
                    .exibir(this, "Editar evento", () -> {
                        sistema.eventos().editar(usuario, a.getId(), titulo.getText(), descricao.getText(),
                                DataUtil.converterDataHora(dataHora.getText(), "Data e hora"), local.getText(),
                                Validador.inteiroNaoNegativo(vagas.getText(), "Vagas"));
                        Componentes.mostrarSucesso(this, "Evento atualizado.");
                    });
            atualizar();
        }

        private void realizar() {
            Atividade a = selecionada();
            if (a != null && Componentes.confirmar(this, "Marcar \"" + a.getTitulo()
                    + "\" como realizada? Os inscritos confirmados terão a participação registrada.")) {
                Componentes.executar(this, () -> sistema.atividades().marcarComoRealizada(usuario, a.getId()),
                        "Atividade concluída e participações registradas.");
                atualizar();
            }
        }

        private void alternarInscricoes() {
            Atividade a = selecionada();
            if (a == null) {
                return;
            }
            if (a.getStatus() == StatusAtividade.ENCERRADA) {
                Componentes.executar(this, () -> sistema.atividades().reabrirInscricoes(usuario, a.getId()),
                        "Inscrições reabertas.");
            } else {
                Componentes.executar(this, () -> sistema.atividades().encerrarInscricoes(usuario, a.getId()),
                        "Inscrições encerradas.");
            }
            atualizar();
        }

        private void cancelar() {
            Atividade a = selecionada();
            if (a == null) {
                return;
            }
            String motivo = Componentes.perguntar(this, "Motivo do cancelamento (os inscritos serão avisados):",
                    "Cancelar " + a.getTitulo());
            if (motivo != null) {
                Componentes.executar(this, () -> sistema.atividades().cancelar(usuario, a.getId(), motivo),
                        "Atividade cancelada.");
                atualizar();
            }
        }

        private void arrecadacao() {
            Atividade a = selecionada();
            if (a == null) {
                return;
            }
            if (!(a instanceof EventoBeneficente)) {
                Componentes.mostrarErro(this, "Selecione um evento beneficente.");
                return;
            }
            String valor = Componentes.perguntar(this, "Valor arrecadado (R$):", "Registrar arrecadação");
            if (valor != null) {
                Componentes.executar(this, () -> sistema.eventos().registrarArrecadacao(usuario, a.getId(),
                        Validador.decimalNaoNegativo(valor, "Valor")), "Arrecadação registrada.");
                atualizar();
            }
        }

        private void participantes() {
            Atividade a = selecionada();
            if (a == null) {
                return;
            }
            JDialog dialogo = new JDialog(SwingUtilities.getWindowAncestor(this), "Participantes - " + a.getTitulo(),
                    JDialog.ModalityType.APPLICATION_MODAL);
            ModeloTabela<Inscricao> participantes = new ModeloTabela<>(
                    new String[]{"Voluntário", "E-mail", "Telefone", "Inscrito em", "Situação"},
                    i -> new Object[]{i.getVoluntario().getNome(), i.getVoluntario().getEmail(),
                            i.getVoluntario().getTelefone(), DataUtil.formatar(i.getDataInscricao()), i.getStatus()});
            JTable tabelaParticipantes = Componentes.tabela(participantes);
            Runnable recarregar = () -> Componentes.executarComResultado(dialogo,
                    () -> sistema.atividades().listarParticipantes(usuario, a.getId()), participantes::setItens);
            recarregar.run();
            JPanel painel = new JPanel(new BorderLayout(0, 10));
            painel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
            painel.add(Componentes.subtitulo(a.getInscricoesAtivas().size() + " inscrito(s) de " + a.getVagas()
                    + " vagas"), BorderLayout.NORTH);
            painel.add(Componentes.rolagem(tabelaParticipantes), BorderLayout.CENTER);
            painel.add(Componentes.linhaBotoes(
                    new Botao("Registrar presença", Tema.SUCESSO).aoClicar(e ->
                            presenca(dialogo, tabelaParticipantes, participantes, a, true, recarregar)),
                    new Botao("Registrar falta", Tema.ERRO, true).aoClicar(e ->
                            presenca(dialogo, tabelaParticipantes, participantes, a, false, recarregar)),
                    new Botao("Fechar", Tema.TEXTO_SUAVE, true).aoClicar(e -> dialogo.dispose())), BorderLayout.SOUTH);
            dialogo.setContentPane(painel);
            dialogo.setSize(820, 420);
            dialogo.setLocationRelativeTo(this);
            dialogo.setVisible(true);
            atualizar();
        }

        private void presenca(JDialog dialogo, JTable tabelaParticipantes, ModeloTabela<Inscricao> participantes,
                              Atividade a, boolean participou, Runnable recarregar) {
            Inscricao inscricao = participantes.getItem(Componentes.linhaSelecionada(tabelaParticipantes));
            if (inscricao == null) {
                Componentes.mostrarErro(dialogo, "Selecione um participante.");
                return;
            }
            Componentes.executar(dialogo, () -> sistema.atividades().registrarPresenca(usuario, a.getId(),
                    inscricao.getId(), participou), null);
            recarregar.run();
        }
    }
}
