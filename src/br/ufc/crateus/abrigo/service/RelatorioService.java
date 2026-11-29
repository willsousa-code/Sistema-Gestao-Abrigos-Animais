package br.ufc.crateus.abrigo.service;

import br.ufc.crateus.abrigo.exception.AbrigoException;
import br.ufc.crateus.abrigo.model.adocao.Adocao;
import br.ufc.crateus.abrigo.model.adocao.SolicitacaoAdocao;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.animal.EstadoSaude;
import br.ufc.crateus.abrigo.model.animal.Especie;
import br.ufc.crateus.abrigo.model.animal.StatusAdocao;
import br.ufc.crateus.abrigo.model.atividade.StatusAtividade;
import br.ufc.crateus.abrigo.model.relatorio.Estatisticas;
import br.ufc.crateus.abrigo.model.relatorio.Relatorio;
import br.ufc.crateus.abrigo.model.relatorio.RelatorioAdocoesRealizadas;
import br.ufc.crateus.abrigo.model.relatorio.RelatorioAnimaisEmTratamento;
import br.ufc.crateus.abrigo.model.relatorio.RelatorioAnimaisResgatados;
import br.ufc.crateus.abrigo.model.relatorio.RelatorioEspeciesResgatadas;
import br.ufc.crateus.abrigo.model.relatorio.RelatorioEventosRealizados;
import br.ufc.crateus.abrigo.model.relatorio.RelatorioGeralSaude;
import br.ufc.crateus.abrigo.model.relatorio.RelatorioSaudeAnimal;
import br.ufc.crateus.abrigo.model.relatorio.RelatorioTaxaAdocaoMensal;
import br.ufc.crateus.abrigo.model.relatorio.RelatorioVoluntariosAtivos;
import br.ufc.crateus.abrigo.model.usuario.Permissao;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.model.usuario.Veterinario;
import br.ufc.crateus.abrigo.model.usuario.Voluntario;
import br.ufc.crateus.abrigo.repository.BancoDeDados;
import br.ufc.crateus.abrigo.util.Constantes;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class RelatorioService {

    private static final int MESES_HISTORICO = 6;

    private final BancoDeDados db;
    private final SaudeService saudeService;
    private final AtividadeService atividadeService;
    private final VacinaService vacinaService;

    public RelatorioService(BancoDeDados db, SaudeService saudeService, AtividadeService atividadeService,
                            VacinaService vacinaService) {
        this.db = db;
        this.saudeService = saudeService;
        this.atividadeService = atividadeService;
        this.vacinaService = vacinaService;
    }

    
    public Relatorio gerar(Usuario executor, TipoRelatorio tipo) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.VER_RELATORIOS);
        String responsavel = executor.getNome();
        List<Animal> animais = db.getAnimais().listarTodos();
        return switch (tipo) {
            case ANIMAIS_RESGATADOS -> new RelatorioAnimaisResgatados(animais, responsavel);
            case ADOCOES_REALIZADAS -> new RelatorioAdocoesRealizadas(db.getAdocoes().listarTodos(), responsavel);
            case ANIMAIS_EM_TRATAMENTO -> new RelatorioAnimaisEmTratamento(db.getAnimais().listarEmTratamento(),
                    db.getTratamentos().listarAtivos(), responsavel);
            case VOLUNTARIOS_ATIVOS -> new RelatorioVoluntariosAtivos(db.getUsuarios().listar(Voluntario.class),
                    atividadeService.listarTodasInscricoes(), responsavel);
            case EVENTOS_REALIZADOS -> new RelatorioEventosRealizados(db.getEventos().listarTodos(), responsavel);
            case ESPECIES_RESGATADAS -> new RelatorioEspeciesResgatadas(animais, responsavel);
            case TAXA_ADOCAO_MENSAL -> new RelatorioTaxaAdocaoMensal(animais, db.getAdocoes().listarTodos(),
                    MESES_HISTORICO, responsavel);
        };
    }

    
    public Relatorio gerarRelatorioSaude(Usuario executor, int animalId) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.EMITIR_RELATORIO_SAUDE);
        return new RelatorioSaudeAnimal(saudeService.obterHistorico(executor, animalId), executor.getNome());
    }

    
    public Relatorio gerarRelatorioGeralSaude(Usuario executor) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.EMITIR_RELATORIO_SAUDE);
        List<Animal> noAbrigo = db.getAnimais().filtrar(a -> a.getStatusAdocao() != StatusAdocao.ADOTADO);
        return new RelatorioGeralSaude(noAbrigo, db.getTratamentos().listarAtivos(), db.getMedicamentos().listarEmUso(),
                vacinaService.listarProximasDoVencimento(Constantes.DIAS_ALERTA_VACINA),
                db.getConsultas().listarAgendadas(), executor.getNome());
    }

   
    public Estatisticas obterEstatisticas(Usuario executor) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.VER_ESTATISTICAS);
        List<Animal> animais = db.getAnimais().listarTodos();
        List<Adocao> adocoes = db.getAdocoes().listarTodos();

        Map<Especie, Integer> porEspecie = new EnumMap<>(Especie.class);
        for (Especie especie : Especie.values()) {
            porEspecie.put(especie, 0);
        }
        animais.forEach(a -> porEspecie.merge(a.getEspecie(), 1, Integer::sum));

        Map<YearMonth, Integer> adocoesPorMes = new LinkedHashMap<>();
        Map<YearMonth, Double> taxaMensal = new LinkedHashMap<>();
        YearMonth atual = YearMonth.now();
        for (int i = MESES_HISTORICO - 1; i >= 0; i--) {
            YearMonth mes = atual.minusMonths(i);
            adocoesPorMes.put(mes, RelatorioTaxaAdocaoMensal.adocoesNoMes(mes, adocoes));
            taxaMensal.put(mes, RelatorioTaxaAdocaoMensal.calcularTaxa(mes, animais, adocoes));
        }

        return new Estatisticas(
                animais.size(),
                (int) animais.stream().filter(a -> a.getStatusAdocao() == StatusAdocao.ADOTADO).count(),
                (int) animais.stream().filter(Animal::isDisponivelParaAdocao).count(),
                (int) animais.stream().filter(a -> a.getEstadoSaude().isEmTratamento()).count(),
                (int) animais.stream().filter(a -> a.getEstadoSaude() == EstadoSaude.CRITICO).count(),
                (int) db.getUsuarios().listar(Voluntario.class).stream().filter(Usuario::isAtivo).count(),
                (int) db.getUsuarios().listar(Veterinario.class).stream().filter(Usuario::isAtivo).count(),
                adocoes.size(),
                (int) adocoes.stream().filter(Adocao::isDevolvida).count(),
                db.getEventos().listarPorStatus(StatusAtividade.REALIZADA).size(),
                (int) db.getSolicitacoes().listarTodos().stream().filter(SolicitacaoAdocao::isPendente).count(),
                porEspecie, adocoesPorMes, taxaMensal);
    }

    
    public Path exportar(Relatorio relatorio, Path destino) throws IOException {
        return Files.writeString(destino, relatorio.gerar(), StandardCharsets.UTF_8);
    }
}
