package br.ufc.crateus.abrigo.service;

import br.ufc.crateus.abrigo.exception.AbrigoException;
import br.ufc.crateus.abrigo.exception.EntidadeNaoEncontradaException;
import br.ufc.crateus.abrigo.exception.InscricaoInvalidaException;
import br.ufc.crateus.abrigo.exception.SolicitacaoInvalidaException;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.atividade.Atividade;
import br.ufc.crateus.abrigo.model.atividade.AtividadeApoio;
import br.ufc.crateus.abrigo.model.atividade.Inscricao;
import br.ufc.crateus.abrigo.model.atividade.StatusAtividade;
import br.ufc.crateus.abrigo.model.atividade.StatusInscricao;
import br.ufc.crateus.abrigo.model.notificacao.TipoNotificacao;
import br.ufc.crateus.abrigo.model.usuario.Permissao;
import br.ufc.crateus.abrigo.model.usuario.TipoUsuario;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.model.usuario.Voluntario;
import br.ufc.crateus.abrigo.repository.BancoDeDados;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.util.Validador;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


public class AtividadeService {

    private final BancoDeDados db;
    private final AnimalService animalService;
    private final NotificacaoService notificacoes;

    public AtividadeService(BancoDeDados db, AnimalService animalService, NotificacaoService notificacoes) {
        this.db = db;
        this.animalService = animalService;
        this.notificacoes = notificacoes;
    }

   
    public AtividadeApoio cadastrarApoio(Usuario executor, String titulo, String descricao, LocalDateTime dataHora,
                                         String local, int vagas, String tarefa, Integer animalId)
            throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.GERENCIAR_EVENTOS);
        EventoService.validar(titulo, local, dataHora, vagas);
        Validador.obrigatorio(tarefa, "Tarefa");
        Animal animal = animalId == null ? null : animalService.buscar(animalId);
        AtividadeApoio atividade = new AtividadeApoio(titulo.trim(), descricao, dataHora, local.trim(), vagas,
                tarefa.trim(), animal);
        db.getAtividades().salvar(atividade);
        notificacoes.notificarPerfil(TipoUsuario.VOLUNTARIO,
                "Nova atividade de apoio disponível",
                atividade.getTitulo() + " em " + DataUtil.formatar(dataHora) + ". Candidate-se em Eventos e Atividades!",
                TipoNotificacao.EVENTO);
        return atividade;
    }

    public List<AtividadeApoio> listarApoio() {
        return db.getAtividades().listarOrdenadasPorData();
    }

    public List<AtividadeApoio> listarApoioDisponiveis() {
        return db.getAtividades().listarOrdenadasPorData().stream().filter(Atividade::aceitaInscricoes).toList();
    }

    /** Procura em eventos e atividades de apoio (os IDs são únicos entre os dois). */
    public Atividade buscar(int id) throws EntidadeNaoEncontradaException {
        return db.getEventos().buscarPorId(id)
                .map(Atividade.class::cast)
                .or(() -> db.getAtividades().buscarPorId(id).map(Atividade.class::cast))
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Atividade", id));
    }

    private List<Atividade> todas() {
        List<Atividade> lista = new ArrayList<>(db.getEventos().listarTodos());
        lista.addAll(db.getAtividades().listarTodos());
        return lista;
    }

   

    public Inscricao inscrever(Usuario executor, int atividadeId) throws AbrigoException {
        Voluntario voluntario = ControleAcesso.exigir(executor, Permissao.INSCREVER_ATIVIDADE, Voluntario.class);
        Atividade atividade = buscar(atividadeId);
        if (atividade.getStatus() != StatusAtividade.ABERTA) {
            throw new InscricaoInvalidaException("\"" + atividade.getTitulo() + "\" não está com inscrições abertas ("
                    + atividade.getStatus().getDescricao().toLowerCase() + ").");
        }
        if (!atividade.isFuturo()) {
            throw new InscricaoInvalidaException("\"" + atividade.getTitulo() + "\" já aconteceu.");
        }
        if (atividade.isInscrito(voluntario)) {
            throw new InscricaoInvalidaException("Você já está inscrito(a) em \"" + atividade.getTitulo() + "\".");
        }
        if (atividade.getVagasRestantes() == 0) {
            throw new InscricaoInvalidaException("Não há mais vagas em \"" + atividade.getTitulo() + "\".");
        }
        boolean conflito = todas().stream().anyMatch(a -> !a.equals(atividade) && a.isInscrito(voluntario)
                && a.getStatus() == StatusAtividade.ABERTA && a.getDataHora().equals(atividade.getDataHora()));
        if (conflito) {
            throw new InscricaoInvalidaException("Você já tem outra atividade no mesmo horário ("
                    + DataUtil.formatar(atividade.getDataHora()) + ").");
        }
        Inscricao inscricao = new Inscricao(voluntario, atividade);
        atividade.adicionarInscricao(inscricao);
        notificacoes.notificarUsuario(voluntario, "Inscrição confirmada",
                "Você está inscrito(a) em \"" + atividade.getTitulo() + "\" - " + DataUtil.formatar(atividade.getDataHora())
                        + ", " + atividade.getLocal() + ".", TipoNotificacao.EVENTO);
        return inscricao;
    }

    public void cancelarInscricao(Usuario executor, int atividadeId) throws AbrigoException {
        Voluntario voluntario = ControleAcesso.exigir(executor, Permissao.INSCREVER_ATIVIDADE, Voluntario.class);
        Atividade atividade = buscar(atividadeId);
        Inscricao inscricao = atividade.getInscricoes().stream()
                .filter(i -> i.getVoluntario().equals(voluntario) && i.getStatus() == StatusInscricao.CONFIRMADA)
                .findFirst()
                .orElseThrow(() -> new InscricaoInvalidaException("Você não possui inscrição ativa nesta atividade."));
        if (!atividade.isFuturo()) {
            throw new InscricaoInvalidaException("Não é possível cancelar a inscrição de uma atividade que já ocorreu.");
        }
        inscricao.setStatus(StatusInscricao.CANCELADA);
    }

    public List<Inscricao> listarParticipantes(Usuario executor, int atividadeId) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.GERENCIAR_EVENTOS);
        return buscar(atividadeId).getInscricoes();
    }

    
    public void registrarPresenca(Usuario executor, int atividadeId, int inscricaoId, boolean participou)
            throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.GERENCIAR_EVENTOS);
        Atividade atividade = buscar(atividadeId);
        Inscricao inscricao = atividade.getInscricoes().stream().filter(i -> i.getId() == inscricaoId).findFirst()
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Inscrição", inscricaoId));
        if (inscricao.getStatus() == StatusInscricao.CANCELADA) {
            throw new InscricaoInvalidaException("A inscrição foi cancelada pelo voluntário.");
        }
        if (atividade.isFuturo()) {
            throw new InscricaoInvalidaException("A presença só pode ser registrada depois que a atividade acontecer.");
        }
        inscricao.setStatus(participou ? StatusInscricao.PARTICIPOU : StatusInscricao.FALTOU);
    }

    
    public void marcarComoRealizada(Usuario executor, int atividadeId) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.GERENCIAR_EVENTOS);
        Atividade atividade = buscar(atividadeId);
        if (atividade.getStatus() == StatusAtividade.CANCELADA || atividade.getStatus() == StatusAtividade.REALIZADA) {
            throw new SolicitacaoInvalidaException("Esta atividade já está " + atividade.getStatus().getDescricao().toLowerCase() + ".");
        }
        if (atividade.isFuturo()) {
            throw new SolicitacaoInvalidaException("A atividade ainda não aconteceu (" + DataUtil.formatar(atividade.getDataHora()) + ").");
        }
        atividade.setStatus(StatusAtividade.REALIZADA);
        for (Inscricao inscricao : atividade.getInscricoes()) {
            if (inscricao.getStatus() == StatusInscricao.CONFIRMADA) {
                inscricao.setStatus(StatusInscricao.PARTICIPOU);
                notificacoes.notificarUsuario(inscricao.getVoluntario(), "Obrigado pela participação!",
                        "Sua participação em \"" + atividade.getTitulo() + "\" foi registrada no seu histórico.",
                        TipoNotificacao.EVENTO);
            }
        }
    }

    public void encerrarInscricoes(Usuario executor, int atividadeId) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.GERENCIAR_EVENTOS);
        Atividade atividade = buscar(atividadeId);
        if (atividade.getStatus() != StatusAtividade.ABERTA) {
            throw new SolicitacaoInvalidaException("As inscrições desta atividade não estão abertas.");
        }
        atividade.setStatus(StatusAtividade.ENCERRADA);
    }

    public void reabrirInscricoes(Usuario executor, int atividadeId) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.GERENCIAR_EVENTOS);
        Atividade atividade = buscar(atividadeId);
        if (atividade.getStatus() != StatusAtividade.ENCERRADA || !atividade.isFuturo()) {
            throw new SolicitacaoInvalidaException("Só é possível reabrir inscrições encerradas de atividades futuras.");
        }
        atividade.setStatus(StatusAtividade.ABERTA);
    }

    public void cancelar(Usuario executor, int atividadeId, String motivo) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.GERENCIAR_EVENTOS);
        Atividade atividade = buscar(atividadeId);
        if (atividade.getStatus() == StatusAtividade.REALIZADA || atividade.getStatus() == StatusAtividade.CANCELADA) {
            throw new SolicitacaoInvalidaException("Esta atividade já está " + atividade.getStatus().getDescricao().toLowerCase() + ".");
        }
        Validador.obrigatorio(motivo, "Motivo do cancelamento");
        atividade.setStatus(StatusAtividade.CANCELADA);
        for (Inscricao inscricao : atividade.getInscricoesAtivas()) {
            inscricao.setStatus(StatusInscricao.CANCELADA);
            notificacoes.notificarUsuario(inscricao.getVoluntario(), "Atividade cancelada",
                    "\"" + atividade.getTitulo() + "\" foi cancelada. Motivo: " + motivo.trim(), TipoNotificacao.EVENTO);
        }
    }

    
    public List<Inscricao> historicoParticipacao(Usuario executor) throws AbrigoException {
        Voluntario voluntario = ControleAcesso.exigir(executor, Permissao.INSCREVER_ATIVIDADE, Voluntario.class);
        List<Inscricao> lista = new ArrayList<>(todas().stream().flatMap(a -> a.getInscricoes().stream())
                .filter(i -> i.getVoluntario().equals(voluntario)).toList());
        lista.sort(Comparator.comparing((Inscricao i) -> i.getAtividade().getDataHora()).reversed());
        return lista;
    }

    
    public List<Inscricao> listarTodasInscricoes() {
        return todas().stream().flatMap(a -> a.getInscricoes().stream()).toList();
    }
}
