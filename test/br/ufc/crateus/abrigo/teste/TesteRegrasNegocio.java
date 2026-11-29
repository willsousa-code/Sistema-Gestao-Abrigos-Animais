package br.ufc.crateus.abrigo.teste;

import br.ufc.crateus.abrigo.exception.AbrigoException;
import br.ufc.crateus.abrigo.exception.AnimalIndisponivelException;
import br.ufc.crateus.abrigo.exception.AutenticacaoException;
import br.ufc.crateus.abrigo.exception.DadosObrigatoriosException;
import br.ufc.crateus.abrigo.exception.InscricaoInvalidaException;
import br.ufc.crateus.abrigo.exception.PermissaoNegadaException;
import br.ufc.crateus.abrigo.exception.RegistroProtegidoException;
import br.ufc.crateus.abrigo.exception.SolicitacaoInvalidaException;
import br.ufc.crateus.abrigo.exception.TratamentoCriticoException;
import br.ufc.crateus.abrigo.exception.VacinacaoDuplicadaException;
import br.ufc.crateus.abrigo.model.adocao.Adocao;
import br.ufc.crateus.abrigo.model.adocao.Candidato;
import br.ufc.crateus.abrigo.model.adocao.SolicitacaoAdocao;
import br.ufc.crateus.abrigo.model.adocao.StatusSolicitacao;
import br.ufc.crateus.abrigo.model.adocao.TipoMoradia;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.animal.Especie;
import br.ufc.crateus.abrigo.model.animal.EstadoSaude;
import br.ufc.crateus.abrigo.model.animal.Porte;
import br.ufc.crateus.abrigo.model.animal.StatusAdocao;
import br.ufc.crateus.abrigo.model.atividade.Atividade;
import br.ufc.crateus.abrigo.model.atividade.StatusInscricao;
import br.ufc.crateus.abrigo.model.atividade.TipoAtividade;
import br.ufc.crateus.abrigo.model.relatorio.Estatisticas;
import br.ufc.crateus.abrigo.model.saude.HistoricoMedico;
import br.ufc.crateus.abrigo.model.saude.Tratamento;
import br.ufc.crateus.abrigo.model.usuario.TipoUsuario;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.model.usuario.Voluntario;
import br.ufc.crateus.abrigo.repository.BancoDeDados;
import br.ufc.crateus.abrigo.repository.DadosIniciais;
import br.ufc.crateus.abrigo.service.DadosAnimal;
import br.ufc.crateus.abrigo.service.DadosCandidato;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.service.TipoRelatorio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Testes automáticos das regras de negócio, sem bibliotecas externas.
 * Cada teste recarrega os dados de exemplo para começar de um estado conhecido.
 * <p>
 * Execução: {@code ./testar.sh} (Linux/macOS) ou {@code testar.bat} (Windows).
 */
public class TesteRegrasNegocio {

    /** Bloco de código de teste que pode lançar exceções. */
    @FunctionalInterface
    interface Teste {
        void executar() throws Exception;
    }

    private static int aprovados;
    private static final List<String> falhas = new ArrayList<>();
    private static Sistema s;

    public static void main(String[] args) {
        System.out.println("=== Testes do Sistema de Gerenciamento de Abrigos ===\n");

        executar("Login válido, senha errada e conta desativada", TesteRegrasNegocio::testeLogin);
        executar("Cadastro de usuários e validação de campos", TesteRegrasNegocio::testeCadastroUsuarios);
        executar("Controle de usuários pelo administrador", TesteRegrasNegocio::testeGerenciarUsuarios);
        executar("Gestão de animais: cadastro, edição, pesquisa e filtros", TesteRegrasNegocio::testeGestaoAnimais);
        executar("Regra 1: animal adotado não sai do histórico", TesteRegrasNegocio::testeRegra1);
        executar("Regra 2: vacinação duplicada na mesma data", TesteRegrasNegocio::testeRegra2);
        executar("Regra 3: solicitação para animal indisponível", TesteRegrasNegocio::testeRegra3);
        executar("Regra 4: apenas veterinários alteram dados médicos", TesteRegrasNegocio::testeRegra4);
        executar("Regra 5: apenas administradores aprovam adoções", TesteRegrasNegocio::testeRegra5);
        executar("Regra 6: animal crítico não fica disponível", TesteRegrasNegocio::testeRegra6);
        executar("Fluxo de adoção do voluntário (perfil, solicitar, rejeitar, cancelar)", TesteRegrasNegocio::testeFluxoAdocao);
        executar("Devolução preserva o histórico", TesteRegrasNegocio::testeDevolucao);
        executar("Controle de saúde: consultas, tratamento, medicamento, cirurgia e histórico", TesteRegrasNegocio::testeSaude);
        executar("Eventos e inscrições de voluntários", TesteRegrasNegocio::testeEventos);
        executar("Notificações integradas e alertas automáticos", TesteRegrasNegocio::testeNotificacoes);
        executar("Relatórios e estatísticas", TesteRegrasNegocio::testeRelatorios);
        executar("Sistema inteligente de compatibilidade", TesteRegrasNegocio::testeCompatibilidade);

        System.out.println("\n--------------------------------------------------");
        System.out.printf("Aprovados: %d | Falhas: %d%n", aprovados, falhas.size());
        falhas.forEach(f -> System.out.println("  FALHOU: " + f));
        if (!falhas.isEmpty()) {
            System.exit(1);
        }
    }

    // ================================================================ infraestrutura

    private static void executar(String nome, Teste teste) {
        BancoDeDados.reiniciar();
        Sistema.reiniciar();
        DadosIniciais.carregar(BancoDeDados.getInstancia());
        s = Sistema.getInstancia();
        try {
            teste.executar();
            aprovados++;
            System.out.println("[OK]    " + nome);
        } catch (Throwable e) {
            falhas.add(nome + " -> " + e);
            System.out.println("[FALHA] " + nome + " -> " + e);
        }
    }

    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }

    private static <E extends Exception> E esperar(Class<E> tipo, Teste teste) {
        try {
            teste.executar();
        } catch (Exception e) {
            if (tipo.isInstance(e)) {
                return tipo.cast(e);
            }
            throw new AssertionError("Esperava " + tipo.getSimpleName() + " mas ocorreu " + e);
        }
        throw new AssertionError("Esperava " + tipo.getSimpleName() + ", mas nenhuma exceção foi lançada");
    }

    private static Usuario admin() throws AbrigoException {
        return s.usuarios().autenticar("admin@abrigo.org", "admin123");
    }

    private static Usuario vet() throws AbrigoException {
        return s.usuarios().autenticar("vet@abrigo.org", "vet123");
    }

    private static Usuario voluntario() throws AbrigoException {
        return s.usuarios().autenticar("voluntario@abrigo.org", "vol123");
    }

    private static Animal animal(String nome) {
        return s.animais().listarTodos().stream().filter(a -> a.getNome().equals(nome)).findFirst()
                .orElseThrow(() -> new AssertionError("Animal não encontrado: " + nome));
    }

    private static Candidato candidato(String nome) {
        return BancoDeDados.getInstancia().getCandidatos().filtrar(c -> c.getNome().equals(nome)).get(0);
    }

    // ================================================================ testes

    private static void testeLogin() throws Exception {
        Usuario u = s.login("admin@abrigo.org", "admin123");
        verificar(u.getTipo() == TipoUsuario.ADMINISTRADOR, "admin deveria logar");
        verificar(s.isLogado(), "sessão deveria estar ativa");
        s.logout();
        verificar(!s.isLogado(), "logout deveria encerrar sessão");
        esperar(AutenticacaoException.class, () -> s.login("admin@abrigo.org", "errada"));
        esperar(AutenticacaoException.class, () -> s.login("ninguem@abrigo.org", "123456"));
        esperar(AutenticacaoException.class, () -> s.login("lucas@abrigo.org", "vol123"));
        esperar(DadosObrigatoriosException.class, () -> s.login("", ""));
    }

    private static void testeCadastroUsuarios() throws Exception {
        Voluntario v = s.usuarios().cadastrarVoluntario("Teste Silva", "teste@email.com", "segredo1", "segredo1",
                "(88) 90000-0000", "Sábados", "Passeios");
        verificar(s.usuarios().autenticar("teste@email.com", "segredo1").equals(v), "novo voluntário deveria logar");
        esperar(DadosObrigatoriosException.class, () -> s.usuarios().cadastrarVoluntario("Outro", "teste@email.com",
                "segredo1", "segredo1", "1", null, null));
        esperar(DadosObrigatoriosException.class, () -> s.usuarios().cadastrarVoluntario("", "", "", "", "", null, null));
        esperar(DadosObrigatoriosException.class, () -> s.usuarios().cadastrarVeterinario("Vet", "v@e.com",
                "segredo1", "diferente", "1", "CRMV 1", null));
        esperar(DadosObrigatoriosException.class, () -> s.usuarios().cadastrarVeterinario("Vet", "v@e.com",
                "segredo1", "segredo1", "1", "", null));
        esperar(DadosObrigatoriosException.class, () -> s.usuarios().cadastrarVoluntario("X", "email-invalido",
                "segredo1", "segredo1", "1", null, null));
        // administradores só podem ser criados por outro administrador
        esperar(PermissaoNegadaException.class, () -> s.usuarios().cadastrarPeloAdministrador(voluntario(),
                TipoUsuario.ADMINISTRADOR, "Novo Admin", "na@abrigo.org", "segredo1", "1", "Diretor", null));
        Usuario novoAdmin = s.usuarios().cadastrarPeloAdministrador(admin(), TipoUsuario.ADMINISTRADOR,
                "Novo Admin", "na@abrigo.org", "segredo1", "1", "Diretor", null);
        verificar(novoAdmin.getTipo() == TipoUsuario.ADMINISTRADOR, "admin deveria ser criado");
    }

    private static void testeGerenciarUsuarios() throws Exception {
        Usuario admin = admin();
        esperar(PermissaoNegadaException.class, () -> s.usuarios().alterarStatus(admin, admin.getId(), false));
        Usuario carlos = voluntario();
        esperar(RegistroProtegidoException.class, () -> s.usuarios().remover(admin, carlos.getId()));
        s.usuarios().alterarStatus(admin, carlos.getId(), false);
        esperar(AutenticacaoException.class, () -> s.usuarios().autenticar("voluntario@abrigo.org", "vol123"));
        esperar(PermissaoNegadaException.class, () -> s.usuarios().listarTodos(vet()));
        Voluntario semHistorico = s.usuarios().cadastrarVoluntario("Sem Hist", "sh@e.com", "segredo1", "segredo1",
                "1", null, null);
        s.usuarios().remover(admin, semHistorico.getId());
        esperar(AutenticacaoException.class, () -> s.usuarios().autenticar("sh@e.com", "segredo1"));
    }

    private static void testeGestaoAnimais() throws Exception {
        Usuario admin = admin();
        DadosAnimal dados = new DadosAnimal().setNome("Fumaça").setEspecie(Especie.GATO).setRaca("SRD")
                .setIdade("1").setPorte(Porte.PEQUENO).setEstadoSaude(EstadoSaude.SAUDAVEL)
                .setDataResgate(LocalDate.now());
        Animal novo = s.animais().cadastrar(admin, dados);
        verificar(novo.getStatusAdocao() == StatusAdocao.DISPONIVEL, "novo animal saudável deveria estar disponível");
        esperar(PermissaoNegadaException.class, () -> s.animais().cadastrar(voluntario(), dados));
        esperar(DadosObrigatoriosException.class, () -> s.animais().cadastrar(admin, new DadosAnimal().setNome("X")));
        esperar(DadosObrigatoriosException.class, () -> s.animais().cadastrar(admin,
                new DadosAnimal().setNome("X").setEspecie(Especie.CAO).setRaca("SRD").setIdade("-1")
                        .setPorte(Porte.MEDIO).setDataResgate(LocalDate.now())));

        s.animais().editar(admin, novo.getId(), dados.setNome("Fumacinha").setIdade("2"));
        verificar(novo.getNome().equals("Fumacinha") && novo.getIdadeAnos() == 2, "edição deveria alterar dados");

        verificar(s.animais().pesquisar("fuma", null, null, null, null, null, false).size() == 1, "pesquisa por nome");
        verificar(s.animais().pesquisar(null, Especie.OUTRO, null, null, null, null, false).size() == 2,
                "filtro por espécie (coelho e calopsita)");
        verificar(s.animais().pesquisar(null, null, "labrador", null, null, null, false).size() == 1, "filtro por raça");
        verificar(s.animais().pesquisar(null, Especie.CAO, null, Porte.GRANDE, null, null, false).size() == 3,
                "filtro combinado espécie + porte");
        verificar(s.animais().pesquisar(null, null, null, null, EstadoSaude.CRITICO, null, false).size() == 1,
                "filtro por estado de saúde");
        verificar(s.animais().pesquisar(null, null, null, null, null, StatusAdocao.ADOTADO, false).size() == 4,
                "filtro por status");
        verificar(s.animais().listarDisponiveis().stream().noneMatch(a -> a.getStatusAdocao() == StatusAdocao.ADOTADO),
                "lista de disponíveis não pode ter adotados");
    }

    private static void testeRegra1() throws Exception {
        Usuario admin = admin();
        esperar(RegistroProtegidoException.class, () -> s.animais().remover(admin, animal("Luna").getId()));
        // Max foi adotado e devolvido: também é preservado
        esperar(RegistroProtegidoException.class, () -> s.animais().remover(admin, animal("Max").getId()));
        int antes = s.animais().listarTodos().size();
        s.animais().remover(admin, animal("Pipoca").getId());
        verificar(s.animais().listarTodos().size() == antes - 1, "Pipoca (sem histórico) deveria ser removida");
        esperar(PermissaoNegadaException.class, () -> s.animais().remover(vet(), animal("Zeca").getId()));
        esperar(UnsupportedOperationException.class,
                () -> BancoDeDados.getInstancia().getAdocoes().remover(1));
    }

    private static void testeRegra2() throws Exception {
        Usuario vet = vet();
        int thor = animal("Thor").getId();
        s.vacinas().registrar(vet, thor, "Giárdia", LocalDate.now(), LocalDate.now().plusDays(30), "G1", "Zoetis", null);
        VacinacaoDuplicadaException e = esperar(VacinacaoDuplicadaException.class, () -> s.vacinas().registrar(
                vet, thor, "giárdia", LocalDate.now(), null, "G2", "Zoetis", null));
        verificar(e.getMessage().contains("Thor"), "mensagem deveria citar o animal");
        // mesma vacina em outra data é permitida
        s.vacinas().registrar(vet, thor, "Giárdia", LocalDate.now().minusDays(1), null, "G0", "Zoetis", null);
        esperar(DadosObrigatoriosException.class, () -> s.vacinas().registrar(vet, thor, "Futura",
                LocalDate.now().plusDays(2), null, null, null, null));
    }

    private static void testeRegra3() throws Exception {
        Usuario admin = admin();
        int fernanda = candidato("Fernanda Lima").getId();
        esperar(AnimalIndisponivelException.class, () -> s.adocoes().solicitar(admin, animal("Luna").getId(),
                fernanda, "Quero adotar"));
        esperar(AnimalIndisponivelException.class, () -> s.adocoes().solicitar(admin, animal("Rex").getId(),
                fernanda, "Quero adotar"));
        s.animais().alterarStatus(admin, animal("Zeca").getId(), StatusAdocao.INDISPONIVEL);
        esperar(AnimalIndisponivelException.class, () -> s.adocoes().solicitar(admin, animal("Zeca").getId(),
                fernanda, "Quero adotar"));
    }

    private static void testeRegra4() throws Exception {
        int bob = animal("Bob").getId();
        esperar(PermissaoNegadaException.class, () -> s.saude().atualizarEstadoSaude(admin(), bob,
                EstadoSaude.SAUDAVEL, "Curado"));
        esperar(PermissaoNegadaException.class, () -> s.vacinas().registrar(voluntario(), bob, "V10",
                LocalDate.now(), null, null, null, null));
        esperar(PermissaoNegadaException.class, () -> s.saude().registrarTratamento(admin(), bob, "X", "Y",
                LocalDate.now(), null, false, null));
        esperar(PermissaoNegadaException.class, () -> s.medicamentos().registrar(admin(), bob, "Dipirona", "1 ml",
                "8/8h", "Oral", LocalDate.now(), null, null));
        esperar(PermissaoNegadaException.class, () -> s.saude().obterHistorico(voluntario(), bob));
        s.saude().atualizarEstadoSaude(vet(), bob, EstadoSaude.EM_OBSERVACAO, "Melhorando");
        verificar(animal("Bob").getEstadoSaude() == EstadoSaude.EM_OBSERVACAO, "veterinário deveria alterar");
        // administrador pode consultar (somente leitura)
        verificar(!s.saude().obterHistorico(admin(), bob).isVazio(), "admin pode consultar histórico");
    }

    private static void testeRegra5() throws Exception {
        SolicitacaoAdocao pendenteThor = BancoDeDados.getInstancia().getSolicitacoes()
                .listarPendentesDoAnimal(animal("Thor")).get(0);
        esperar(PermissaoNegadaException.class, () -> s.adocoes().aprovar(vet(), pendenteThor.getId(), "ok"));
        esperar(PermissaoNegadaException.class, () -> s.adocoes().aprovar(voluntario(), pendenteThor.getId(), "ok"));
        esperar(PermissaoNegadaException.class, () -> s.adocoes().rejeitar(voluntario(), pendenteThor.getId(), "x"));

        // um segundo candidato para o Thor, que deve ser rejeitado automaticamente
        Usuario admin = admin();
        SolicitacaoAdocao outra = s.adocoes().solicitar(admin, animal("Thor").getId(),
                candidato("Beatriz Santos").getId(), "Tenho sítio");
        Adocao adocao = s.adocoes().aprovar(admin, pendenteThor.getId(), "Entrevista aprovada");
        verificar(animal("Thor").getStatusAdocao() == StatusAdocao.ADOTADO, "Thor deveria ficar adotado");
        verificar(outra.getStatus() == StatusSolicitacao.REJEITADA, "outra solicitação deveria ser rejeitada");
        verificar(adocao.getAprovadoPor().equals(admin), "adoção deve registrar o administrador");
        esperar(SolicitacaoInvalidaException.class, () -> s.adocoes().aprovar(admin, pendenteThor.getId(), "de novo"));
        esperar(AnimalIndisponivelException.class, () -> s.adocoes().solicitar(admin, animal("Thor").getId(),
                candidato("Marcos Vinícius").getId(), "Também quero"));
    }

    private static void testeRegra6() throws Exception {
        Usuario admin = admin();
        TratamentoCriticoException e = esperar(TratamentoCriticoException.class,
                () -> s.animais().alterarStatus(admin, animal("Rex").getId(), StatusAdocao.DISPONIVEL));
        verificar(e.getMessage().contains("Rex"), "mensagem deveria citar o Rex");

        // Mel está disponível; um tratamento crítico a torna indisponível automaticamente
        Animal mel = animal("Mel");
        s.saude().registrarTratamento(vet(), mel.getId(), "Internação", "Intoxicação", LocalDate.now(), null, true, null);
        verificar(mel.getEstadoSaude() == EstadoSaude.CRITICO, "Mel deveria ficar crítica");
        verificar(mel.getStatusAdocao() == StatusAdocao.INDISPONIVEL, "Mel deveria ficar indisponível");
        esperar(AnimalIndisponivelException.class, () -> s.adocoes().solicitar(admin, mel.getId(),
                candidato("João Pedro Nunes").getId(), "Quero"));
        // cadastro de animal crítico já nasce indisponível
        Animal novo = s.animais().cadastrar(admin, new DadosAnimal().setNome("Ferido").setEspecie(Especie.CAO)
                .setRaca("SRD").setIdade("3").setPorte(Porte.MEDIO).setEstadoSaude(EstadoSaude.CRITICO)
                .setDataResgate(LocalDate.now()));
        verificar(novo.getStatusAdocao() == StatusAdocao.INDISPONIVEL, "animal crítico nasce indisponível");
        // aprovação de solicitação de animal que ficou crítico também é bloqueada
        Animal pacoca = animal("Paçoca");
        SolicitacaoAdocao sol = BancoDeDados.getInstancia().getSolicitacoes().listarPendentesDoAnimal(pacoca).get(0);
        s.saude().atualizarEstadoSaude(vet(), pacoca.getId(), EstadoSaude.CRITICO, "Parvovirose");
        esperar(TratamentoCriticoException.class, () -> s.adocoes().aprovar(admin, sol.getId(), "ok"));
    }

    private static void testeFluxoAdocao() throws Exception {
        Usuario vol = voluntario();
        Candidato perfil = s.adocoes().salvarPerfilAdotante(vol, new DadosCandidato()
                .setTelefone("(88) 90000-1111").setCidade("Crateús").setTipoMoradia(TipoMoradia.CASA_COM_QUINTAL)
                .setExperiencia(true).setEspeciePreferida(Especie.CAO));
        verificar(perfil.getUsuarioVinculado().equals(vol), "perfil vinculado ao voluntário");
        verificar(perfil.getTipoMoradia() == TipoMoradia.CASA_COM_QUINTAL, "perfil atualizado");

        Animal nina = animal("Nina");
        SolicitacaoAdocao sol = s.adocoes().solicitar(vol, nina.getId(), perfil.getId(), "Adoro cães");
        verificar(nina.getStatusAdocao() == StatusAdocao.EM_PROCESSO, "Nina deveria ficar em processo");
        verificar(sol.getPontuacaoCompatibilidade() > 0, "solicitação guarda compatibilidade");
        esperar(SolicitacaoInvalidaException.class, () -> s.adocoes().solicitar(vol, nina.getId(), perfil.getId(), "de novo"));
        // voluntário não pode pedir em nome de outra pessoa
        esperar(PermissaoNegadaException.class, () -> s.adocoes().solicitar(vol, animal("Bob").getId(),
                candidato("Fernanda Lima").getId(), "x"));
        verificar(s.adocoes().minhasSolicitacoes(vol).size() == 2, "Paçoca + Nina");

        esperar(DadosObrigatoriosException.class, () -> s.adocoes().rejeitar(admin(), sol.getId(), " "));
        s.adocoes().rejeitar(admin(), sol.getId(), "Documentação incompleta");
        verificar(nina.getStatusAdocao() == StatusAdocao.DISPONIVEL, "Nina volta a disponível");

        SolicitacaoAdocao pacoca = s.adocoes().minhasSolicitacoes(vol).stream()
                .filter(SolicitacaoAdocao::isPendente).findFirst().orElseThrow();
        s.adocoes().cancelar(vol, pacoca.getId());
        verificar(animal("Paçoca").getStatusAdocao() == StatusAdocao.DISPONIVEL, "Paçoca volta a disponível");
        esperar(SolicitacaoInvalidaException.class, () -> s.adocoes().cancelar(vol, pacoca.getId()));
    }

    private static void testeDevolucao() throws Exception {
        Usuario admin = admin();
        Animal tom = animal("Tom");
        Adocao adocaoTom = BancoDeDados.getInstancia().getAdocoes().listarPorAnimal(tom).get(0);
        int totalAntes = s.adocoes().historicoAdocoes(admin).size();
        s.adocoes().registrarDevolucao(admin, adocaoTom.getId(), "Alergia na família");
        verificar(tom.getStatusAdocao() == StatusAdocao.DISPONIVEL, "Tom volta a disponível");
        verificar(s.adocoes().historicoAdocoes(admin).size() == totalAntes, "histórico preservado");
        verificar(adocaoTom.isDevolvida(), "adoção marcada como devolvida");
        esperar(SolicitacaoInvalidaException.class, () -> s.adocoes().registrarDevolucao(admin, adocaoTom.getId(), "x"));
        esperar(RegistroProtegidoException.class, () -> s.animais().remover(admin, tom.getId()));
        esperar(PermissaoNegadaException.class, () -> s.adocoes().registrarDevolucao(vet(), 1, "x"));
    }

    private static void testeSaude() throws Exception {
        Usuario vet = vet();
        Animal rex = animal("Rex");
        int notificacoesAntes = s.notificacoes().listarPara(admin()).size();
        s.saude().registrarConsulta(vet, rex.getId(), LocalDateTime.now().plusDays(3), "Retorno ortopédico",
                null, 0, null);
        verificar(s.notificacoes().listarPara(admin()).size() > notificacoesAntes,
                "consulta agendada deveria notificar o administrador");
        s.saude().registrarCirurgia(vet, rex.getId(), "Retirada de pontos", LocalDate.now(), "Local", 20, "OK", null);
        s.medicamentos().registrar(vet, rex.getId(), "Tramadol", "2 mg/kg", "12/12h", "Oral", LocalDate.now(),
                LocalDate.now().plusDays(5), null);
        esperar(SolicitacaoInvalidaException.class, () -> s.medicamentos().registrar(vet, rex.getId(), "tramadol",
                "2 mg/kg", "12/12h", "Oral", LocalDate.now(), null, null));

        Tratamento critico = BancoDeDados.getInstancia().getTratamentos().listarAtivosDoAnimal(rex).get(0);
        s.saude().concluirTratamento(vet, critico.getId(), EstadoSaude.EM_OBSERVACAO, "Recuperado da cirurgia");
        verificar(rex.getEstadoSaude() == EstadoSaude.EM_OBSERVACAO, "Rex sai do estado crítico");
        verificar(rex.getStatusAdocao() == StatusAdocao.INDISPONIVEL, "continua indisponível até o admin liberar");
        s.animais().alterarStatus(admin(), rex.getId(), StatusAdocao.DISPONIVEL);
        verificar(rex.getStatusAdocao() == StatusAdocao.DISPONIVEL, "admin libera Rex após o tratamento");

        HistoricoMedico historico = s.saude().obterHistorico(vet, rex.getId());
        verificar(historico.getTotal() >= 6, "histórico completo do Rex (" + historico.getTotal() + ")");
        verificar(historico.getRegistros().get(0).getData().compareTo(historico.getRegistros()
                .get(historico.getTotal() - 1).getData()) >= 0, "histórico ordenado do mais recente");
    }

    private static void testeEventos() throws Exception {
        Usuario admin = admin();
        Atividade campanha = s.eventos().cadastrar(admin, TipoAtividade.CAMPANHA_VACINACAO, "Vacinação no bairro",
                "Descrição", LocalDateTime.now().plusDays(10), "Praça", 1, "V10", "50");
        esperar(PermissaoNegadaException.class, () -> s.eventos().cadastrar(voluntario(), TipoAtividade.FEIRA_ADOCAO,
                "X", null, LocalDateTime.now().plusDays(1), "Y", 5, "1", null));
        esperar(DadosObrigatoriosException.class, () -> s.eventos().cadastrar(admin, TipoAtividade.FEIRA_ADOCAO,
                "Passado", null, LocalDateTime.now().minusDays(1), "Y", 5, "1", null));

        Usuario carlos = voluntario();
        s.atividades().inscrever(carlos, campanha.getId());
        esperar(InscricaoInvalidaException.class, () -> s.atividades().inscrever(carlos, campanha.getId()));
        Usuario mariana = s.usuarios().autenticar("mariana@abrigo.org", "vol123");
        esperar(InscricaoInvalidaException.class, () -> s.atividades().inscrever(mariana, campanha.getId()));
        verificar(s.atividades().listarParticipantes(admin, campanha.getId()).size() == 1, "1 participante");
        s.atividades().cancelarInscricao(carlos, campanha.getId());
        s.atividades().inscrever(mariana, campanha.getId());
        esperar(PermissaoNegadaException.class, () -> s.atividades().inscrever(admin, campanha.getId()));

        // atividade de apoio
        var apoio = s.atividades().cadastrarApoio(admin, "Passeio extra", null, LocalDateTime.now().plusDays(2),
                "Sede", 3, "Passeio", animal("Bob").getId());
        s.atividades().inscrever(carlos, apoio.getId());
        verificar(s.atividades().historicoParticipacao(carlos).stream()
                .anyMatch(i -> i.getAtividade().equals(apoio)), "histórico inclui atividade de apoio");
        verificar(s.atividades().historicoParticipacao(carlos).stream()
                .anyMatch(i -> i.getStatus() == StatusInscricao.PARTICIPOU), "histórico inclui participações antigas");

        // atividade passada: registrar falta e concluir
        Atividade banho = s.atividades().listarApoio().stream()
                .filter(a -> a.getTitulo().equals("Banho solidário")).findFirst().orElseThrow();
        var inscricaoPedro = banho.getInscricoes().stream()
                .filter(i -> i.getVoluntario().getEmail().equals("pedro@abrigo.org")).findFirst().orElseThrow();
        s.atividades().registrarPresenca(admin, banho.getId(), inscricaoPedro.getId(), false);
        s.atividades().marcarComoRealizada(admin, banho.getId());
        verificar(inscricaoPedro.getStatus() == StatusInscricao.FALTOU, "falta registrada");
        verificar(banho.getInscricoes().stream().filter(i -> i.getStatus() == StatusInscricao.PARTICIPOU).count() == 1,
                "Mariana participou");
        esperar(InscricaoInvalidaException.class, () -> s.atividades().registrarPresenca(admin, campanha.getId(),
                campanha.getInscricoes().get(0).getId(), true));

        s.atividades().cancelar(admin, campanha.getId(), "Chuva");
        esperar(InscricaoInvalidaException.class, () -> s.atividades().inscrever(carlos, campanha.getId()));
        esperar(SolicitacaoInvalidaException.class, () -> s.atividades().marcarComoRealizada(admin, apoio.getId()));
    }

    private static void testeNotificacoes() throws Exception {
        int alertas = s.executarRotinasAutomaticas();
        verificar(alertas > 0, "deveria haver alertas de vacinas e eventos nos dados de exemplo");
        verificar(s.executarRotinasAutomaticas() == 0, "alertas não devem se repetir");

        Usuario vet = vet();
        verificar(s.notificacoes().listarPara(vet).stream()
                .anyMatch(n -> n.getTitulo().contains("Vacina próxima")), "veterinário recebe alerta de vacina");
        Usuario vol = voluntario();
        verificar(s.notificacoes().listarPara(vol).stream()
                .anyMatch(n -> n.getTitulo().startsWith("Próximo evento")), "voluntário recebe próximo evento");
        verificar(s.notificacoes().listarPara(vol).stream()
                .noneMatch(n -> n.getTitulo().equals("Animal em estado crítico")), "aviso de admin não vai ao voluntário");

        int naoLidas = s.notificacoes().contarNaoLidas(vol);
        verificar(naoLidas > 0, "voluntário tem não lidas");
        s.notificacoes().marcarTodasComoLidas(vol);
        verificar(s.notificacoes().contarNaoLidas(vol) == 0, "todas lidas");
        verificar(s.notificacoes().contarNaoLidas(vet) > 0, "leitura é individual por usuário");

        s.notificacoes().enviarAvisoGeral(admin(), "Doação de ração", "Recebemos 200 kg!", null);
        verificar(s.notificacoes().contarNaoLidas(vol) == 1, "aviso geral chega ao voluntário");
        esperar(PermissaoNegadaException.class, () -> s.notificacoes().enviarAvisoGeral(vol, "x", "y", null));

        s.animais().cadastrar(admin(), new DadosAnimal().setNome("Biscoito").setEspecie(Especie.CAO).setRaca("SRD")
                .setIdade("2").setPorte(Porte.PEQUENO).setDataResgate(LocalDate.now()));
        verificar(s.notificacoes().listarPara(vol).get(0).getTitulo().contains("Novo animal"),
                "novo animal gera notificação");
    }

    private static void testeRelatorios() throws Exception {
        Usuario admin = admin();
        for (TipoRelatorio tipo : TipoRelatorio.values()) {
            String texto = s.relatorios().gerar(admin, tipo).gerar();
            verificar(texto.length() > 200 && texto.contains(tipo.getDescricao().toUpperCase()),
                    "relatório " + tipo + " vazio");
        }
        esperar(PermissaoNegadaException.class, () -> s.relatorios().gerar(vet(), TipoRelatorio.ANIMAIS_RESGATADOS));
        verificar(s.relatorios().gerarRelatorioSaude(vet(), animal("Rex").getId()).gerar().contains("Osteossíntese"),
                "relatório médico do Rex");
        verificar(s.relatorios().gerarRelatorioGeralSaude(vet()).gerar().contains("VACINAS"), "relatório geral de saúde");
        esperar(PermissaoNegadaException.class, () -> s.relatorios().gerarRelatorioSaude(admin, 1));

        Estatisticas e = s.relatorios().obterEstatisticas(admin);
        verificar(e.getAnimaisCadastrados() == 15, "15 animais (" + e.getAnimaisCadastrados() + ")");
        verificar(e.getAnimaisAdotados() == 4, "4 adotados (" + e.getAnimaisAdotados() + ")");
        verificar(e.getTotalAdocoes() == 5 && e.getDevolucoes() == 1, "5 adoções, 1 devolução");
        verificar(e.getVoluntariosAtivos() == 3, "3 voluntários ativos");
        verificar(e.getVeterinariosAtivos() == 2, "2 veterinários ativos");
        verificar(e.getAnimaisEmTratamento() == 3, "3 em tratamento");
        verificar(Math.round(e.getTaxaAdocao()) == 27, "taxa geral ~27% (" + e.getTaxaAdocao() + ")");
        verificar(e.getAdocoesPorMes().size() == 6, "6 meses de histórico");
        esperar(PermissaoNegadaException.class, () -> s.relatorios().obterEstatisticas(voluntario()));
    }

    private static void testeCompatibilidade() throws Exception {
        Animal thor = animal("Thor");
        int fernanda = s.compatibilidade().calcular(candidato("Fernanda Lima"), thor).getPontuacao();
        int marcos = s.compatibilidade().calcular(candidato("Marcos Vinícius"), thor).getPontuacao();
        verificar(fernanda > marcos, "casa com quintal + preferência por cão grande > apartamento ("
                + fernanda + " x " + marcos + ")");
        var ranking = s.compatibilidade().sugerirAdotantes(admin(), thor.getId(), 3);
        verificar(ranking.size() == 3 && ranking.get(0).getPontuacao() >= ranking.get(1).getPontuacao(),
                "ranking ordenado");
        verificar(!ranking.get(0).getJustificativas().isEmpty(), "resultado explica os critérios");
        esperar(PermissaoNegadaException.class, () -> s.compatibilidade().sugerirAdotantes(voluntario(), 1, 3));
        var animais = s.compatibilidade().sugerirAnimais(candidato("João Pedro Nunes"), 3);
        verificar(animais.get(0).getAnimal().getEspecie() == Especie.GATO, "João prefere gatos");
    }
}
