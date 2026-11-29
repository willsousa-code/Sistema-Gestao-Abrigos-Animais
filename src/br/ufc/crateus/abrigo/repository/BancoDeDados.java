package br.ufc.crateus.abrigo.repository;

import br.ufc.crateus.abrigo.model.InfoAbrigo;
import br.ufc.crateus.abrigo.util.GeradorId;

import java.util.List;


public final class BancoDeDados {

    private static BancoDeDados instancia;

    private final UsuarioRepository usuarios = new UsuarioRepository();
    private final AnimalRepository animais = new AnimalRepository();
    private final CandidatoRepository candidatos = new CandidatoRepository();
    private final SolicitacaoAdocaoRepository solicitacoes = new SolicitacaoAdocaoRepository();
    private final AdocaoRepository adocoes = new AdocaoRepository();
    private final ConsultaRepository consultas = new ConsultaRepository();
    private final VacinaRepository vacinas = new VacinaRepository();
    private final MedicamentoRepository medicamentos = new MedicamentoRepository();
    private final TratamentoRepository tratamentos = new TratamentoRepository();
    private final CirurgiaRepository cirurgias = new CirurgiaRepository();
    private final EventoRepository eventos = new EventoRepository();
    private final AtividadeRepository atividades = new AtividadeRepository();
    private final NotificacaoRepository notificacoes = new NotificacaoRepository();
    private InfoAbrigo infoAbrigo;

    private BancoDeDados() {
        infoAbrigo = criarInfoPadrao();
    }

    public static synchronized BancoDeDados getInstancia() {
        if (instancia == null) {
            instancia = new BancoDeDados();
        }
        return instancia;
    }

   
    public static synchronized void reiniciar() {
        if (instancia != null) {
            for (RepositorioEmMemoria<?> repositorio : instancia.todosRepositorios()) {
                repositorio.limpar();
            }
            instancia.infoAbrigo = criarInfoPadrao();
        }
        GeradorId.reiniciar();
    }

    private static InfoAbrigo criarInfoPadrao() {
        return new InfoAbrigo("Abrigo Lar de Patas", "Rua José Bonifácio, 120 - Centro", "Crateús - CE",
                "(88) 99999-0000", "contato@lardepatas.org", "Seg a Sáb, 8h às 17h", 60);
    }

    private List<RepositorioEmMemoria<?>> todosRepositorios() {
        return List.of(usuarios, animais, candidatos, solicitacoes, adocoes, consultas, vacinas,
                medicamentos, tratamentos, cirurgias, eventos, atividades, notificacoes);
    }

    public UsuarioRepository getUsuarios() {
        return usuarios;
    }

    public AnimalRepository getAnimais() {
        return animais;
    }

    public CandidatoRepository getCandidatos() {
        return candidatos;
    }

    public SolicitacaoAdocaoRepository getSolicitacoes() {
        return solicitacoes;
    }

    public AdocaoRepository getAdocoes() {
        return adocoes;
    }

    public ConsultaRepository getConsultas() {
        return consultas;
    }

    public VacinaRepository getVacinas() {
        return vacinas;
    }

    public MedicamentoRepository getMedicamentos() {
        return medicamentos;
    }

    public TratamentoRepository getTratamentos() {
        return tratamentos;
    }

    public CirurgiaRepository getCirurgias() {
        return cirurgias;
    }

    public EventoRepository getEventos() {
        return eventos;
    }

    public AtividadeRepository getAtividades() {
        return atividades;
    }

    public NotificacaoRepository getNotificacoes() {
        return notificacoes;
    }

    public InfoAbrigo getInfoAbrigo() {
        return infoAbrigo;
    }
}
