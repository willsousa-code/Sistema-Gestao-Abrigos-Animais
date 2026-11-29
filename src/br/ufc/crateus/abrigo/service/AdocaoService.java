package br.ufc.crateus.abrigo.service;

import br.ufc.crateus.abrigo.exception.AbrigoException;
import br.ufc.crateus.abrigo.exception.AnimalIndisponivelException;
import br.ufc.crateus.abrigo.exception.EntidadeNaoEncontradaException;
import br.ufc.crateus.abrigo.exception.PermissaoNegadaException;
import br.ufc.crateus.abrigo.exception.SolicitacaoInvalidaException;
import br.ufc.crateus.abrigo.exception.TratamentoCriticoException;
import br.ufc.crateus.abrigo.model.adocao.Adocao;
import br.ufc.crateus.abrigo.model.adocao.Candidato;
import br.ufc.crateus.abrigo.model.adocao.SolicitacaoAdocao;
import br.ufc.crateus.abrigo.model.adocao.StatusSolicitacao;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.animal.EstadoSaude;
import br.ufc.crateus.abrigo.model.animal.StatusAdocao;
import br.ufc.crateus.abrigo.model.notificacao.TipoNotificacao;
import br.ufc.crateus.abrigo.model.usuario.Administrador;
import br.ufc.crateus.abrigo.model.usuario.Permissao;
import br.ufc.crateus.abrigo.model.usuario.TipoUsuario; 
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.model.usuario.Voluntario;
import br.ufc.crateus.abrigo.repository.BancoDeDados;
import br.ufc.crateus.abrigo.util.Constantes;
import br.ufc.crateus.abrigo.util.Validador;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;


public class AdocaoService {

    private final BancoDeDados db;
    private final AnimalService animalService;
    private final CompatibilidadeService compatibilidade;
    private final NotificacaoService notificacoes;

    public AdocaoService(BancoDeDados db, AnimalService animalService, CompatibilidadeService compatibilidade,
                         NotificacaoService notificacoes) {
        this.db = db;
        this.animalService = animalService;
        this.compatibilidade = compatibilidade;
        this.notificacoes = notificacoes;
    }

    
    public Candidato cadastrarCandidato(Usuario executor, DadosCandidato dados) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.GERENCIAR_CANDIDATOS);
        validarCandidato(dados);
        Candidato candidato = new Candidato(dados.getNome().trim(), dados.getEmail(), dados.getTelefone().trim(),
                dados.getCidade(), dados.getTipoMoradia());
        aplicarPerfil(candidato, dados);
        return db.getCandidatos().salvar(candidato);
    }

    
    public Candidato salvarPerfilAdotante(Usuario executor, DadosCandidato dados) throws AbrigoException {
        Voluntario voluntario = ControleAcesso.exigir(executor, Permissao.SOLICITAR_ADOCAO, Voluntario.class);
        dados.setNome(voluntario.getNome()).setEmail(voluntario.getEmail());
        if (dados.getTelefone() == null || dados.getTelefone().isBlank()) {
            dados.setTelefone(voluntario.getTelefone());
        }
        validarCandidato(dados);
        Optional<Candidato> existente = db.getCandidatos().buscarPorVoluntario(voluntario);
        Candidato candidato;
        if (existente.isPresent()) {
            candidato = existente.get();
            candidato.setTelefone(dados.getTelefone().trim());
            candidato.setCidade(dados.getCidade());
            candidato.setTipoMoradia(dados.getTipoMoradia());
        } else {
            candidato = new Candidato(voluntario.getNome(), voluntario.getEmail(), dados.getTelefone().trim(),
                    dados.getCidade(), dados.getTipoMoradia());
            candidato.setUsuarioVinculado(voluntario);
            db.getCandidatos().salvar(candidato);
        }
        aplicarPerfil(candidato, dados);
        return candidato;
    }

    public Optional<Candidato> obterPerfilAdotante(Voluntario voluntario) {
        return db.getCandidatos().buscarPorVoluntario(voluntario);
    }

    private void validarCandidato(DadosCandidato dados) throws AbrigoException {
        Validador.obrigatorios("Nome", dados.getNome(), "Telefone", dados.getTelefone(), "Cidade", dados.getCidade());
        Validador.obrigatorio(dados.getTipoMoradia(), "Tipo de moradia");
        if (dados.getEmail() != null && !dados.getEmail().isBlank()) {
            dados.setEmail(Validador.email(dados.getEmail()));
        }
    }

    private void aplicarPerfil(Candidato candidato, DadosCandidato dados) {
        candidato.definirPerfil(dados.isPossuiOutrosAnimais(), dados.isTemCriancas(), dados.isExperiencia(),
                dados.isAceitaAnimalEmTratamento(), dados.getEspeciePreferida(), dados.getPortePreferido());
    }

    public List<Candidato> listarCandidatos(Usuario executor) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.GERENCIAR_CANDIDATOS);
        return db.getCandidatos().listarTodos();
    }

    public Candidato buscarCandidato(int id) throws EntidadeNaoEncontradaException {
        return db.getCandidatos().buscarPorId(id).orElseThrow(() -> new EntidadeNaoEncontradaException("Candidato", id));
    }

    
    
    public SolicitacaoAdocao solicitar(Usuario executor, int animalId, int candidatoId, String motivo)
            throws AbrigoException {
        ControleAcesso.exigirAlguma(executor, Permissao.SOLICITAR_ADOCAO, Permissao.GERENCIAR_CANDIDATOS);
        Animal animal = animalService.buscar(animalId);
        Candidato candidato = buscarCandidato(candidatoId);

        if (executor instanceof Voluntario voluntario && !voluntario.equals(candidato.getUsuarioVinculado())) {
            throw new PermissaoNegadaException("Voluntários só podem solicitar adoções em nome próprio.");
        }
        if (animal.getStatusAdocao() == StatusAdocao.ADOTADO) {
            throw new AnimalIndisponivelException(animal.getNome(), "já adotado");
        }
        if (animal.getEstadoSaude() == EstadoSaude.CRITICO) {
            throw new AnimalIndisponivelException(animal.getNome(), "em tratamento crítico");
        }
        if (!animal.getStatusAdocao().aceitaSolicitacao()) {
            throw new AnimalIndisponivelException(animal.getNome(), animal.getStatusAdocao().getDescricao());
        }
        boolean duplicada = db.getSolicitacoes().listarPendentesDoAnimal(animal).stream()
                .anyMatch(s -> s.getCandidato().equals(candidato));
        if (duplicada) {
            throw new SolicitacaoInvalidaException(candidato.getNome()
                    + " já possui uma solicitação pendente para " + animal.getNome() + ".");
        }
        long pendentes = db.getSolicitacoes().listarPorCandidato(candidato).stream()
                .filter(SolicitacaoAdocao::isPendente).count();
        if (pendentes >= Constantes.MAX_SOLICITACOES_PENDENTES) {
            throw new SolicitacaoInvalidaException("Limite de " + Constantes.MAX_SOLICITACOES_PENDENTES
                    + " solicitações pendentes por candidato atingido.");
        }
        Validador.obrigatorio(motivo, "Motivo da adoção");

        int pontuacao = compatibilidade.calcular(candidato, animal).getPontuacao();
        SolicitacaoAdocao solicitacao = new SolicitacaoAdocao(animal, candidato, motivo.trim(), pontuacao);
        db.getSolicitacoes().salvar(solicitacao);
        if (animal.getStatusAdocao() == StatusAdocao.DISPONIVEL) {
            animal.alterarStatusAdocao(StatusAdocao.EM_PROCESSO);
        }

        notificacoes.notificarPerfil(TipoUsuario.ADMINISTRADOR, "Nova solicitação de adoção",
                candidato.getNome() + " solicitou a adoção de " + animal.getNome()
                        + " (compatibilidade " + pontuacao + "%).", TipoNotificacao.ADOCAO);
        notificacoes.notificarUsuario(candidato.getUsuarioVinculado(), "Solicitação de adoção registrada",
                "Recebemos o seu pedido para adotar " + animal.getNome() + ". Aguarde a análise da equipe.",
                TipoNotificacao.ADOCAO);
        return solicitacao;
    }

   

   
    public Adocao aprovar(Usuario executor, int solicitacaoId, String justificativa) throws AbrigoException {
        Administrador admin = ControleAcesso.exigir(executor, Permissao.APROVAR_ADOCAO, Administrador.class);
        SolicitacaoAdocao solicitacao = buscarSolicitacao(solicitacaoId);
        exigirPendente(solicitacao);
        Animal animal = solicitacao.getAnimal();
        if (animal.getStatusAdocao() == StatusAdocao.ADOTADO) {
            throw new AnimalIndisponivelException(animal.getNome(), "já adotado");
        }
        if (animal.getEstadoSaude() == EstadoSaude.CRITICO) {
            throw new TratamentoCriticoException(animal.getNome());
        }
        if (!animal.getStatusAdocao().aceitaSolicitacao()) {
            throw new AnimalIndisponivelException(animal.getNome(), animal.getStatusAdocao().getDescricao());
        }

        String texto = justificativa == null || justificativa.isBlank() ? "Adoção aprovada." : justificativa.trim();
        solicitacao.aprovar(admin, texto);
        Adocao adocao = db.getAdocoes().salvar(new Adocao(solicitacao, admin, LocalDate.now()));
        animal.alterarStatusAdocao(StatusAdocao.ADOTADO);

        
        for (SolicitacaoAdocao outra : db.getSolicitacoes().listarPendentesDoAnimal(animal)) {
            outra.rejeitar(admin, "Animal adotado por outro candidato.");
            notificacoes.notificarUsuario(outra.getCandidato().getUsuarioVinculado(),
                    "Solicitação de adoção não aprovada",
                    animal.getNome() + " foi adotado(a) por outro candidato.", TipoNotificacao.ADOCAO);
        }
        notificacoes.notificarUsuario(solicitacao.getCandidato().getUsuarioVinculado(),
                "Sua solicitação de adoção foi aprovada",
                "Parabéns! A adoção de " + animal.getNome() + " foi aprovada. " + texto, TipoNotificacao.ADOCAO);
        notificacoes.notificarTodos("Mais um final feliz!",
                animal.getNome() + " foi adotado(a) e ganhou um novo lar.", TipoNotificacao.ADOCAO);
        return adocao;
    }

    public void rejeitar(Usuario executor, int solicitacaoId, String justificativa) throws AbrigoException {
        Administrador admin = ControleAcesso.exigir(executor, Permissao.APROVAR_ADOCAO, Administrador.class);
        SolicitacaoAdocao solicitacao = buscarSolicitacao(solicitacaoId);
        exigirPendente(solicitacao);
        Validador.obrigatorio(justificativa, "Justificativa da rejeição");
        solicitacao.rejeitar(admin, justificativa.trim());
        liberarAnimalSemPendencias(solicitacao.getAnimal());
        notificacoes.notificarUsuario(solicitacao.getCandidato().getUsuarioVinculado(),
                "Solicitação de adoção não aprovada",
                "Sua solicitação para " + solicitacao.getAnimal().getNome() + " foi rejeitada. Motivo: "
                        + justificativa.trim(), TipoNotificacao.ADOCAO);
    }

    public void cancelar(Usuario executor, int solicitacaoId) throws AbrigoException {
        ControleAcesso.exigirLogin(executor);
        SolicitacaoAdocao solicitacao = buscarSolicitacao(solicitacaoId);
        boolean dono = executor.equals(solicitacao.getCandidato().getUsuarioVinculado());
        if (!dono && !executor.possuiPermissao(Permissao.APROVAR_ADOCAO)) {
            throw new PermissaoNegadaException("Você só pode cancelar as suas próprias solicitações.");
        }
        exigirPendente(solicitacao);
        solicitacao.cancelar();
        liberarAnimalSemPendencias(solicitacao.getAnimal());
    }

    private void liberarAnimalSemPendencias(Animal animal) throws AbrigoException {
        if (animal.getStatusAdocao() == StatusAdocao.EM_PROCESSO
                && db.getSolicitacoes().listarPendentesDoAnimal(animal).isEmpty()) {
            animal.alterarStatusAdocao(StatusAdocao.DISPONIVEL);
        }
    }

    private void exigirPendente(SolicitacaoAdocao solicitacao) throws SolicitacaoInvalidaException {
        if (!solicitacao.isPendente()) {
            throw new SolicitacaoInvalidaException("A solicitação #" + solicitacao.getId() + " já foi "
                    + solicitacao.getStatus().getDescricao().toLowerCase() + ".");
        }
    }

    
    
    public void registrarDevolucao(Usuario executor, int adocaoId, String motivo) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.APROVAR_ADOCAO);
        Adocao adocao = db.getAdocoes().buscarPorId(adocaoId)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Adoção", adocaoId));
        if (adocao.isDevolvida()) {
            throw new SolicitacaoInvalidaException("A devolução desta adoção já foi registrada.");
        }
        Validador.obrigatorio(motivo, "Motivo da devolução");
        adocao.registrarDevolucao(motivo.trim(), LocalDate.now());
        Animal animal = adocao.getAnimal();
        animal.alterarStatusAdocao(animal.getEstadoSaude() == EstadoSaude.CRITICO
                ? StatusAdocao.INDISPONIVEL : StatusAdocao.DISPONIVEL);
        notificacoes.notificarPerfil(TipoUsuario.VETERINARIO, "Animal devolvido ao abrigo",
                animal.getNome() + " foi devolvido(a) e precisa de avaliação veterinária.", TipoNotificacao.ADOCAO);
    }

    
    public SolicitacaoAdocao buscarSolicitacao(int id) throws EntidadeNaoEncontradaException {
        return db.getSolicitacoes().buscarPorId(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Solicitação", id));
    }

   
    public List<SolicitacaoAdocao> listarSolicitacoes(Usuario executor, StatusSolicitacao status)
            throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.APROVAR_ADOCAO);
        List<SolicitacaoAdocao> lista = status == null ? db.getSolicitacoes().listarTodos()
                : db.getSolicitacoes().listarPorStatus(status);
        lista.sort(Comparator.comparing(SolicitacaoAdocao::getDataSolicitacao).reversed());
        return lista;
    }

    public List<SolicitacaoAdocao> minhasSolicitacoes(Usuario executor) throws AbrigoException {
        Voluntario voluntario = ControleAcesso.exigir(executor, Permissao.SOLICITAR_ADOCAO, Voluntario.class);
        return db.getCandidatos().buscarPorVoluntario(voluntario)
                .map(c -> {
                    List<SolicitacaoAdocao> lista = db.getSolicitacoes().listarPorCandidato(c);
                    lista.sort(Comparator.comparing(SolicitacaoAdocao::getDataSolicitacao).reversed());
                    return lista;
                })
                .orElse(List.of());
    }

    public List<Adocao> historicoAdocoes(Usuario executor) throws AbrigoException {
        ControleAcesso.exigirAlguma(executor, Permissao.APROVAR_ADOCAO, Permissao.VER_RELATORIOS);
        List<Adocao> lista = db.getAdocoes().listarTodos();
        lista.sort(Comparator.comparing(Adocao::getDataAdocao).reversed());
        return lista;
    }
}
