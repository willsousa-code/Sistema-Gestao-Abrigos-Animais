# Guia de testes (manual e automático)

Este documento reúne os procedimentos utilizados para testar o sistema Lar de Patas. A ideia é verificar se as funcionalidades estão funcionando corretamente e se as regras de negócio são respeitadas em cada perfil de acesso.

## 1. Testes automáticos

Para executar os testes, utilize o arquivo correspondente ao seu sistema operacional:

- Windows: `testar.bat`
- Linux/macOS: `./testar.sh`

Ao final da execução, o terminal deverá apresentar os resultados dos testes. O resultado esperado é de 17 testes aprovados e nenhuma falha.

Exemplo:

```text
[OK]    Login válido, senha errada e conta desativada
[OK]    Cadastro de usuários e validação de campos
...
Aprovados: 17 | Falhas: 0
```

Cada teste carrega novamente os dados de exemplo antes de começar. Dessa forma, as alterações feitas durante um teste não interferem nos seguintes.

## 2. Roteiro de testes manuais

Os testes abaixo devem ser realizados diretamente na aplicação, seguindo as etapas e conferindo os resultados apresentados.

**Importante:** os dados do sistema ficam armazenados em memória. Portanto, sempre que a aplicação for reiniciada, as informações voltam ao estado inicial.

### 2.1 Menu principal e acesso como visitante

1. Abra o sistema e confira se o menu principal apresenta as opções de 1 a 4, além da opção 0 para encerrar.
2. Acesse **3 - Visualizar animais disponíveis**:
   - Pesquise por `th` e verifique se o animal Thor aparece.
   - Teste os filtros de espécie: Cão, Gato e Outros.
   - Experimente também os filtros de raça e porte.
   - Dê dois cliques em um animal para abrir a tela com seus detalhes.
3. Tente clicar em **Solicitar adoção** sem estar conectado. O sistema deverá perguntar se deseja fazer login.
4. Acesse **4 - Sobre o sistema** e confira as informações do abrigo.
5. Escolha **0 - Encerrar programa**. A tela de encerramento deverá aparecer, com o botão *Fazer logout* desativado, já que não existe usuário conectado.

### 2.2 Cadastro e login

1. Acesse **2 - Realizar cadastro**, escolha o perfil *Veterinário* e tente cadastrar sem preencher os campos. O sistema deverá apresentar a mensagem **"Dados obrigatórios ausentes"**.
2. Preencha o formulário utilizando senhas diferentes nos campos de senha e confirmação. O cadastro deverá ser recusado.
3. Tente utilizar o e-mail `vet@abrigo.org`. Como ele já está cadastrado, o sistema deverá informar o problema.
4. Faça um cadastro com informações válidas. Ao concluir, deverá aparecer uma mensagem de sucesso, e a tela de login deverá abrir com o e-mail preenchido.
5. Na tela de login, informe uma senha incorreta e confira se aparece **"Falha no login"**.
6. Tente entrar com `lucas@abrigo.org` e a senha `vol123`. O sistema deverá informar que a conta está desativada.

### 2.3 Testes com o perfil de voluntário

**Acesso:** `voluntario@abrigo.org` / `vol123`

| Funcionalidade | Procedimento e resultado esperado |
|---|---|
| Início | Conferir os indicadores, as notificações recentes, os alertas de eventos próximos e a lista de próximos eventos |
| Animais disponíveis | Acessar *Recomendados para mim* e verificar se os animais aparecem ordenados pela compatibilidade com o perfil |
| Solicitar adoção | Conferir a lista de animais por compatibilidade, selecionar Nina, clicar em *Solicitar adoção*, informar o motivo e confirmar o pedido |
| Solicitação duplicada | Tentar solicitar novamente a adoção de Nina. O sistema deverá apresentar **"Solicitação de adoção inválida"**, pois já existe um pedido pendente |
| Minhas solicitações | Conferir os pedidos de Nina (Pendente) e Paçoca. Cancelar o pedido de Nina e verificar se ela volta ao status *Disponível* |
| Participar de eventos | Selecionar *Campanha de Vacinação*, clicar em **PARTICIPAR** e conferir a confirmação da inscrição. Ao tentar participar novamente, deverá aparecer um erro informando que a inscrição já foi realizada |
| Atividades de apoio | Acessar a aba correspondente e realizar a inscrição em *Passeio com os cães* |
| Histórico de participações | Conferir as participações anteriores (feira, mutirão e transporte) e as novas inscrições realizadas |
| Meus animais | Verificar se Bob e Amora aparecem sob a responsabilidade de Carlos |
| Notificações | Conferir se as notificações não lidas aparecem com **[!]**. Utilizar *Marcar todas como lidas* e verificar se o contador é zerado |
| Sair | Encerrar a sessão e conferir a tela de encerramento. O botão *Fazer logout* deverá permitir sair da conta |

### 2.4 Testes com o perfil de veterinário

**Acesso:** `vet@abrigo.org` / `vet123`

| Funcionalidade | Procedimento e resultado esperado |
|---|---|
| Consultar animais | Selecionar Rex e abrir o *Histórico médico*. Conferir os registros de consulta de emergência, cirurgia, tratamento crítico e medicamento |
| Registrar vacinação | Selecionar Thor, acessar *Registrar vacinação* e cadastrar `V10 (polivalente)` com a data atual. O sistema deverá confirmar o registro |
| Vacinação duplicada | Tentar registrar novamente a mesma vacina para Thor na mesma data. Deverá aparecer **"Vacinação duplicada"** (regra 2), e o formulário deverá ser aberto novamente |
| Novo tratamento | Selecionar Mel, iniciar um tratamento e marcar a opção **Tratamento crítico**. Mel deverá passar para *Tratamento crítico* e *Indisponível* (regra 6). O administrador também deverá receber uma notificação |
| Registrar atendimento | Registrar um atendimento com data futura. A consulta deverá ficar como *Agendada*. O administrador e o voluntário responsável deverão receber a notificação "Consulta veterinária agendada" |
| Concluir consulta | Selecionar a consulta agendada de Simba e utilizar *Concluir consulta agendada*. O status deverá mudar para *Realizada* |
| Atualizar tratamento | Selecionar o tratamento de Rex, clicar em *Concluir* e escolher *Em observação*. Rex deverá sair do estado crítico, mas continuará indisponível até que o administrador faça a liberação |
| Medicamentos | Testar as opções *Prescrever medicamento* e *Encerrar prescrição*. A lista de medicamentos em uso deverá ser atualizada |
| Consultar vacinações | Acessar *Registrar vacinação* e marcar **Somente reforços próximos**. A lista deverá apresentar Thor, Mel (a vencer) e Nina (vencida) |
| Relatório médico | Acessar *Emitir relatório médico*, selecionar Rex, abrir *Relatório do animal* e utilizar *Exportar .txt*. O arquivo deverá ser salvo |

### 2.5 Testes com o perfil de administrador

**Acesso:** `admin@abrigo.org` / `admin123`

| Funcionalidade | Procedimento e resultado esperado |
|---|---|
| Cadastrar animal | Acessar *Gerenciar animais* e tentar cadastrar um animal sem preencher a raça. O sistema deverá apresentar um erro de dados obrigatórios |
| Cadastro de animal saudável | Cadastrar um animal saudável e conferir a mensagem de sucesso. Todos os usuários deverão receber a notificação "Novo animal disponível" |
| Cadastro de animal em tratamento crítico | Cadastrar um animal nessa condição e verificar se ele entra automaticamente como *Indisponível* |
| Remover animal adotado | Selecionar Luna, que já foi adotada, e tentar removê-la. O sistema deverá apresentar **"Registro protegido"** (regra 1) |
| Remover animal sem histórico de adoção | Selecionar Pipoca e removê-la. A operação deverá ser concluída, pois ela não possui histórico de adoção |
| Alterar status de animal crítico | Selecionar Rex e tentar alterar seu status para *Disponível*. O sistema deverá impedir a operação e apresentar **"Animal em tratamento crítico"** (regra 6) |
| Definir responsável | Selecionar Bob e definir Mariana como responsável. Mariana deverá receber uma notificação |
| Sugerir adotantes | Selecionar Thor e acessar *Sugerir adotantes*. O sistema deverá apresentar um ranking com a explicação dos critérios utilizados |
| Editar animal | Abrir a edição de um animal e verificar se os campos relacionados à saúde permanecem bloqueados (regra 4) |
| Criar administrador | Acessar *Gerenciar usuários*, escolher *Novo usuário* e cadastrar outro administrador |
| Desativar a própria conta | Tentar desativar a conta do administrador conectado. O sistema deverá impedir a operação e apresentar **"Usuário sem permissão"** |
| Remover usuário com histórico | Tentar remover Carlos. Como existe histórico associado, o sistema deverá proteger o registro. Para esse caso, utilize *Ativar/desativar* |
| Aprovar adoção | Acessar *Aprovar adoções*, selecionar a solicitação de Thor e aprovar. Thor deverá passar para *Adotado*, e Fernanda deverá receber uma notificação |
| Aprovar adoção de animal crítico | Tentar aprovar uma solicitação de um animal que esteja em tratamento crítico, como Paçoca após o veterinário marcar essa condição. O sistema deverá apresentar **"Animal em tratamento crítico"** |
| Rejeitar adoção sem justificativa | Tentar rejeitar uma solicitação sem informar o motivo. O sistema deverá apresentar um erro de dados obrigatórios |
| Candidato externo | Na aba *Candidatos*, utilizar *Cadastrar candidato* e depois *Registrar solicitação* para criar um pedido de um candidato externo |
| Registrar devolução | Na aba *Histórico*, selecionar a adoção de Tom e registrar a devolução. Tom deverá voltar ao status *Disponível*, enquanto a adoção continuará no histórico como *Devolvido* |
| Criar evento com data passada | Acessar *Gerenciar eventos* e tentar cadastrar uma Feira de Adoção com data anterior à atual. O sistema deverá informar que o evento precisa ter uma data futura |
| Criar evento válido | Cadastrar um evento com informações válidas e conferir se todos os usuários recebem uma notificação |
| Registrar participação em atividade | Acessar *Atividades de apoio*, selecionar *Banho solidário* (já realizado), abrir *Participantes* e registrar falta para Pedro. Depois, marcar a atividade como realizada. Mariana deverá aparecer como *Participou* e Pedro como *Faltou* |
| Relatórios | Acessar as opções de 1 a 7 e conferir a geração dos relatórios em texto e a possibilidade de exportação em `.txt` |
| Estatísticas | Conferir os 10 indicadores e os 3 gráficos apresentados pelo sistema |
| Enviar aviso geral | Acessar *Notificações* e utilizar *Enviar aviso geral*. O aviso deverá chegar aos usuários do perfil escolhido |
| Informações do abrigo | Tentar definir uma capacidade menor que a quantidade atual de animais. O sistema deverá impedir a alteração e apresentar um erro de validação |

### 2.6 Verificação de permissões

Além de conferir se cada perfil consegue executar suas próprias funções, também é importante testar se ele não consegue acessar operações que pertencem a outros perfis.

As telas já apresentam somente as ações disponíveis para cada tipo de usuário. Mesmo assim, os serviços verificam as permissões antes de executar cada operação.

Os testes automáticos também verificam essas restrições.

As situações que devem ser verificadas são:

- **Voluntário:** não pode aprovar adoções nem registrar vacinações.
- **Veterinário:** não pode cadastrar animais nem acessar relatórios gerenciais.
- **Administrador:** não pode alterar informações médicas dos animais.

Essas verificações ajudam a garantir que as regras de acesso sejam respeitadas mesmo quando alguém tenta executar uma operação fora das opções disponíveis na interface.