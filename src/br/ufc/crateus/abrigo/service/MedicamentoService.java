package br.ufc.crateus.abrigo.service;

import br.ufc.crateus.abrigo.exception.AbrigoException;
import br.ufc.crateus.abrigo.exception.DadosObrigatoriosException;
import br.ufc.crateus.abrigo.exception.EntidadeNaoEncontradaException;
import br.ufc.crateus.abrigo.exception.SolicitacaoInvalidaException;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.saude.Medicamento;
import br.ufc.crateus.abrigo.model.usuario.Permissao;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.model.usuario.Veterinario;
import br.ufc.crateus.abrigo.repository.MedicamentoRepository;
import br.ufc.crateus.abrigo.util.Validador;

import java.time.LocalDate;
import java.util.List;


public class MedicamentoService {

    private final MedicamentoRepository medicamentos;
    private final AnimalService animalService;

    public MedicamentoService(MedicamentoRepository medicamentos, AnimalService animalService) {
        this.medicamentos = medicamentos;
        this.animalService = animalService;
    }

    public Medicamento registrar(Usuario executor, int animalId, String nome, String dosagem, String frequencia,
                                 String via, LocalDate inicio, LocalDate fim, String observacoes)
            throws AbrigoException {
        Veterinario vet = ControleAcesso.exigir(executor, Permissao.ALTERAR_INFO_MEDICA, Veterinario.class);
        Animal animal = animalService.buscar(animalId);
        Validador.obrigatorios("Medicamento", nome, "Dosagem", dosagem, "Frequência", frequencia);
        Validador.obrigatorio(inicio, "Data de início");
        if (fim != null && fim.isBefore(inicio)) {
            throw new DadosObrigatoriosException("Data de término (deve ser após o início)");
        }
        boolean duplicado = medicamentos.listarPorAnimal(animal).stream()
                .anyMatch(m -> m.isEmUso() && m.getNome().equalsIgnoreCase(nome.trim()));
        if (duplicado) {
            throw new SolicitacaoInvalidaException(animal.getNome() + " já está usando " + nome.trim()
                    + ". Encerre a prescrição atual antes de criar outra.");
        }
        return medicamentos.salvar(new Medicamento(animal, vet, nome.trim(), dosagem.trim(), frequencia.trim(),
                via, inicio, fim, observacoes));
    }

    public void encerrar(Usuario executor, int medicamentoId) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.ALTERAR_INFO_MEDICA);
        Medicamento medicamento = medicamentos.buscarPorId(medicamentoId)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Medicamento", medicamentoId));
        if (!medicamento.isEmUso()) {
            throw new SolicitacaoInvalidaException("Esta prescrição não está em uso.");
        }
        medicamento.encerrar();
    }

    public List<Medicamento> listarEmUso(Usuario executor) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.CONSULTAR_HISTORICO_MEDICO);
        return medicamentos.listarEmUso();
    }

    public List<Medicamento> listarPorAnimal(Usuario executor, int animalId) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.CONSULTAR_HISTORICO_MEDICO);
        return medicamentos.listarPorAnimal(animalService.buscar(animalId));
    }
}
