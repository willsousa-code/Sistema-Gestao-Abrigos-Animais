package br.ufc.crateus.abrigo.service;

import br.ufc.crateus.abrigo.exception.AbrigoException;
import br.ufc.crateus.abrigo.exception.DadosObrigatoriosException;
import br.ufc.crateus.abrigo.exception.VacinacaoDuplicadaException;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.animal.StatusAdocao;
import br.ufc.crateus.abrigo.model.notificacao.TipoNotificacao;
import br.ufc.crateus.abrigo.model.saude.Vacina;
import br.ufc.crateus.abrigo.model.usuario.Permissao;
import br.ufc.crateus.abrigo.model.usuario.TipoUsuario;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.model.usuario.Veterinario;
import br.ufc.crateus.abrigo.repository.VacinaRepository;
import br.ufc.crateus.abrigo.util.Constantes;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.util.Validador;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class VacinaService {

    private final VacinaRepository vacinas;
    private final AnimalService animalService;
    private final NotificacaoService notificacoes;

    public VacinaService(VacinaRepository vacinas, AnimalService animalService, NotificacaoService notificacoes) {
        this.vacinas = vacinas;
        this.animalService = animalService;
        this.notificacoes = notificacoes;
    }

   
    public Vacina registrar(Usuario executor, int animalId, String nomeVacina, LocalDate dataAplicacao,
                            LocalDate dataProximaDose, String lote, String fabricante, String observacoes)
            throws AbrigoException {
        Veterinario vet = ControleAcesso.exigir(executor, Permissao.ALTERAR_INFO_MEDICA, Veterinario.class);
        Animal animal = animalService.buscar(animalId);
        String nome = Validador.obrigatorio(nomeVacina, "Nome da vacina");
        Validador.obrigatorio(dataAplicacao, "Data de aplicação");
        if (dataAplicacao.isAfter(LocalDate.now())) {
            throw new DadosObrigatoriosException("Data de aplicação (não pode estar no futuro)");
        }
        if (dataProximaDose != null && !dataProximaDose.isAfter(dataAplicacao)) {
            throw new DadosObrigatoriosException("Próxima dose (deve ser posterior à aplicação)");
        }
        if (vacinas.existeVacinacao(animal, nome, dataAplicacao)) {
            throw new VacinacaoDuplicadaException(nome, animal.getNome(), DataUtil.formatar(dataAplicacao));
        }
        Vacina vacina = new Vacina(animal, vet, nome, dataAplicacao, dataProximaDose, lote, fabricante, observacoes);
        vacinas.salvar(vacina);
        notificacoes.notificarUsuario(animal.getVoluntarioResponsavel(), "Vacina registrada",
                animal.getNome() + " recebeu a vacina " + nome + ".", TipoNotificacao.VACINA);
        return vacina;
    }

    public List<Vacina> listarPorAnimal(Usuario executor, int animalId) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.CONSULTAR_HISTORICO_MEDICO);
        return vacinas.listarPorAnimal(animalService.buscar(animalId));
    }

    public List<Vacina> listarTodas(Usuario executor) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.CONSULTAR_HISTORICO_MEDICO);
        List<Vacina> lista = vacinas.listarTodos();
        lista.sort(Comparator.comparing(Vacina::getDataAplicacao).reversed());
        return lista;
    }

   
    public List<Vacina> listarProximasDoVencimento(int dias) {
        List<Vacina> lista = vacinas.filtrar(v -> (v.isProximaDoVencimento(dias) || v.isVencida())
                && v.getAnimal().getStatusAdocao() != StatusAdocao.ADOTADO
                && !substituida(v));
        lista.sort(Comparator.comparing(Vacina::getDataProximaDose));
        return lista;
    }

    private boolean substituida(Vacina vacina) {
        return vacinas.listarPorAnimal(vacina.getAnimal()).stream()
                .anyMatch(outra -> outra.getNome().equalsIgnoreCase(vacina.getNome())
                        && outra.getDataAplicacao().isAfter(vacina.getDataAplicacao()));
    }

    
    public int verificarVencimentos() {
        int emitidos = 0;
        for (Vacina vacina : listarProximasDoVencimento(Constantes.DIAS_ALERTA_VACINA)) {
            if (vacina.isAlertaEmitido()) {
                continue;
            }
            String situacao = vacina.isVencida() ? "venceu em " : "vence em ";
            String texto = "O reforço da vacina " + vacina.getNome() + " de " + vacina.getAnimal().getNome()
                    + " " + situacao + DataUtil.formatar(vacina.getDataProximaDose()) + ".";
            notificacoes.notificarPerfil(TipoUsuario.VETERINARIO, "Vacina próxima do vencimento", texto,
                    TipoNotificacao.VACINA);
            notificacoes.notificarPerfil(TipoUsuario.ADMINISTRADOR, "Vacina próxima do vencimento", texto,
                    TipoNotificacao.VACINA);
            notificacoes.notificarUsuario(vacina.getAnimal().getVoluntarioResponsavel(),
                    "Vacina próxima do vencimento", texto, TipoNotificacao.VACINA);
            vacina.marcarAlertaEmitido();
            emitidos++;
        }
        return emitidos;
    }
}
