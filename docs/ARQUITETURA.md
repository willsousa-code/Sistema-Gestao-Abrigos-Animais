# Arquitetura e modelagem do sistema

## 1. Organização em camadas

O projeto foi dividido em camadas para separar as responsabilidades e facilitar a manutenção do código.

| Camada | Pacote | Responsabilidade | Dependências |
|---|---|---|---|
| **View** | `view`, `view.area`, `view.componentes` | Exibir informações e receber os dados do usuário. | `Sistema` e `model` |
| **Service** | `service` | Aplicar as regras de negócio, validar operações e controlar permissões. | `repository`, `model`, `exception`, `util` |
| **Repository** | `repository` | Armazenar e consultar os objetos do sistema. | `model`, `interfaces` |
| **Model** | `model.*` | Representar os dados e as entidades do projeto. | `interfaces`, `exception`, `util` |
| **Transversais** | `interfaces`, `exception`, `util` | Reunir interfaces, exceções e métodos auxiliares. | — |

A separação das camadas evita que as telas acessem diretamente os repositórios. Quando uma operação precisa alterar algum dado, ela passa primeiro por um serviço, que verifica as permissões e as regras necessárias.

### Classes principais da infraestrutura

- **BancoDeDados:** utiliza o padrão Singleton para manter uma única instância com os repositórios do sistema.
- **Sistema:** funciona como fachada da aplicação. É responsável por organizar os serviços, suas dependências e o usuário que está logado.
- **ControleAcesso:** verifica se o usuário possui permissão para realizar determinada operação.
- **DadosIniciais:** insere os registros utilizados na demonstração do sistema.

## 2. Diagrama de classes

O diagrama abaixo apresenta algumas das principais classes, interfaces e relações existentes no projeto.

O código está escrito em Mermaid, formato que pode ser visualizado pelo GitHub e por editores que possuem suporte a esse tipo de diagrama.

```mermaid
classDiagram
    direction LR

    class Identificavel {<<interface>> +getId() int}
    class Autenticavel {<<interface>> +autenticar(senha) boolean}
    class Agendavel {<<interface>> +getDataHora() LocalDateTime}

    class Usuario {
        <<abstract>>
        -id, nome, email, telefone
        -senhaHash
        -ativo
        +getTipo()* TipoUsuario
        #definirPermissoes()* Set~Permissao~
        +possuiPermissao(p) boolean
    }
    Usuario <|-- Voluntario
    Usuario <|-- Veterinario
    Usuario <|-- Administrador
    Identificavel <|.. Usuario
    Autenticavel <|.. Usuario

    class Animal {
        -nome, especie, raca, idade, porte
        -estadoSaude, statusAdocao, dataResgate
        +alterarStatusAdocao(s)
        +atualizarSaude(e, desc)
    }
    Animal --> "0..1" Voluntario : responsável

    class RegistroMedico {
        <<abstract>>
        -animal, veterinario, data
        +getTipoRegistro()* String
        +getResumo()* String
    }
    RegistroMedico <|-- Consulta
    RegistroMedico <|-- Vacina
    RegistroMedico <|-- Medicamento
    RegistroMedico <|-- Tratamento
    RegistroMedico <|-- Cirurgia
    Agendavel <|.. Consulta
    HistoricoMedico o-- "*" RegistroMedico

    class Atividade {
        <<abstract>>
        -titulo, dataHora, local, vagas, status
        +getTipo()* TipoAtividade
        +getDetalhesEspecificos()* String
    }
    Atividade <|-- FeiraAdocao
    Atividade <|-- CampanhaVacinacao
    Atividade <|-- MutiraoLimpeza
    Atividade <|-- EventoBeneficente
    Atividade <|-- AtividadeApoio
    Atividade *-- "*" Inscricao
    Inscricao --> Voluntario
    Agendavel <|.. Atividade

    Candidato --> "0..1" Voluntario : vinculado
    SolicitacaoAdocao --> Animal
    SolicitacaoAdocao --> Candidato
    Adocao --> SolicitacaoAdocao
    Adocao --> Administrador : aprovadoPor

    class Relatorio {
        <<abstract>>
        +gerar() String  «final»
        #montarConteudo(sb)*
    }
    GeradorRelatorio <|.. Relatorio
    Relatorio <|-- RelatorioAnimaisResgatados
    Relatorio <|-- RelatorioTaxaAdocaoMensal
    Relatorio <|-- RelatorioSaudeAnimal

    class EstrategiaCompatibilidade {<<interface>> +calcular(c, a, hist) ResultadoCompatibilidade}
    EstrategiaCompatibilidade <|.. CompatibilidadePorPerfil
    CompatibilidadeService --> EstrategiaCompatibilidade

    class Repositorio~T~ {<<interface>> +salvar() +buscarPorId() +filtrar(Filtro)}
    class RepositorioEmMemoria~T~ {<<abstract>>}
    Repositorio <|.. RepositorioEmMemoria
    RepositorioEmMemoria <|-- UsuarioRepository
    RepositorioEmMemoria <|-- AnimalRepository
    RepositorioEmMemoria <|-- RegistroMedicoRepository
    RegistroMedicoRepository <|-- VacinaRepository
    RegistroMedicoRepository <|-- ConsultaRepository

    class AbrigoException {+getTitulo() String}
    Exception <|-- AbrigoException
    AbrigoException <|-- AnimalIndisponivelException
    AbrigoException <|-- VacinacaoDuplicadaException
    AbrigoException <|-- PermissaoNegadaException
    AbrigoException <|-- TratamentoCriticoException
    AbrigoException <|-- SolicitacaoInvalidaException
    AbrigoException <|-- DadosObrigatoriosException
```

## 3. Relacionamentos entre as classes

As classes do sistema se relacionam de diferentes maneiras, de acordo com as informações que precisam compartilhar.

| Relação | Tipo | Exemplo |
|---|---|---|
| `Animal` → `Voluntario` | Associação (0..1) | Um animal pode ter um voluntário responsável. |
| `Atividade` ◆→ `Inscricao` | Composição | As inscrições fazem parte de uma atividade. |
| `HistoricoMedico` ◇→ `RegistroMedico` | Agregação | O histórico reúne os registros médicos dos animais. |
| `SolicitacaoAdocao` → `Animal`, `Candidato` | Associação | Uma solicitação relaciona um candidato a um animal. |
| `Adocao` → `SolicitacaoAdocao`, `Administrador` | Associação | A adoção fica vinculada à solicitação aprovada e ao administrador responsável. |
| `Candidato` → `Voluntario` | Associação (0..1) | Um candidato pode estar vinculado a um voluntário. |
| `Notificacao` → `Usuario` ou `TipoUsuario` | Associação | As notificações podem ser