# Sistema de Gerenciamento de Abrigos e Resgates de Animais

## Sobre o projeto

Este projeto foi desenvolvido como trabalho final da disciplina de Programação Orientada a Objetos (POO), do curso de Sistemas de Informação da Universidade Federal do Ceará (UFC), Campus de Crateús.

A proposta é desenvolver um sistema em Java para auxiliar no gerenciamento de abrigos e instituições que trabalham com animais resgatados.

O sistema reúne funcionalidades para cadastrar animais, controlar adoções, organizar consultas veterinárias, gerenciar voluntários e acompanhar as atividades realizadas pelo abrigo.

## Funcionalidades

- Cadastro, consulta, edição e remoção de animais.
- Gerenciamento de voluntários, veterinários e administradores.
- Registro e acompanhamento de solicitações de adoção.
- Controle de consultas e vacinação dos animais.
- Cadastro de eventos e atividades.
- Gerenciamento de notificações.
- Consulta de relatórios e informações do abrigo.
- Verificação de compatibilidade entre animais e possíveis adotantes.

## Organização do projeto

O código está dividido em pacotes para facilitar a organização e a manutenção:

- `main`: contém as classes responsáveis pela inicialização do sistema.
- `model`: reúne as classes que representam os dados e entidades do projeto.
- `repository`: responsável pelo armazenamento e consulta dos registros.
- `service`: contém as regras e operações do sistema.
- `view`: reúne as telas e menus utilizados na interação com o usuário.
- `exception`: contém as exceções utilizadas para tratar situações específicas.
- `interfaces`: reúne as interfaces implementadas pelas classes do sistema.

## Regras de negócio

O sistema possui algumas regras para evitar operações incorretas:

1. Animais que já foram adotados não podem ser removidos do histórico.
2. Não é permitido registrar a mesma vacinação duas vezes na mesma data.
3. Não é possível solicitar a adoção de um animal indisponível.
4. Somente veterinários podem alterar informações relacionadas à saúde dos animais.
5. A aprovação de adoções é uma responsabilidade do administrador.
6. Animais em tratamento crítico não podem ficar disponíveis para adoção.

## Tecnologias utilizadas

- Java
- Programação Orientada a Objetos
- Git e GitHub
- Visual Studio Code
- Java Swing e JOptionPane para as interfaces gráficas

## Como executar

1. Baixe ou clone o repositório.
2. Abra a pasta do projeto no Visual Studio Code.
3. Verifique se o Java está instalado e configurado.
4. Abra a classe principal `Sistema.java`.
5. Execute o método `main` para iniciar o sistema.

## Objetivo acadêmico

Além de desenvolver uma aplicação funcional, o projeto permite colocar em prática os conteúdos estudados na disciplina, como encapsulamento, herança, polimorfismo, abstração, interfaces, tratamento de exceções e organização de classes e pacotes.

## Equipe
## Equipe

- Willian Sousa Bezerra
- Francisca Mirele Ferreira Batista

Projeto desenvolvido como atividade da disciplina de Programação Orientada a Objetos (POO), na Universidade Federal do Ceará (UFC) – Campus de Crateús.