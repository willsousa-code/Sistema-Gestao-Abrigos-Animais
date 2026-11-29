package br.ufc.crateus.abrigo.repository;

import br.ufc.crateus.abrigo.exception.AbrigoException;
import br.ufc.crateus.abrigo.model.adocao.Adocao;
import br.ufc.crateus.abrigo.model.adocao.Candidato;
import br.ufc.crateus.abrigo.model.adocao.SolicitacaoAdocao;
import br.ufc.crateus.abrigo.model.adocao.TipoMoradia;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.animal.Especie;
import br.ufc.crateus.abrigo.model.animal.EstadoSaude;
import br.ufc.crateus.abrigo.model.animal.Porte;
import br.ufc.crateus.abrigo.model.animal.StatusAdocao;
import br.ufc.crateus.abrigo.model.animal.Temperamento;
import br.ufc.crateus.abrigo.model.atividade.Atividade;
import br.ufc.crateus.abrigo.model.atividade.AtividadeApoio;
import br.ufc.crateus.abrigo.model.atividade.CampanhaVacinacao;
import br.ufc.crateus.abrigo.model.atividade.EventoBeneficente;
import br.ufc.crateus.abrigo.model.atividade.FeiraAdocao;
import br.ufc.crateus.abrigo.model.atividade.Inscricao;
import br.ufc.crateus.abrigo.model.atividade.MutiraoLimpeza;
import br.ufc.crateus.abrigo.model.atividade.StatusAtividade;
import br.ufc.crateus.abrigo.model.atividade.StatusInscricao;
import br.ufc.crateus.abrigo.model.notificacao.Notificacao;
import br.ufc.crateus.abrigo.model.notificacao.TipoNotificacao;
import br.ufc.crateus.abrigo.model.saude.Cirurgia;
import br.ufc.crateus.abrigo.model.saude.Consulta;
import br.ufc.crateus.abrigo.model.saude.Medicamento;
import br.ufc.crateus.abrigo.model.saude.Tratamento;
import br.ufc.crateus.abrigo.model.saude.Vacina;
import br.ufc.crateus.abrigo.model.usuario.Administrador;
import br.ufc.crateus.abrigo.model.usuario.TipoUsuario;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.model.usuario.Veterinario;
import br.ufc.crateus.abrigo.model.usuario.Voluntario;
import br.ufc.crateus.abrigo.util.DataUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public final class DadosIniciais {

    private DadosIniciais() {
    }

    public static void carregar(BancoDeDados db) {
        try {
            popular(db);
        } catch (AbrigoException e) {
            throw new IllegalStateException("Dados de exemplo inconsistentes: " + e.getMessage(), e);
        }
    }

    private static LocalDate dias(int deslocamento) {
        return LocalDate.now().plusDays(deslocamento);
    }

    private static LocalDateTime diasHora(int deslocamento, int hora) {
        return LocalDateTime.of(dias(deslocamento), LocalTime.of(hora, 0));
    }

    private static void popular(BancoDeDados db) throws AbrigoException {
        Administrador ana = new Administrador(
                "Ana Carvalho", "admin@abrigo.org", "admin123",
                "(88) 98888-1000", "Coordenadora do abrigo"
        );

        Veterinario rafael = new Veterinario(
                "Dr. Rafael Lima", "vet@abrigo.org", "vet123",
                "(88) 98888-2000", "CRMV-CE 4521", "Clínica geral"
        );

        Veterinario juliana = new Veterinario(
                "Dra. Juliana Rocha", "juliana@abrigo.org", "vet123",
                "(88) 98888-2001", "CRMV-CE 6187", "Cirurgia"
        );

        Voluntario carlos = new Voluntario(
                "Carlos Souza", "voluntario@abrigo.org", "vol123",
                "(88) 98888-3000", "Fins de semana", "Passeios, eventos"
        );

        Voluntario mariana = new Voluntario(
                "Mariana Alves", "mariana@abrigo.org", "vol123",
                "(88) 98888-3001", "Terças e quintas à tarde", "Gatos, socialização"
        );

        Voluntario pedro = new Voluntario(
                "Pedro Henrique", "pedro@abrigo.org", "vol123",
                "(88) 98888-3002", "Sábados", "Limpeza, transporte"
        );

        Voluntario lucas = new Voluntario(
                "Lucas Martins", "lucas@abrigo.org", "vol123",
                "(88) 98888-3003", "Indefinida", "Eventos"
        );

        lucas.setAtivo(false);

        for (Usuario u : new Usuario[]{ana, rafael, juliana, carlos, mariana, pedro, lucas}) {
            db.getUsuarios().salvar(u);
        }

        Animal mel = animal(db, "Mel", Especie.GATO, "SRD", 2, Porte.PEQUENO,
                EstadoSaude.SAUDAVEL, "Vacinada e castrada", dias(-30),
                Temperamento.CALMO, "Fêmea", true);

        Animal thor = animal(db, "Thor", Especie.CAO, "Labrador", 4, Porte.GRANDE,
                EstadoSaude.SAUDAVEL, "Vacinado e saudável", LocalDate.of(2026, 4, 15),
                Temperamento.BRINCALHAO, "Macho", true);

        Animal nina = animal(db, "Nina", Especie.CAO, "SRD", 1, Porte.MEDIO,
                EstadoSaude.SAUDAVEL, "Saudável, reforço da V10 atrasado", dias(-75),
                Temperamento.BRINCALHAO, "Fêmea", false);

        Animal bob = animal(db, "Bob", Especie.CAO, "Vira-lata caramelo", 6, Porte.MEDIO,
                EstadoSaude.EM_TRATAMENTO, "Tratamento de dermatite alérgica", dias(-50),
                Temperamento.CALMO, "Macho", true);

        Animal luna = animal(db, "Luna", Especie.GATO, "Siamês", 3, Porte.PEQUENO,
                EstadoSaude.SAUDAVEL, "Saudável", dias(-120),
                Temperamento.TIMIDO, "Fêmea", true);

        Animal rex = animal(db, "Rex", Especie.CAO, "Pastor Alemão", 9, Porte.GRANDE,
                EstadoSaude.CRITICO, "Fratura de fêmur após atropelamento", dias(-10),
                Temperamento.CALMO, "Macho", false);

        Animal pipoca = animal(db, "Pipoca", Especie.OUTRO, "Coelho", 1, Porte.PEQUENO,
                EstadoSaude.SAUDAVEL, "Saudável", dias(-20),
                Temperamento.TIMIDO, "Fêmea", false);

        Animal frajola = animal(db, "Frajola", Especie.GATO, "SRD", 5, Porte.PEQUENO,
                EstadoSaude.SAUDAVEL, "Saudável", dias(-160),
                Temperamento.CALMO, "Macho", true);

        Animal bela = animal(db, "Bela", Especie.CAO, "Poodle", 7, Porte.PEQUENO,
                EstadoSaude.SAUDAVEL, "Saudável", dias(-90),
                Temperamento.CALMO, "Fêmea", true);

        Animal simba = animal(db, "Simba", Especie.GATO, "Persa", 2, Porte.PEQUENO,
                EstadoSaude.EM_OBSERVACAO, "Em observação por conjuntivite leve", dias(-14),
                Temperamento.BRINCALHAO, "Macho", false);

        Animal max = animal(db, "Max", Especie.CAO, "Golden Retriever", 3, Porte.GRANDE,
                EstadoSaude.SAUDAVEL, "Saudável", dias(-140),
                Temperamento.AGITADO, "Macho", true);

        Animal amora = animal(db, "Amora", Especie.CAO, "SRD", 0, Porte.PEQUENO,
                EstadoSaude.EM_TRATAMENTO, "Filhote em tratamento de verminose", dias(-7),
                Temperamento.BRINCALHAO, "Fêmea", false);

        Animal zeca = animal(db, "Zeca", Especie.OUTRO, "Calopsita", 2, Porte.PEQUENO,
                EstadoSaude.SAUDAVEL, "Saudável", dias(-45),
                Temperamento.BRINCALHAO, "Macho", false);

        Animal tom = animal(db, "Tom", Especie.GATO, "SRD", 10, Porte.MEDIO,
                EstadoSaude.SAUDAVEL, "Idoso, saudável", dias(-60),
                Temperamento.CALMO, "Macho", true);

        Animal pacoca = animal(db, "Paçoca", Especie.CAO, "SRD", 2, Porte.MEDIO,
                EstadoSaude.SAUDAVEL, "Vacinado e vermifugado", dias(-35),
                Temperamento.CALMO, "Macho", true);

        bob.setVoluntarioResponsavel(carlos);
        amora.setVoluntarioResponsavel(carlos);
        mel.setVoluntarioResponsavel(mariana);
        simba.setVoluntarioResponsavel(mariana);
        rex.setLocalResgate("BR-226, próximo ao centro de Crateús");
        thor.setLocalResgate("Bairro São Vicente");

        Candidato fernanda = candidato(db, "Fernanda Lima", "fernanda@email.com",
                "(88) 99111-0001", "Crateús", TipoMoradia.CASA_COM_QUINTAL);
        fernanda.definirPerfil(true, true, true, false, Especie.CAO, Porte.GRANDE);

        Candidato joao = candidato(db, "João Pedro Nunes", "joao@email.com",
                "(88) 99111-0002", "Crateús", TipoMoradia.APARTAMENTO);
        joao.definirPerfil(false, false, true, true, Especie.GATO, Porte.PEQUENO);

        Candidato candCarlos = candidato(db, "Carlos Souza", "voluntario@abrigo.org",
                "(88) 98888-3000", "Crateús", TipoMoradia.CASA_SEM_QUINTAL);
        candCarlos.definirPerfil(false, false, true, true, Especie.CAO, Porte.MEDIO);
        candCarlos.setUsuarioVinculado(carlos);

        Candidato beatriz = candidato(db, "Beatriz Santos", "beatriz@email.com",
                "(88) 99111-0004", "Novo Oriente", TipoMoradia.SITIO_CHACARA);
        beatriz.definirPerfil(true, true, true, true, null, null);

        Candidato marcos = candidato(db, "Marcos Vinícius", "marcos@email.com",
                "(88) 99111-0005", "Crateús", TipoMoradia.APARTAMENTO);
        marcos.definirPerfil(false, false, false, false, null, Porte.PEQUENO);

        adotar(db, frajola, joao, ana, dias(-130), 88);
        adotar(db, luna, beatriz, ana, dias(-65), 81);

        Adocao adocaoMax = adotar(db, max, fernanda, ana, dias(-95), 84);
        adocaoMax.registrarDevolucao("Adotante mudou-se para outro estado", dias(-35));
        max.alterarStatusAdocao(StatusAdocao.DISPONIVEL);

        adotar(db, bela, fernanda, ana, dias(-20), 70);
        adotar(db, tom, marcos, ana, dias(-5), 64);

        SolicitacaoAdocao s1 = new SolicitacaoAdocao(
                pacoca, candCarlos,
                "Acompanho o Paçoca há um mês e tenho espaço em casa.",
                80, dias(-3)
        );
        db.getSolicitacoes().salvar(s1);
        pacoca.alterarStatusAdocao(StatusAdocao.EM_PROCESSO);

        SolicitacaoAdocao s2 = new SolicitacaoAdocao(
                simba, joao, "Quero um companheiro para o Frajola.", 86, dias(-2)
        );
        db.getSolicitacoes().salvar(s2);
        simba.alterarStatusAdocao(StatusAdocao.EM_PROCESSO);

        SolicitacaoAdocao s3 = new SolicitacaoAdocao(
                thor, fernanda, "Tenho quintal grande e experiência com cães.", 90, dias(-1)
        );
        db.getSolicitacoes().salvar(s3);
        thor.alterarStatusAdocao(StatusAdocao.EM_PROCESSO);

        SolicitacaoAdocao s4 = new SolicitacaoAdocao(
                nina, marcos, "Gostaria de adotar.", 45, dias(-25)
        );
        s4.rejeitar(ana, "Moradia sem espaço adequado para um cão ativo de porte médio.");
        db.getSolicitacoes().salvar(s4);

        db.getVacinas().salvar(new Vacina(thor, rafael, "V10 (polivalente)",
                dias(-355), dias(10), "L2291", "Zoetis", "Reforço anual"));

        db.getVacinas().salvar(new Vacina(thor, rafael, "Antirrábica",
                dias(-200), dias(165), "R881", "MSD", null));

        db.getVacinas().salvar(new Vacina(mel, rafael, "Antirrábica",
                dias(-360), dias(5), "R870", "MSD", null));

        db.getVacinas().salvar(new Vacina(mel, rafael, "V4 felina",
                dias(-28), dias(337), "F112", "Zoetis", null));

        db.getVacinas().salvar(new Vacina(nina, juliana, "V10 (polivalente)",
                dias(-70), dias(-3), "L2290", "Zoetis", "Segunda dose"));

        db.getVacinas().salvar(new Vacina(pacoca, rafael, "V10 (polivalente)",
                dias(-30), dias(335), "L2295", "Zoetis", null));

        db.getVacinas().salvar(new Vacina(bob, rafael, "Antirrábica",
                dias(-48), dias(317), "R875", "MSD", null));

        db.getConsultas().salvar(new Consulta(rex, juliana, diasHora(-10, 9),
                "Atendimento de emergência", "Fratura exposta de fêmur",
                31.5, "Animal chegou desidratado"));

        db.getConsultas().salvar(new Consulta(bob, rafael, diasHora(-49, 14),
                "Lesões na pele", "Dermatite alérgica", 18.2, null));

        db.getConsultas().salvar(new Consulta(amora, rafael, diasHora(-6, 10),
                "Triagem de filhote", "Verminose", 2.1, null));

        db.getConsultas().salvar(new Consulta(thor, rafael, diasHora(-200, 15),
                "Check-up", "Saudável", 29.0, null));

        db.getConsultas().salvar(new Consulta(simba, rafael, diasHora(2, 10),
                "Retorno - conjuntivite", null, 0, "Reavaliar olho direito"));

        db.getTratamentos().salvar(new Tratamento(rex, juliana,
                "Pós-operatório de fratura", "Fratura de fêmur",
                dias(-9), dias(30), true, "Repouso absoluto"));

        db.getTratamentos().salvar(new Tratamento(bob, rafael,
                "Controle de dermatite", "Dermatite alérgica",
                dias(-48), dias(12), false, "Banhos semanais"));

        db.getTratamentos().salvar(new Tratamento(amora, rafael,
                "Vermifugação", "Verminose", dias(-6), dias(8), false, null));

        Tratamento antigo = new Tratamento(thor, rafael, "Otite",
                "Otite externa", dias(-190), dias(-180), false, null);
        antigo.concluir();
        db.getTratamentos().salvar(antigo);

        db.getMedicamentos().salvar(new Medicamento(bob, rafael,
                "Apoquel", "5,4 mg", "1x ao dia", "Oral",
                dias(-48), dias(12), null));

        db.getMedicamentos().salvar(new Medicamento(rex, juliana,
                "Meloxicam", "0,1 mg/kg", "1x ao dia", "Oral",
                dias(-9), dias(5), "Anti-inflamatório"));

        db.getMedicamentos().salvar(new Medicamento(amora, rafael,
                "Drontal Puppy", "1 ml/kg", "Dose única + reforço",
                "Oral", dias(-6), dias(8), null));

        db.getCirurgias().salvar(new Cirurgia(rex, juliana,
                "Osteossíntese de fêmur", dias(-9),
                "Geral inalatória", 150, "Sucesso, com placa e parafusos", null));

        db.getCirurgias().salvar(new Cirurgia(mel, rafael,
                "Castração", dias(-25), "Geral injetável", 40, null, null));

        Atividade feiraPassada = new FeiraAdocao(
                "Feira de Adoção de Inverno",
                "Feira com animais do abrigo na praça central.",
                diasHora(-40, 9), "Praça da Matriz", 10, 12
        );

        Atividade mutiraoPassado = new MutiraoLimpeza(
                "Mutirão de limpeza dos canis",
                "Limpeza geral e pintura dos canis.",
                diasHora(-15, 8), "Sede do abrigo", 8,
                "Canis e área externa", "Luvas e botas"
        );

        Atividade feira = new FeiraAdocao(
                "Feira de Adoção de Dezembro",
                "Apresentação dos animais disponíveis para adoção.",
                diasHora(5, 9), "Praça da Matriz", 12, 10
        );

        Atividade campanha = new CampanhaVacinacao(
                "Campanha de Vacinação Antirrábica",
                "Vacinação gratuita para cães e gatos da comunidade.",
                diasHora(12, 8), "UFC - Campus Crateús",
                15, "Antirrábica", 200
        );

        Atividade mutirao = new MutiraoLimpeza(
                "Mutirão de Limpeza",
                "Organização do depósito de ração e limpeza dos gatis.",
                diasHora(3, 8), "Sede do abrigo",
                6, "Gatil e depósito", "Luvas e vassoura"
        );

        Atividade beneficente = new EventoBeneficente(
                "Bazar Beneficente de Natal",
                "Bazar para arrecadar fundos para ração e medicamentos.",
                diasHora(20, 14), "Salão paroquial", 10, 3000
        );

        for (Atividade evento : new Atividade[]{
                feiraPassada, mutiraoPassado, feira, campanha, mutirao, beneficente
        }) {
            db.getEventos().salvar(evento);
        }

        feiraPassada.setStatus(StatusAtividade.REALIZADA);
        mutiraoPassado.setStatus(StatusAtividade.REALIZADA);

        participou(feiraPassada, carlos, StatusInscricao.PARTICIPOU);
        participou(feiraPassada, mariana, StatusInscricao.PARTICIPOU);
        participou(feiraPassada, pedro, StatusInscricao.FALTOU);
        participou(mutiraoPassado, carlos, StatusInscricao.PARTICIPOU);
        participou(mutiraoPassado, pedro, StatusInscricao.PARTICIPOU);
        participou(feira, mariana, StatusInscricao.CONFIRMADA);
        participou(campanha, pedro, StatusInscricao.CONFIRMADA);

        AtividadeApoio passeio = new AtividadeApoio(
                "Passeio com os cães", "Passeio de 40 minutos no entorno.",
                diasHora(1, 7), "Sede do abrigo", 4,
                "Passeio e socialização", thor
        );

        AtividadeApoio banho = new AtividadeApoio(
                "Banho terapêutico do Bob", "Auxiliar no banho medicamentoso.",
                diasHora(4, 9), "Sede do abrigo", 2,
                "Banho e cuidados", bob
        );

        AtividadeApoio gatos = new AtividadeApoio(
                "Socialização dos gatos", "Brincadeiras e escovação no gatil.",
                diasHora(6, 15), "Gatil", 3,
                "Socialização", null
        );

        AtividadeApoio transporte = new AtividadeApoio(
                "Transporte para consulta", "Levar animais à clínica parceira.",
                diasHora(-8, 8), "Clínica Vida Animal", 2,
                "Transporte", rex
        );

        db.getAtividades().salvar(passeio);
        db.getAtividades().salvar(banho);
        db.getAtividades().salvar(gatos);
        db.getAtividades().salvar(transporte);

        transporte.setStatus(StatusAtividade.REALIZADA);
        participou(transporte, carlos, StatusInscricao.PARTICIPOU);

        AtividadeApoio banhoSolidario = new AtividadeApoio(
                "Banho solidário", "Banho e escovação dos cães do canil 2.",
                diasHora(-2, 9), "Sede do abrigo", 4,
                "Banho e escovação", null
        );

        db.getAtividades().salvar(banhoSolidario);

        participou(banhoSolidario, mariana, StatusInscricao.CONFIRMADA);
        participou(banhoSolidario, pedro, StatusInscricao.CONFIRMADA);
        participou(gatos, mariana, StatusInscricao.CONFIRMADA);

        db.getNotificacoes().salvar(new Notificacao(
                "Bem-vindo(a)!",
                "O Lar de Patas agora tem um sistema próprio de gestão. Explore os menus!",
                TipoNotificacao.AVISO_GERAL, null, null
        ));

        db.getNotificacoes().salvar(new Notificacao(
                "Nova campanha de vacinação cadastrada",
                "Campanha de Vacinação Antirrábica em "
                        + DataUtil.formatar(campanha.getDataHora().toLocalDate())
                        + " no Campus da UFC.",
                TipoNotificacao.EVENTO, null, null
        ));

        db.getNotificacoes().salvar(new Notificacao(
                "Sua solicitação de adoção foi registrada",
                "Recebemos o seu pedido para adotar o Paçoca. Aguarde a análise.",
                TipoNotificacao.ADOCAO, carlos, null
        ));

        db.getNotificacoes().salvar(new Notificacao(
                "Animal em estado crítico",
                "Rex está em tratamento crítico e foi marcado como indisponível para adoção.",
                TipoNotificacao.SAUDE, null, TipoUsuario.ADMINISTRADOR
        ));
    }

    private static Animal animal(
            BancoDeDados db,
            String nome,
            Especie especie,
            String raca,
            int idade,
            Porte porte,
            EstadoSaude saude,
            String descricaoSaude,
            LocalDate resgate,
            Temperamento temperamento,
            String sexo,
            boolean castrado
    ) {
        Animal a = new Animal(nome, especie, raca, idade, porte, saude, descricaoSaude, resgate);
        a.setTemperamento(temperamento);
        a.setSexo(sexo);
        a.setCastrado(castrado);
        a.setLocalResgate("Crateús - CE");
        return db.getAnimais().salvar(a);
    }

    private static Candidato candidato(
            BancoDeDados db,
            String nome,
            String email,
            String telefone,
            String cidade,
            TipoMoradia moradia
    ) {
        return db.getCandidatos().salvar(
                new Candidato(nome, email, telefone, cidade, moradia)
        );
    }

    private static Adocao adotar(
            BancoDeDados db,
            Animal animal,
            Candidato candidato,
            Administrador admin,
            LocalDate data,
            int pontuacao
    ) throws AbrigoException {
        SolicitacaoAdocao solicitacao = new SolicitacaoAdocao(
                animal, candidato, "Interesse em adotar",
                pontuacao, data.minusDays(7)
        );

        solicitacao.aprovar(admin, "Perfil compatível e entrevista aprovada.");
        db.getSolicitacoes().salvar(solicitacao);

        Adocao adocao = new Adocao(solicitacao, admin, data);
        db.getAdocoes().salvar(adocao);
        animal.alterarStatusAdocao(StatusAdocao.ADOTADO);

        return adocao;
    }

    private static void participou(
            Atividade atividade,
            Voluntario voluntario,
            StatusInscricao status
    ) {
        Inscricao inscricao = new Inscricao(voluntario, atividade);
        inscricao.setStatus(status);
        atividade.adicionarInscricao(inscricao);
    }
}
