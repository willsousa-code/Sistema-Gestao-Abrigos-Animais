package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.exception.DadosObrigatoriosException;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.animal.EstadoSaude;
import br.ufc.crateus.abrigo.model.animal.StatusAdocao;
import br.ufc.crateus.abrigo.model.saude.Tratamento;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.util.Validador;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.Formulario;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.Component;
import java.time.LocalDate;
import java.time.LocalDateTime;


public final class AcoesSaude {

    private AcoesSaude() {
    }

   
    private static JComboBox<Object> comboAnimais(Sistema sistema, Animal selecionado) {
        Object[] animais = sistema.animais().listarTodos().stream()
                .filter(a -> a.getStatusAdocao() != StatusAdocao.ADOTADO || a.equals(selecionado))
                .toArray();
        JComboBox<Object> combo = Componentes.combo(null, animais);
        if (selecionado != null) {
            combo.setSelectedItem(selecionado);
        }
        return combo;
    }

    private static Animal animal(JComboBox<Object> combo) throws DadosObrigatoriosException {
        return Validador.obrigatorio(Componentes.selecionado(combo, Animal.class), "Animal");
    }

    private static String hoje() {
        return DataUtil.formatar(LocalDate.now());
    }

   

    public static boolean registrarConsulta(Component pai, Sistema sistema, Usuario usuario, Animal animal) {
        JComboBox<Object> animais = comboAnimais(sistema, animal);
        JTextField dataHora = Componentes.campo(DataUtil.formatar(LocalDateTime.now().withSecond(0).withNano(0)));
        JTextField motivo = Componentes.campo(24);
        JTextField diagnostico = Componentes.campo(24);
        JTextField peso = Componentes.campo(8);
        JTextArea observacoes = Componentes.areaTexto(3, 30);
        return new Formulario()
                .dica("Informe uma data futura para <b>agendar</b> a consulta (o administrador e o voluntário "
                        + "responsável serão notificados). Datas passadas registram um atendimento realizado.")
                .adicionar("Animal *", animais)
                .adicionar("Data e hora * (dd/mm/aaaa hh:mm)", dataHora)
                .adicionar("Motivo *", motivo)
                .adicionar("Diagnóstico", diagnostico)
                .adicionar("Peso (kg)", peso)
                .adicionar("Observações", observacoes)
                .exibir(pai, "Registrar atendimento / agendar consulta", () -> {
                    var consulta = sistema.saude().registrarConsulta(usuario, animal(animais).getId(),
                            DataUtil.converterDataHora(dataHora.getText(), "Data e hora"), motivo.getText(),
                            diagnostico.getText(), Validador.decimalOpcional(peso.getText(), "Peso"),
                            observacoes.getText());
                    Componentes.mostrarSucesso(pai, "Consulta " + consulta.getStatus().getDescricao().toLowerCase()
                            + " registrada para " + consulta.getAnimal().getNome() + ".");
                });
    }

    

    public static boolean registrarTratamento(Component pai, Sistema sistema, Usuario usuario, Animal animal) {
        JComboBox<Object> animais = comboAnimais(sistema, animal);
        JTextField descricao = Componentes.campo(24);
        JTextField diagnostico = Componentes.campo(24);
        JTextField inicio = Componentes.campo(hoje());
        JTextField previsao = Componentes.campo(DataUtil.formatar(LocalDate.now().plusDays(14)));
        JCheckBox critico = new JCheckBox("Tratamento crítico (bloqueia a adoção do animal)");
        JTextArea observacoes = Componentes.areaTexto(3, 30);
        return new Formulario()
                .adicionar("Animal *", animais)
                .adicionar("Tratamento *", descricao)
                .adicionar("Diagnóstico *", diagnostico)
                .adicionar("Início *", inicio)
                .adicionar("Previsão de término", previsao)
                .adicionar("", critico)
                .adicionar("Observações", observacoes)
                .exibir(pai, "Registrar tratamento", () -> {
                    Animal escolhido = animal(animais);
                    sistema.saude().registrarTratamento(usuario, escolhido.getId(), descricao.getText(),
                            diagnostico.getText(), DataUtil.converterData(inicio.getText(), "Início"),
                            DataUtil.converterDataOpcional(previsao.getText(), "Previsão de término"),
                            critico.isSelected(), observacoes.getText());
                    Componentes.mostrarSucesso(pai, "Tratamento registrado. " + escolhido.getNome() + " agora está: "
                            + escolhido.getEstadoSaude() + " / " + escolhido.getStatusAdocao() + ".");
                });
    }

    public static boolean concluirTratamento(Component pai, Sistema sistema, Usuario usuario, Tratamento tratamento) {
        JComboBox<Object> estado = Componentes.combo(null, EstadoSaude.SAUDAVEL, EstadoSaude.EM_OBSERVACAO);
        JTextField descricao = Componentes.campo("Recuperado(a) - " + tratamento.getDescricao().toLowerCase());
        return new Formulario()
                .dica("Concluindo: <b>" + tratamento.getDescricao() + "</b> de " + tratamento.getAnimal().getNome()
                        + ". O estado final é aplicado se não houver outro tratamento em andamento.")
                .adicionar("Estado final *", estado)
                .adicionar("Situação clínica", descricao)
                .exibir(pai, "Concluir tratamento", () -> {
                    sistema.saude().concluirTratamento(usuario, tratamento.getId(),
                            Componentes.selecionado(estado, EstadoSaude.class), descricao.getText());
                    Componentes.mostrarSucesso(pai, "Tratamento concluído.");
                });
    }

   
    public static boolean registrarVacina(Component pai, Sistema sistema, Usuario usuario, Animal animal) {
        JComboBox<Object> animais = comboAnimais(sistema, animal);
        JComboBox<Object> nome = Componentes.combo(null, "V10 (polivalente)", "V8 (polivalente)", "Antirrábica",
                "V4 felina", "V5 felina", "Giárdia", "Gripe canina");
        nome.setEditable(true);
        JTextField aplicacao = Componentes.campo(hoje());
        JTextField proxima = Componentes.campo(DataUtil.formatar(LocalDate.now().plusYears(1)));
        JTextField lote = Componentes.campo(10);
        JTextField fabricante = Componentes.campo(14);
        JTextArea observacoes = Componentes.areaTexto(2, 30);
        return new Formulario()
                .dica("Não é permitido registrar a mesma vacina para o mesmo animal na mesma data.")
                .adicionar("Animal *", animais)
                .adicionar("Vacina *", nome)
                .adicionar("Data de aplicação *", aplicacao)
                .adicionar("Próxima dose", proxima)
                .adicionar("Lote", lote)
                .adicionar("Fabricante", fabricante)
                .adicionar("Observações", observacoes)
                .exibir(pai, "Registrar vacinação", () -> {
                    Object vacina = nome.getSelectedItem();
                    sistema.vacinas().registrar(usuario, animal(animais).getId(), vacina == null ? null : vacina.toString(),
                            DataUtil.converterData(aplicacao.getText(), "Data de aplicação"),
                            DataUtil.converterDataOpcional(proxima.getText(), "Próxima dose"), lote.getText(),
                            fabricante.getText(), observacoes.getText());
                    Componentes.mostrarSucesso(pai, "Vacinação registrada.");
                });
    }

    

    public static boolean prescreverMedicamento(Component pai, Sistema sistema, Usuario usuario, Animal animal) {
        JComboBox<Object> animais = comboAnimais(sistema, animal);
        JTextField nome = Componentes.campo(20);
        JTextField dosagem = Componentes.campo(10);
        JTextField frequencia = Componentes.campo("1x ao dia");
        JComboBox<Object> via = Componentes.combo(null, "Oral", "Injetável", "Tópica", "Oftálmica", "Otológica");
        JTextField inicio = Componentes.campo(hoje());
        JTextField fim = Componentes.campo(DataUtil.formatar(LocalDate.now().plusDays(7)));
        JTextArea observacoes = Componentes.areaTexto(2, 30);
        return new Formulario()
                .adicionar("Animal *", animais)
                .adicionar("Medicamento *", nome)
                .adicionar("Dosagem *", dosagem)
                .adicionar("Frequência *", frequencia)
                .adicionar("Via", via)
                .adicionar("Início *", inicio)
                .adicionar("Término (vazio = contínuo)", fim)
                .adicionar("Observações", observacoes)
                .exibir(pai, "Prescrever medicamento", () -> {
                    sistema.medicamentos().registrar(usuario, animal(animais).getId(), nome.getText(), dosagem.getText(),
                            frequencia.getText(), String.valueOf(via.getSelectedItem()),
                            DataUtil.converterData(inicio.getText(), "Início"),
                            DataUtil.converterDataOpcional(fim.getText(), "Término"), observacoes.getText());
                    Componentes.mostrarSucesso(pai, "Medicamento prescrito.");
                });
    }

   

    public static boolean registrarCirurgia(Component pai, Sistema sistema, Usuario usuario, Animal animal) {
        JComboBox<Object> animais = comboAnimais(sistema, animal);
        JTextField procedimento = Componentes.campo(22);
        JTextField data = Componentes.campo(hoje());
        JTextField anestesia = Componentes.campo("Geral inalatória");
        JTextField duracao = Componentes.campo("60");
        JTextField resultado = Componentes.campo(22);
        JTextArea observacoes = Componentes.areaTexto(2, 30);
        return new Formulario()
                .adicionar("Animal *", animais)
                .adicionar("Procedimento *", procedimento)
                .adicionar("Data *", data)
                .adicionar("Anestesia", anestesia)
                .adicionar("Duração (min) *", duracao)
                .adicionar("Resultado", resultado)
                .adicionar("Observações", observacoes)
                .exibir(pai, "Registrar cirurgia", () -> {
                    sistema.saude().registrarCirurgia(usuario, animal(animais).getId(), procedimento.getText(),
                            DataUtil.converterData(data.getText(), "Data"), anestesia.getText(),
                            Validador.inteiroNaoNegativo(duracao.getText(), "Duração"), resultado.getText(),
                            observacoes.getText());
                    Componentes.mostrarSucesso(pai, "Cirurgia registrada no histórico.");
                });
    }

    

    public static boolean atualizarEstado(Component pai, Sistema sistema, Usuario usuario, Animal animal) {
        JComboBox<Object> animais = comboAnimais(sistema, animal);
        JComboBox<Object> estado = Componentes.combo(null, (Object[]) EstadoSaude.values());
        if (animal != null) {
            estado.setSelectedItem(animal.getEstadoSaude());
        }
        JTextField descricao = Componentes.campo(animal == null ? "" : animal.getDescricaoSaude());
        return new Formulario()
                .dica("Ao marcar <b>Tratamento crítico</b>, o animal fica indisponível para adoção automaticamente.")
                .adicionar("Animal *", animais)
                .adicionar("Estado de saúde *", estado)
                .adicionar("Situação clínica *", descricao)
                .exibir(pai, "Atualizar informações médicas", () -> {
                    sistema.saude().atualizarEstadoSaude(usuario, animal(animais).getId(),
                            Componentes.selecionado(estado, EstadoSaude.class), descricao.getText());
                    Componentes.mostrarSucesso(pai, "Informações médicas atualizadas.");
                });
    }
}
