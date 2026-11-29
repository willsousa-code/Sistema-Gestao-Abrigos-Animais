package br.ufc.crateus.abrigo.service;

import br.ufc.crateus.abrigo.exception.AbrigoException;
import br.ufc.crateus.abrigo.exception.DadosObrigatoriosException;
import br.ufc.crateus.abrigo.exception.EntidadeNaoEncontradaException;
import br.ufc.crateus.abrigo.exception.SolicitacaoInvalidaException;
import br.ufc.crateus.abrigo.model.atividade.Atividade;
import br.ufc.crateus.abrigo.model.atividade.CampanhaVacinacao;
import br.ufc.crateus.abrigo.model.atividade.EventoBeneficente;
import br.ufc.crateus.abrigo.model.atividade.FeiraAdocao;
import br.ufc.crateus.abrigo.model.atividade.MutiraoLimpeza;
import br.ufc.crateus.abrigo.model.atividade.StatusAtividade;
import br.ufc.crateus.abrigo.model.atividade.TipoAtividade;
import br.ufc.crateus.abrigo.model.notificacao.TipoNotificacao;
import br.ufc.crateus.abrigo.model.usuario.Permissao;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.repository.EventoRepository;
import br.ufc.crateus.abrigo.util.Constantes;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.util.Validador;

import java.time.LocalDateTime;
import java.util.List;

public class EventoService {

    private final EventoRepository eventos;
    private final NotificacaoService notificacoes;

    public EventoService(EventoRepository eventos, NotificacaoService notificacoes) {
        this.eventos = eventos;
        this.notificacoes = notificacoes;
    }

    public Atividade cadastrar(Usuario executor, TipoAtividade tipo, String titulo, String descricao,
                               LocalDateTime dataHora, String local, int vagas, String extra1, String extra2)
            throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.GERENCIAR_EVENTOS);
        Validador.obrigatorio(tipo, "Tipo de evento");
        validar(titulo, local, dataHora, vagas);
        Atividade evento = switch (tipo) {
            case FEIRA_ADOCAO -> new FeiraAdocao(titulo.trim(), descricao, dataHora, local.trim(), vagas,
                    Validador.inteiroNaoNegativo(valorOuZero(extra1), "Animais previstos"));
            case CAMPANHA_VACINACAO -> new CampanhaVacinacao(titulo.trim(), descricao, dataHora, local.trim(), vagas,
                    Validador.obrigatorio(extra1, "Vacina ofertada"),
                    Validador.inteiroNaoNegativo(valorOuZero(extra2), "Meta de animais"));
            case MUTIRAO_LIMPEZA -> new MutiraoLimpeza(titulo.trim(), descricao, dataHora, local.trim(), vagas,
                    Validador.obrigatorio(extra1, "Áreas"), extra2 == null ? "-" : extra2);
            case EVENTO_BENEFICENTE -> new EventoBeneficente(titulo.trim(), descricao, dataHora, local.trim(), vagas,
                    Validador.decimalOpcional(extra1, "Meta de arrecadação"));
            case APOIO -> throw new SolicitacaoInvalidaException(
                    "Atividades de apoio são cadastradas em \"Atividades de apoio\".");
        };
        eventos.salvar(evento);
        String artigo = tipo == TipoAtividade.FEIRA_ADOCAO || tipo == TipoAtividade.CAMPANHA_VACINACAO ? "Nova " : "Novo ";
        notificacoes.notificarTodos(artigo + tipo.getDescricao().toLowerCase() + " cadastrad"
                        + (artigo.equals("Nova ") ? "a" : "o"),
                evento.getTitulo() + " em " + DataUtil.formatar(dataHora) + " - " + evento.getLocal()
                        + ". Inscreva-se em Eventos!", TipoNotificacao.EVENTO);
        return evento;
    }

    private static String valorOuZero(String texto) {
        return texto == null || texto.isBlank() ? "0" : texto;
    }

    static void validar(String titulo, String local, LocalDateTime dataHora, int vagas) throws AbrigoException {
        Validador.obrigatorios("Título", titulo, "Local", local);
        Validador.obrigatorio(dataHora, "Data e hora");
        if (!dataHora.isAfter(LocalDateTime.now())) {
            throw new DadosObrigatoriosException("Data e hora (o evento deve ser futuro)");
        }
        if (vagas <= 0) {
            throw new DadosObrigatoriosException("Vagas (maior que zero)");
        }
    }

    public void editar(Usuario executor, int eventoId, String titulo, String descricao, LocalDateTime dataHora,
                       String local, int vagas) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.GERENCIAR_EVENTOS);
        Atividade evento = buscar(eventoId);
        if (evento.getStatus() == StatusAtividade.REALIZADA || evento.getStatus() == StatusAtividade.CANCELADA) {
            throw new SolicitacaoInvalidaException("Eventos realizados ou cancelados não podem ser editados.");
        }
        validar(titulo, local, dataHora, vagas);
        if (vagas < evento.getInscricoesAtivas().size()) {
            throw new DadosObrigatoriosException("Vagas (já existem " + evento.getInscricoesAtivas().size()
                    + " inscritos)");
        }
        boolean mudouData = !dataHora.equals(evento.getDataHora());
        evento.setTitulo(titulo.trim());
        evento.setDescricao(descricao);
        evento.setLocal(local.trim());
        evento.setVagas(vagas);
        evento.setDataHora(dataHora);
        if (mudouData) {
            evento.getInscricoesAtivas().forEach(i -> notificacoes.notificarUsuario(i.getVoluntario(),
                    "Evento remarcado", evento.getTitulo() + " foi remarcado para " + DataUtil.formatar(dataHora) + ".",
                    TipoNotificacao.EVENTO));
        }
    }

    
    public void registrarArrecadacao(Usuario executor, int eventoId, double valor) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.GERENCIAR_EVENTOS);
        Atividade evento = buscar(eventoId);
        if (!(evento instanceof EventoBeneficente beneficente)) {
            throw new SolicitacaoInvalidaException("Arrecadação só pode ser registrada em eventos beneficentes.");
        }
        if (valor <= 0) {
            throw new DadosObrigatoriosException("Valor arrecadado (maior que zero)");
        }
        beneficente.registrarArrecadacao(valor);
    }

    public Atividade buscar(int id) throws EntidadeNaoEncontradaException {
        return eventos.buscarPorId(id).orElseThrow(() -> new EntidadeNaoEncontradaException("Evento", id));
    }

    public List<Atividade> listarTodos() {
        return eventos.listarOrdenadosPorData();
    }

   
    public List<Atividade> listarDisponiveis() {
        return eventos.listarOrdenadosPorData().stream().filter(Atividade::aceitaInscricoes).toList();
    }

    
    public int verificarProximosEventos() {
        int emitidos = 0;
        for (Atividade evento : eventos.listarTodos()) {
            if (evento.getStatus() == StatusAtividade.ABERTA && !evento.isAlertaProximidadeEmitido()
                    && evento.aconteceNosProximosDias(Constantes.DIAS_ALERTA_EVENTO)) {
                notificacoes.notificarTodos("Próximo evento: " + evento.getTitulo(),
                        evento.getTipo().getDescricao() + " em " + DataUtil.formatar(evento.getDataHora())
                                + " (" + evento.getLocal() + "). Vagas restantes: " + evento.getVagasRestantes() + ".",
                        TipoNotificacao.EVENTO);
                evento.marcarAlertaProximidadeEmitido();
                emitidos++;
            }
        }
        return emitidos;
    }
}
