# Git, branches, pull requests e integração contínua

Durante o desenvolvimento do projeto, utilizamos Git e GitHub para organizar as alterações no código e acompanhar o trabalho realizado pela equipe.

O enunciado da disciplina considera como ponto extra o uso dessas ferramentas desde o início do desenvolvimento. Para isso, é importante que todos os integrantes participem, façam seus próprios commits e utilizem branches e Pull Requests.

O projeto já possui algumas configurações preparadas:

- `.gitignore`: evita que arquivos temporários, pastas de compilação e configurações locais da IDE sejam enviados ao repositório.
- `.github/workflows/build.yml`: configura o GitHub Actions para compilar o projeto, executar os 17 testes e gerar o JAR quando houver push ou Pull Request para `main` e `develop`.

## 1. Criando o repositório

Uma pessoa da equipe pode criar o repositório no GitHub e enviar a estrutura inicial do projeto.

No terminal, dentro da pasta do projeto, execute:

```bash
git init
git add .gitignore README.md .github .vscode compilar.* executar.* testar.*
git commit -m "chore: estrutura inicial do projeto e CI"
git branch -M main
git remote add origin https://github.com/<usuario>/lar-de-patas.git
git push -u origin main
```

Depois, crie a branch `develop`:

```bash
git checkout -b develop
git push -u origin develop
```

Após essa etapa, os outros integrantes devem ser adicionados ao repositório como colaboradores, nas configurações do GitHub, em **Settings > Collaborators**.

Também é possível proteger a branch `main` em **Settings > Branches**, exigindo revisão por Pull Request e aprovação das verificações automáticas.

## 2. Trabalhando com branches

Cada integrante pode ficar responsável por uma parte do sistema e desenvolver suas alterações em uma branch separada.

Uma divisão possível é:

| Integrante | Branch | Responsabilidade |
|---|---|---|
| A | `feature/model-e-utils` | Usuários, animais, utilitários e exceções |
| B | `feature/adocao` | Adoções, candidatos e compatibilidade |
| C | `feature/saude` | Consultas, vacinas, medicamentos e tratamentos |
| D | `feature/eventos-relatorios` | Atividades, eventos e relatórios |

Antes de começar uma tarefa, atualize sua branch com a versão mais recente de `develop`:

```bash
git checkout develop
git pull
```

Depois, crie sua branch:

```bash
git checkout -b feature/saude
```

Faça as alterações necessárias e adicione os arquivos ao Git:

```bash
git add src/br/ufc/crateus/abrigo/model/saude
```

Registre as alterações:

```bash
git commit -m "feat(saude): registros médicos com herança de RegistroMedico"
```

Por último, envie a branch para o GitHub:

```bash
git push -u origin feature/saude
```

## 3. Criando Pull Requests

Depois de enviar a branch, o integrante deve acessar o GitHub e abrir um Pull Request.

O objetivo é solicitar que as alterações da branch sejam incorporadas à `develop`.

Durante esse processo, outro integrante pode revisar o código, fazer observações e solicitar correções antes da integração.

O fluxo de trabalho fica assim:

```text
Branch de funcionalidade
          |
          v
     Pull Request
          |
          v
       develop
          |
          v
     Pull Request
          |
          v
        main
```

Antes de integrar as alterações, é importante conferir se os testes passaram e se não existem problemas de compil