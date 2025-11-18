# 🏦 Fintech Core: Plataforma de Transações em Microsserviços

## Visão Geral do Projeto

Este projeto demonstra a arquitetura de microsserviços usando um stack heterogêneo (Polyglot Persistence e Polyglot Programming) para simular uma plataforma de validação e processamento de transações financeiras em tempo real.

O foco é na comunicação segura entre sistemas legados (Java) e sistemas modernos (Node/Angular).

## 🚀 Arquitetura e Fluxo de Dados (Full-Stack)

A aplicação é dividida em 4 serviços principais:

1.  **Frontend (Angular):** Interface do usuário (Dashboard) com autenticação JWT e comunicação em tempo real via WebSockets.
2.  **API Gateway (Node.js 18):** Atua como o ponto de entrada. Gerencia OAuth/JWT, salva dados transacionais (PostgreSQL) e orquestra a comunicação com o Core Service.
3.  **Core Rules Service (Java 8/Spring Boot 2.7):** O motor de regras de negócio. Responsável pela validação de transações e lógica antifraude.
4.  **Bancos de Dados:** PostgreSQL (Dados Relacionais/Transacionais) e MongoDB (Regras Dinâmicas).

**Fluxo de uma Transação:** `Angular (Token) -> Node.js (Pending/Postgres) -> Java (API Key/Mongo Validation) -> Node.js (Update/Socket.io) -> Angular (Aprovado/Rejeitado).`

## 💻 Stack Tecnológico Principal

| Componente | Linguagem | Framework/Ferramenta | Função |
| :--- | :--- | :--- | :--- |
| **Frontend** | TypeScript | Angular | UI, WebSockets (Socket.io Client) |
| **API Gateway** | Node.js 18 | Express, Passport.js, PostgreSQL | Autenticação, Orquestração |
| **Core Service** | Java 8 | Spring Boot 2.7, Spring Security | Regras de Negócio, Validação MVEL |
| **Persistência** | N/A | PostgreSQL, MongoDB | Transações e Regras Dinâmicas |

## ⚙️ Como Rodar Localmente

1.  Garanta que o PostgreSQL e o MongoDB estejam rodando na porta padrão.
2.  **Backend Java:** `cd financial-dashboard` e execute `.\mvnw spring-boot:run`
3.  **Backend Node:** `cd api-gateway-node` e execute `node index.js`
4.  **Frontend Angular:** `cd fintech-frontend` e execute `ng serve`