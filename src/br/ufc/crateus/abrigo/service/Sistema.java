package br.ufc.crateus.abrigo.service;

import br.ufc.crateus.abrigo.exception.AbrigoException;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.repository.BancoDeDados;


public final class Sistema {

    private static Sistema instancia;

    private final NotificacaoService notificacoes;
    private final UsuarioService usuarios;
    private final AnimalService animais;
    private final SaudeService saude;
    private final VacinaService vacinas;
    private final MedicamentoService medicamentos;
    private final CompatibilidadeService compatibilidade;
    private final AdocaoService adocoes;
    private final EventoService eventos;
    private final AtividadeService atividades;
    private final RelatorioService relatorios;
    private final AbrigoService abrigo;

    private Usuario usuarioLogado;

    private Sistema(BancoDeDados db) {
        notificacoes = new NotificacaoService(db.getNotificacoes());
        usuarios = new UsuarioService(db, notificacoes);
        animais = new AnimalService(db, notificacoes);
        saude = new SaudeService(db, animais, notificacoes);
        vacinas = new VacinaService(db.getVacinas(), animais, notificacoes);
        medicamentos = new MedicamentoService(db.getMedicamentos(), animais);
        compatibilidade = new CompatibilidadeService(db, animais, new CompatibilidadePorPerfil());
        adocoes = new AdocaoService(db, animais, compatibilidade, notificacoes);
        eventos = new EventoService(db.getEventos(), notificacoes);
        atividades = new AtividadeService(db, animais, notificacoes);
        relatorios = new RelatorioService(db, saude, atividades, vacinas);
        abrigo = new AbrigoService(db);
    }

    public static synchronized Sistema getInstancia() {
        if (instancia == null) {
            instancia = new Sistema(BancoDeDados.getInstancia());
        }
        return instancia;
    }

    
    public static synchronized void reiniciar() {
        instancia = null;
    }

    
    public Usuario login(String email, String senha) throws AbrigoException {
        usuarioLogado = usuarios.autenticar(email, senha);
        executarRotinasAutomaticas();
        return usuarioLogado;
    }

    public void logout() {
        usuarioLogado = null;
    }

    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public boolean isLogado() {
        return usuarioLogado != null;
    }

   
    public int executarRotinasAutomaticas() {
        return vacinas.verificarVencimentos() + eventos.verificarProximosEventos();
    }
// ---------------------------------------------------------------- serviços

    public NotificacaoService notificacoes() {
        return notificacoes;
    }

    public UsuarioService usuarios() {
        return usuarios;
    }

    public AnimalService animais() {
        return animais;
    }

    public SaudeService saude() {
        return saude;
    }

    public VacinaService vacinas() {
        return vacinas;
    }

    public MedicamentoService medicamentos() {
        return medicamentos;
    }

    public CompatibilidadeService compatibilidade() {
        return compatibilidade;
    }

    public AdocaoService adocoes() {
        return adocoes;
    }

    public EventoService eventos() {
        return eventos;
    }

    public AtividadeService atividades() {
        return atividades;
    }

    public RelatorioService relatorios() {
        return relatorios;
    }

    public AbrigoService abrigo() {
        return abrigo;
    }
}
