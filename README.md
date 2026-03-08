# Desafio Fullstack Integrado - BIP

Este repositório contém a solução completa para o desafio fullstack, que consiste em um sistema de gerenciamento de benefícios com backend em **Spring Boot**, frontend em **Angular** e um módulo legado em **EJB** que foi corrigido e integrado.

## 1. Visão Geral da Arquitetura

A solução foi estruturada em três módulos principais, seguindo as melhores práticas de desenvolvimento de software para garantir manutenibilidade, escalabilidade e robustez.

| Módulo | Tecnologia | Responsabilidade |
| :--- | :--- | :--- |
| `backend-module` | Spring Boot 3 | API REST para CRUD de benefícios e orquestração da transferência. |
| `frontend` | Angular 17 | Interface de usuário (UI) para interação com o sistema. |
| `ejb-module` | EJB 3.2 | Módulo legado com a lógica de negócio crítica de transferência, agora corrigida. |
| `db` | SQL | Scripts para criação do schema e carga inicial de dados. |

## 2. Correção do Bug no EJB (`ejb-module`)

O principal desafio no módulo EJB era uma operação de transferência vulnerável a condições de corrida (*race conditions*) e sem as devidas validações de negócio. A seguir, detalhamos as correções aplicadas no `BeneficioEjbService`.

### Problemas Originais

- **Ausência de Validações**: Não havia verificação de saldo suficiente, valores negativos ou transferência para a mesma conta.
- **Falta de Atomicidade**: A operação não era transacional, podendo resultar em inconsistência de dados (apenas debitar, mas não creditar).
- **Condição de Corrida**: Múltiplas requisições simultâneas poderiam levar a um "lost update", resultando em saldos incorretos.

### Solução Implementada

Para resolver esses problemas, a seguinte abordagem foi adotada:

1.  **Transação Atômica**: A anotação `@TransactionAttribute(TransactionAttributeType.REQUIRED)` foi adicionada ao método `transfer`, garantindo que toda a operação ocorra dentro de uma única transação. Se qualquer erro ocorrer, um rollback completo é executado.

2.  **Lock Pessimista**: Para prevenir condições de corrida, foi utilizado `LockModeType.PESSIMISTIC_WRITE` ao buscar os benefícios de origem e destino. Isso garante que, em um ambiente de alta concorrência, apenas uma transação possa modificar os registros por vez, enfileirando as demais.

3.  **Prevenção de Deadlock**: Os locks são adquiridos sempre na mesma ordem (pelo menor ID), uma estratégia eficaz para evitar deadlocks transacionais.

4.  **Validações Robustas**: Foram adicionadas validações para:
    -   IDs de origem e destino não nulos e diferentes.
    -   Valor da transferência ser positivo.
    -   Existência dos benefícios no banco de dados.
    -   Saldo suficiente no benefício de origem.

## 3. Backend (`backend-module`)

O backend foi desenvolvido com **Spring Boot 3** e segue uma arquitetura em camadas (Controller, Service, Repository) para separação de responsabilidades.

### Principais Características

-   **API REST Completa**: Endpoints para operações CRUD (Create, Read, Update, Delete) e para a transferência de valores.
-   **Documentação com Swagger**: A API está documentada com OpenAPI 3.0, e a UI do Swagger pode ser acessada em `/swagger-ui.html`.
-   **Validação de Entrada**: Utiliza Bean Validation para validar todas as requisições, retornando mensagens de erro claras (HTTP 422).
-   **Tratamento de Exceções Centralizado**: Um `@RestControllerAdvice` captura exceções e as converte em respostas de erro padronizadas.
-   **Integração com EJB**: O `BeneficioService` do Spring Boot atua como um orquestrador, delegando a lógica de transferência para o `BeneficioEjbService` corrigido.
-   **Testes Unitários e de Integração**: Cobertura de testes robusta para garantir a qualidade e a estabilidade do código.

## 4. Frontend (`frontend`)

O frontend foi construído com **Angular 17** em modo *standalone*, utilizando componentes modernos e reativos.

### Principais Características

-   **Componentização**: A UI é dividida em componentes reutilizáveis (`BeneficioListComponent`, `BeneficioFormComponent`, `TransferenciaFormComponent`).
-   **Reactivity com RxJS**: A comunicação com o backend é feita de forma assíncrona utilizando `Observables`.
-   **Roteamento**: O `Angular Router` gerencia a navegação entre as diferentes telas da aplicação.
-   **Formulários Reativos**: Os formulários de criação, edição e transferência utilizam `ReactiveFormsModule` com validações client-side e feedback de erros server-side.
-   **UI Limpa e Responsiva**: Estilização focada na usabilidade, com feedback claro para o usuário em todas as operações.

## 5. Como Executar o Projeto

### Pré-requisitos

-   Java 17 ou superior
-   Maven 3.8 ou superior
-   Node.js 18 ou superior
-   Angular CLI 17 ou superior

### Passos para Execução

1.  **Clone o repositório**:

    ```bash
    git clone https://github.com/gloliveira/bip-teste-integrado.git
    cd bip-teste-integrado
    ```

2.  **Compile os módulos Maven**:

    ```bash
    # A partir da raiz do projeto
    mvn clean install
    ```

3.  **Execute o backend Spring Boot**:

    ```bash
    cd backend-module
    mvn spring-boot:run
    ```

    A API estará disponível em `http://localhost:8080`.

4.  **Execute o frontend Angular**:

    Em um novo terminal:

    ```bash
    cd frontend
    npm install
    npm start
    ```

    A aplicação estará disponível em `http://localhost:4200`.

