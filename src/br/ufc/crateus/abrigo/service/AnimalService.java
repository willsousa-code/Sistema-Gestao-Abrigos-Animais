package br.ufc.crateus.abrigo.service;

import br.ufc.crateus.abrigo.exception.AbrigoException;
import br.ufc.crateus.abrigo.exception.DadosObrigatoriosException;
import br.ufc.crateus.abrigo.exception.EntidadeNaoEncontradaException;
import br.ufc.crateus.abrigo.exception.RegistroProtegidoException;
import br.ufc.crateus.abrigo.exception.SolicitacaoInvalidaException;
import br.ufc.crateus.abrigo.interfaces.Filtro;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.animal.Especie;
import br.ufc.crateus.abrigo.model.animal.EstadoSaude;
import br.ufc.crateus.abrigo.model.animal.Porte;
import br.ufc.crateus.abrigo.model.animal.StatusAdocao;
import br.ufc.crateus.abrigo.model.notificacao.TipoNotificacao;
import br.ufc.crateus.abrigo.model.usuario.Permissao;
import br.ufc.crateus.abrigo.model.usuario.TipoUsuario;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.model.usuario.Voluntario;
import br.ufc.crateus.abrigo.repository.AnimalRepository;
import br.ufc.crateus.abrigo.repository.BancoDeDados;
import br.ufc.crateus.abrigo.util.Validador;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;


public class AnimalService {

    private static final int IDADE_MAXIMA = 40;

    private final BancoDeDados db;
    private final AnimalRepository animais;
    private final NotificacaoService notificacoes;

    public AnimalService(BancoDeDados db, NotificacaoService notificacoes) {
        this.db = db;
        this.animais = db.getAnimais();
        this.notificacoes = notificacoes;
    }

    
    public Animal cadastrar(Usuario executor, DadosAnimal dados) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.CADASTRAR_ANIMAL);
        int idade = validar(dados);
        Validador.obrigatorio(dados.getEstadoSaude(), "Estado de saúde");

        Animal animal = new Animal(dados.getNome().trim(), dados.getEspecie(), dados.getRaca().trim(), idade,
                dados.getPorte(), dados.getEstadoSaude(),
                dados.getDescricaoSaude() == null || dados.getDescricaoSaude().isBlank()
                        ? dados.getEstadoSaude().getDescricao() : dados.getDescricaoSaude().trim(),
                dados.getDataResgate());
        aplicarDadosGerais(animal, dados);
        animais.salvar(animal);

        if (animal.isDisponivelParaAdocao()) {
            notificacoes.notificarTodos("Novo animal disponível para adoção",
                    animal.getNome() + " (" + animal.getEspecie() + ", " + animal.getRaca() + ", "
                            + animal.getIdadeFormatada() + ") chegou ao abrigo e já pode ser adotado(a)!",
                    TipoNotificacao.NOVO_ANIMAL);
        } else {
            notificacoes.notificarTodos("Novo animal resgatado",
                    animal.getNome() + " foi resgatado(a) e está aos cuidados da equipe ("
                            + animal.getEstadoSaude() + ").", TipoNotificacao.NOVO_ANIMAL);
        }
        if (animal.getEstadoSaude() == EstadoSaude.CRITICO) {
            notificacoes.notificarPerfil(TipoUsuario.VETERINARIO, "Animal em estado crítico",
                    animal.getNome() + " chegou em estado crítico e precisa de atendimento.", TipoNotificacao.SAUDE);
        }
        return animal;
    }

    
    public Animal editar(Usuario executor, int animalId, DadosAnimal dados) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.EDITAR_ANIMAL);
        Animal animal = buscar(animalId);
        int idade = validar(dados);
        animal.setNome(dados.getNome().trim());
        animal.setEspecie(dados.getEspecie());
        animal.setRaca(dados.getRaca().trim());
        animal.setIdadeAnos(idade);
        animal.setPorte(dados.getPorte());
        animal.setDataResgate(dados.getDataResgate());
        aplicarDadosGerais(animal, dados);
        return animal;
    }

    private int validar(DadosAnimal dados) throws AbrigoException {
        Validador.obrigatorios("Nome", dados.getNome(), "Raça", dados.getRaca(), "Idade", dados.getIdade());
        Validador.obrigatorio(dados.getEspecie(), "Espécie");
        Validador.obrigatorio(dados.getPorte(), "Porte");
        Validador.obrigatorio(dados.getDataResgate(), "Data de resgate");
        int idade = Validador.inteiroNaoNegativo(dados.getIdade(), "Idade");
        if (idade > IDADE_MAXIMA) {
            throw new DadosObrigatoriosException("Idade (máximo " + IDADE_MAXIMA + " anos)");
        }
        if (dados.getDataResgate().isAfter(LocalDate.now())) {
            throw new DadosObrigatoriosException("Data de resgate (não pode estar no futuro)");
        }
        return idade;
    }

    private void aplicarDadosGerais(Animal animal, DadosAnimal dados) {
        if (dados.getTemperamento() != null) {
            animal.setTemperamento(dados.getTemperamento());
        }
        animal.setSexo(dados.getSexo() == null || dados.getSexo().isBlank() ? "Não informado" : dados.getSexo());
        animal.setCastrado(dados.isCastrado());
        animal.setLocalResgate(dados.getLocalResgate());
        animal.setObservacoes(dados.getObservacoes());
    }

   
    public void alterarStatus(Usuario executor, int animalId, StatusAdocao novoStatus) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.EDITAR_ANIMAL);
        Animal animal = buscar(animalId);
        Validador.obrigatorio(novoStatus, "Status");
        if (novoStatus == StatusAdocao.ADOTADO || novoStatus == StatusAdocao.EM_PROCESSO) {
            throw new SolicitacaoInvalidaException(
                    "Os status \"Em processo\" e \"Adotado\" são definidos automaticamente pelo processo de adoção.");
        }
        if (animal.getStatusAdocao() == StatusAdocao.ADOTADO) {
            throw new SolicitacaoInvalidaException(animal.getNome()
                    + " já foi adotado(a). Para devolvê-lo(a) ao abrigo, registre a devolução em Adoções.");
        }
        boolean temPendentes = !db.getSolicitacoes().listarPendentesDoAnimal(animal).isEmpty();
        StatusAdocao statusFinal = novoStatus == StatusAdocao.DISPONIVEL && temPendentes
                ? StatusAdocao.EM_PROCESSO : novoStatus;
        animal.alterarStatusAdocao(statusFinal); // lança TratamentoCriticoException (regra 6)
        if (statusFinal == StatusAdocao.DISPONIVEL) {
            notificacoes.notificarTodos("Novo animal disponível para adoção",
                    animal.getNome() + " está disponível para adoção.", TipoNotificacao.NOVO_ANIMAL);
        }
    }

    
    public void remover(Usuario executor, int animalId) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.REMOVER_ANIMAL);
        Animal animal = buscar(animalId);
        if (animal.getStatusAdocao() == StatusAdocao.ADOTADO || db.getAdocoes().possuiHistorico(animal)) {
            throw new RegistroProtegidoException("O animal \"" + animal.getNome()
                    + "\" possui adoção registrada e não pode ser removido do histórico.");
        }
        if (!db.getSolicitacoes().listarPorAnimal(animal).isEmpty()) {
            throw new RegistroProtegidoException("O animal \"" + animal.getNome()
                    + "\" possui solicitações de adoção registradas. Marque-o como indisponível em vez de removê-lo.");
        }
        
        db.getConsultas().listarPorAnimal(animal).forEach(r -> db.getConsultas().remover(r.getId()));
        db.getVacinas().listarPorAnimal(animal).forEach(r -> db.getVacinas().remover(r.getId()));
        db.getMedicamentos().listarPorAnimal(animal).forEach(r -> db.getMedicamentos().remover(r.getId()));
        db.getTratamentos().listarPorAnimal(animal).forEach(r -> db.getTratamentos().remover(r.getId()));
        db.getCirurgias().listarPorAnimal(animal).forEach(r -> db.getCirurgias().remover(r.getId()));
        db.getAtividades().listarTodos().stream()
                .filter(a -> animal.equals(a.getAnimal()))
                .forEach(a -> a.setAnimal(null));
        animais.remover(animalId);
    }

   

    public void definirResponsavel(Usuario executor, int animalId, Voluntario voluntario) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.EDITAR_ANIMAL);
        Animal animal = buscar(animalId);
        animal.setVoluntarioResponsavel(voluntario);
        if (voluntario != null) {
            notificacoes.notificarUsuario(voluntario, "Novo animal sob sua responsabilidade",
                    "Você agora acompanha " + animal.getNome() + ". Veja em \"Meus Animais\".",
                    TipoNotificacao.AVISO_GERAL);
        }
    }

   
    public Animal buscar(int id) throws EntidadeNaoEncontradaException {
        return animais.buscarPorId(id).orElseThrow(() -> new EntidadeNaoEncontradaException("Animal", id));
    }

    public List<Animal> listarTodos() {
        return ordenar(animais.listarTodos());
    }

    public List<Animal> listarDisponiveis() {
        return ordenar(animais.filtrar(Animal::isDisponivelParaAdocao));
    }

    public List<Animal> listarPorResponsavel(Voluntario voluntario) {
        return ordenar(animais.listarPorResponsavel(voluntario));
    }

    public List<Animal> listarEmTratamento() {
        return ordenar(animais.listarEmTratamento());
    }

  
    public List<Animal> pesquisar(String nome, Especie especie, String raca, Porte porte,
                                  EstadoSaude estado, StatusAdocao status, boolean somenteDisponiveis) {
        Filtro<Animal> filtro = Filtro.todos();
        if (nome != null && !nome.isBlank()) {
            String termo = nome.trim().toLowerCase();
            filtro = filtro.e(a -> a.getNome().toLowerCase().contains(termo));
        }
        if (especie != null) {
            filtro = filtro.e(a -> a.getEspecie() == especie);
        }
        if (raca != null && !raca.isBlank()) {
            String termo = raca.trim().toLowerCase();
            filtro = filtro.e(a -> a.getRaca().toLowerCase().contains(termo));
        }
        if (porte != null) {
            filtro = filtro.e(a -> a.getPorte() == porte);
        }
        if (estado != null) {
            filtro = filtro.e(a -> a.getEstadoSaude() == estado);
        }
        if (status != null) {
            filtro = filtro.e(a -> a.getStatusAdocao() == status);
        }
        if (somenteDisponiveis) {
            filtro = filtro.e(Animal::isDisponivelParaAdocao);
        }
        return ordenar(animais.filtrar(filtro));
    }

    private List<Animal> ordenar(List<Animal> lista) {
        lista.sort(Comparator.comparingInt(Animal::getId));
        return lista;
    }
}
