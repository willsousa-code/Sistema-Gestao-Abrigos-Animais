package br.ufc.crateus.abrigo.service;

import br.ufc.crateus.abrigo.exception.AbrigoException;
import br.ufc.crateus.abrigo.exception.DadosObrigatoriosException;
import br.ufc.crateus.abrigo.exception.EntidadeNaoEncontradaException;
import br.ufc.crateus.abrigo.exception.SolicitacaoInvalidaException;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.animal.EstadoSaude;
import br.ufc.crateus.abrigo.model.notificacao.TipoNotificacao;
import br.ufc.crateus.abrigo.model.saude.Cirurgia;
import br.ufc.crateus.abrigo.model.saude.Consulta;
import br.ufc.crateus.abrigo.model.saude.HistoricoMedico;
import br.ufc.crateus.abrigo.model.saude.RegistroMedico;
import br.ufc.crateus.abrigo.model.saude.StatusConsulta;
import br.ufc.crateus.abrigo.model.saude.Tratamento;
import br.ufc.crateus.abrigo.model.usuario.Permissao;
import br.ufc.crateus.abrigo.model.usuario.TipoUsuario;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.model.usuario.Veterinario;
import br.ufc.crateus.abrigo.repository.BancoDeDados;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.util.Validador;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SaudeService {

    private final BancoDeDados db;
    private final AnimalService animalService;
    private final NotificacaoService notificacoes;

    public SaudeService(BancoDeDados db, AnimalService animalService, NotificacaoService notificacoes) {
        this.db = db;
        this.animalService = animalService;
        this.notificacoes = notificacoes;
    }


    
    public Consulta registrarConsulta(Usuario executor, int animalId, LocalDateTime dataHora, String motivo,
                                      String diagnostico, double pesoKg, String observacoes) throws AbrigoException {
        Veterinario vet = ControleAcesso.exigir(executor, Permissao.ALTERAR_INFO_MEDICA, Veterinario.class);
        Animal animal = animalService.buscar(animalId);
        Validador.obrigatorio(dataHora, "Data e hora");
        Validador.obrigatorio(motivo, "Motivo da consulta");
        Consulta consulta = new Consulta(animal, vet, dataHora, motivo.trim(), diagnostico, pesoKg, observacoes);
        db.getConsultas().salvar(consulta);

        if (consulta.getStatus() == StatusConsulta.AGENDADA) {
            String texto = "Consulta de " + animal.getNome() + " agendada para " + DataUtil.formatar(dataHora)
                    + " com " + vet.getNome() + " (" + motivo.trim() + ").";
            notificacoes.notificarPerfil(TipoUsuario.ADMINISTRADOR, "Consulta veterinária agendada", texto,
                    TipoNotificacao.CONSULTA);
            notificacoes.notificarUsuario(animal.getVoluntarioResponsavel(), "Consulta veterinária agendada",
                    texto, TipoNotificacao.CONSULTA);
        }
        return consulta;
    }

    public void concluirConsulta(Usuario executor, int consultaId, String diagnostico, double pesoKg)
            throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.ALTERAR_INFO_MEDICA);
        Consulta consulta = buscarConsulta(consultaId);
        if (consulta.getStatus() != StatusConsulta.AGENDADA) {
            throw new SolicitacaoInvalidaException("Apenas consultas agendadas podem ser concluídas.");
        }
        Validador.obrigatorio(diagnostico, "Diagnóstico");
        consulta.concluir(diagnostico.trim(), pesoKg);
    }

    public void cancelarConsulta(Usuario executor, int consultaId) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.ALTERAR_INFO_MEDICA);
        Consulta consulta = buscarConsulta(consultaId);
        if (consulta.getStatus() != StatusConsulta.AGENDADA) {
            throw new SolicitacaoInvalidaException("Apenas consultas agendadas podem ser canceladas.");
        }
        consulta.cancelar();
    }

    private Consulta buscarConsulta(int id) throws EntidadeNaoEncontradaException {
        return db.getConsultas().buscarPorId(id).orElseThrow(() -> new EntidadeNaoEncontradaException("Consulta", id));
    }

    
    public List<Consulta> listarConsultas(Usuario executor) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.CONSULTAR_HISTORICO_MEDICO);
        List<Consulta> consultas = db.getConsultas().listarTodos();
        consultas.sort(java.util.Comparator.comparing(Consulta::getDataHora).reversed());
        return consultas;
    }

    public List<Consulta> listarConsultasAgendadas(Usuario executor) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.CONSULTAR_HISTORICO_MEDICO);
        return db.getConsultas().listarAgendadas();
    }

    
    public Tratamento registrarTratamento(Usuario executor, int animalId, String descricao, String diagnostico,
                                          LocalDate inicio, LocalDate previsaoTermino, boolean critico,
                                          String observacoes) throws AbrigoException {
        Veterinario vet = ControleAcesso.exigir(executor, Permissao.ALTERAR_INFO_MEDICA, Veterinario.class);
        Animal animal = animalService.buscar(animalId);
        Validador.obrigatorios("Descrição do tratamento", descricao, "Diagnóstico", diagnostico);
        Validador.obrigatorio(inicio, "Data de início");
        if (previsaoTermino != null && previsaoTermino.isBefore(inicio)) {
            throw new DadosObrigatoriosException("Previsão de término (deve ser após o início)");
        }
        Tratamento tratamento = new Tratamento(animal, vet, descricao.trim(), diagnostico.trim(), inicio,
                previsaoTermino, critico, observacoes);
        db.getTratamentos().salvar(tratamento);
        EstadoSaude novoEstado = critico || animal.getEstadoSaude() == EstadoSaude.CRITICO
                ? EstadoSaude.CRITICO : EstadoSaude.EM_TRATAMENTO;
        aplicarEstado(animal, novoEstado, (critico ? "Tratamento crítico: " : "Em tratamento: ") + descricao.trim());
        return tratamento;
    }

   
    public void concluirTratamento(Usuario executor, int tratamentoId, EstadoSaude estadoFinal, String descricaoFinal)
            throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.ALTERAR_INFO_MEDICA);
        Tratamento tratamento = db.getTratamentos().buscarPorId(tratamentoId)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Tratamento", tratamentoId));
        if (!tratamento.isAtivo()) {
            throw new SolicitacaoInvalidaException("Este tratamento já foi encerrado.");
        }
        tratamento.concluir();
        Animal animal = tratamento.getAnimal();
        List<Tratamento> ativos = db.getTratamentos().listarAtivosDoAnimal(animal);
        if (ativos.isEmpty()) {
            EstadoSaude estado = estadoFinal == null || estadoFinal.isEmTratamento() ? EstadoSaude.SAUDAVEL : estadoFinal;
            aplicarEstado(animal, estado, descricaoFinal == null || descricaoFinal.isBlank()
                    ? "Tratamento concluído: " + tratamento.getDescricao() : descricaoFinal);
        } else {
            boolean aindaCritico = ativos.stream().anyMatch(Tratamento::isCritico);
            aplicarEstado(animal, aindaCritico ? EstadoSaude.CRITICO : EstadoSaude.EM_TRATAMENTO, null);
        }
    }

    public List<Tratamento> listarTratamentosAtivos(Usuario executor) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.CONSULTAR_HISTORICO_MEDICO);
        return db.getTratamentos().listarAtivos();
    }

   
    public Cirurgia registrarCirurgia(Usuario executor, int animalId, String procedimento, LocalDate data,
                                      String anestesia, int duracaoMinutos, String resultado, String observacoes)
            throws AbrigoException {
        Veterinario vet = ControleAcesso.exigir(executor, Permissao.ALTERAR_INFO_MEDICA, Veterinario.class);
        Animal animal = animalService.buscar(animalId);
        Validador.obrigatorio(procedimento, "Procedimento");
        Validador.obrigatorio(data, "Data da cirurgia");
        if (data.isAfter(LocalDate.now())) {
            throw new DadosObrigatoriosException("Data da cirurgia (não pode estar no futuro)");
        }
        if (duracaoMinutos <= 0) {
            throw new DadosObrigatoriosException("Duração da cirurgia (em minutos, maior que zero)");
        }
        return db.getCirurgias().salvar(new Cirurgia(animal, vet, procedimento.trim(), data, anestesia,
                duracaoMinutos, resultado, observacoes));
    }

    public void atualizarEstadoSaude(Usuario executor, int animalId, EstadoSaude estado, String descricao)
            throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.ALTERAR_INFO_MEDICA);
        Animal animal = animalService.buscar(animalId);
        Validador.obrigatorio(estado, "Estado de saúde");
        Validador.obrigatorio(descricao, "Descrição da situação clínica");
        aplicarEstado(animal, estado, descricao.trim());
    }

    private void aplicarEstado(Animal animal, EstadoSaude novoEstado, String descricao) {
        EstadoSaude anterior = animal.getEstadoSaude();
        boolean ficouIndisponivel = animal.atualizarSaude(novoEstado, descricao);
        if (ficouIndisponivel) {
            notificacoes.notificarPerfil(TipoUsuario.ADMINISTRADOR, "Animal em estado crítico",
                    animal.getNome() + " entrou em tratamento crítico e foi marcado como indisponível para adoção.",
                    TipoNotificacao.SAUDE);
        }
        if (anterior == EstadoSaude.CRITICO && novoEstado != EstadoSaude.CRITICO) {
            notificacoes.notificarPerfil(TipoUsuario.ADMINISTRADOR, "Animal saiu do estado crítico",
                    animal.getNome() + " não está mais em estado crítico e já pode voltar a ser disponibilizado.",
                    TipoNotificacao.SAUDE);
        }
        notificacoes.notificarUsuario(animal.getVoluntarioResponsavel(), "Atualização de saúde",
                animal.getNome() + " agora está: " + novoEstado.getDescricao() + ".", TipoNotificacao.SAUDE);
    }

    
    public HistoricoMedico obterHistorico(Usuario executor, int animalId) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.CONSULTAR_HISTORICO_MEDICO);
        return montarHistorico(animalService.buscar(animalId));
    }

    HistoricoMedico montarHistorico(Animal animal) {
        List<RegistroMedico> registros = new ArrayList<>();
        registros.addAll(db.getConsultas().listarPorAnimal(animal));
        registros.addAll(db.getVacinas().listarPorAnimal(animal));
        registros.addAll(db.getMedicamentos().listarPorAnimal(animal));
        registros.addAll(db.getTratamentos().listarPorAnimal(animal));
        registros.addAll(db.getCirurgias().listarPorAnimal(animal));
        return new HistoricoMedico(animal, registros);
    }
}
