# Fase Tres: Agendamento de Consultas Hospitalares

Backend desenvolvido para o Tech Challenge da Fase 3 da FIAP. O sistema permite registrar, editar e consultar atendimentos médicos, com acesso controlado para médicos, enfermeiros e pacientes.

## Situação do projeto

| Requisito | Situação |
|---|---|
| Autenticação e níveis de acesso | Implementado |
| Agendamento e histórico com GraphQL | Implementado |
| Serviço de notificações | Pendente |
| Comunicação assíncrona entre os serviços | Pendente |
| Collection do Postman | Pendente |

## Tecnologias

- Java 21
- Spring Boot 4.1.2
- Spring Security com JWT (chaves RSA)
- Spring for GraphQL
- Spring Data JPA
- Banco H2 em memória
- Lombok
- Maven

## Arquitetura

A aplicação é organizada em camadas:

```
Cliente → Controller → Service → Repository → Banco H2
```

| Pacote | Responsabilidade |
|---|---|
| `config` | Regras de segurança e configuração do JWT |
| `controller` | Endpoints REST e operações GraphQL |
| `dto` | Dados de entrada das operações |
| `entity` | Entidades salvas no banco |
| `exception` | Tratamento dos erros do GraphQL |
| `repository` | Acesso ao banco |
| `service` | Regras de negócio |

O schema do GraphQL está em `src/main/resources/graphql/schema.graphqls`.

## Como executar

### 1. Pré-requisitos

- JDK 21
- Git
- OpenSSL (no Windows, já vem com o Git Bash)

Não é preciso instalar o Maven, porque o projeto usa o Maven Wrapper.

### 2. Clonar o repositório

```bash
git clone https://github.com/Carolpsa/Fase-Tres.git
cd Fase-Tres
```

### 3. Gerar as chaves do JWT

As chaves não ficam no repositório por segurança. **Sem elas, a aplicação não inicia.** Na raiz do projeto, execute (no Windows, use o Git Bash):

```bash
mkdir -p keys
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out keys/private.key
openssl rsa -in keys/private.key -pubout -out keys/public.key
```

Para usar chaves em outro local, defina as variáveis de ambiente `JWT_PRIVATE_KEY` e `JWT_PUBLIC_KEY`, por exemplo `file:/caminho/private.key`.

### 4. Iniciar a aplicação

Linux, macOS ou Git Bash:

```bash
./mvnw spring-boot:run
```

Windows (PowerShell):

```powershell
.\mvnw.cmd spring-boot:run
```

A aplicação fica disponível em `http://localhost:8080`.

## Usuários de teste

Criados automaticamente pelo arquivo `data.sql`:

| Id | Usuário | Perfil | Senha |
|---|---|---|---|
| 1 | `Dr. João Silva` | MEDICO | `senha123` |
| 2 | `Enf. Maria Santos` | ENFERMEIRO | `senha456` |
| 3 | `Pac. Carlos Oliveira` | PACIENTE | `senha789` |

O banco fica em memória: os dados voltam ao estado inicial a cada reinício.

## Autenticação

1. Envie `POST /auth` com **Basic Auth** (usuário e senha).
2. A resposta é o token JWT, em texto puro, válido por 1 hora.
3. Envie o token nas demais requisições:

```
Authorization: Bearer SEU_TOKEN
```

## Níveis de acesso

| Operação | Médico | Enfermeiro | Paciente |
|---|:---:|:---:|:---:|
| `consultaPorId` | Sim | Sim | Não |
| `consultasPorPaciente` | Sim | Sim | Não |
| `minhasConsultas` | Não | Não | Sim |
| `registrarConsulta` | Sim | Sim | Não |
| `editarConsulta` | Sim | Sim | Não |

Em `minhasConsultas`, o paciente é identificado pelo token. Por isso, ele só vê as próprias consultas.

## Endpoints

| Método | URL | Acesso | Descrição |
|---|---|---|---|
| POST | `/auth` | Basic Auth | Gera o token JWT |
| POST | `/graphql` | Token JWT | Todas as operações GraphQL |
| GET | `/graphiql` | Público | Página para testar o GraphQL (as operações exigem token) |
| GET | `/h2-console` | Público | Console do banco, só para desenvolvimento |

Para entrar no console do H2, use a URL `jdbc:h2:mem:testdb`, o usuário `sa` e a senha `password`.

## Operações GraphQL

No GraphiQL, informe o token na aba **Headers**:

```json
{ "Authorization": "Bearer SEU_TOKEN" }
```

### Registrar uma consulta

```graphql
mutation {
  registrarConsulta(input: {
    pacienteId: 3
    medicoId: 1
    dataHora: "2027-03-10T14:30"
    observacao: "Primeira consulta"
  }) {
    id
    dataHora
    paciente { nome }
    medico { nome }
  }
}
```

### Editar uma consulta

Só os campos enviados são alterados.

```graphql
mutation {
  editarConsulta(id: 2, input: { dataHora: "2027-06-20T09:00" }) {
    id
    dataHora
    observacao
  }
}
```

### Buscar uma consulta por id

```graphql
query {
  consultaPorId(id: 1) {
    dataHora
    observacao
    paciente { nome }
  }
}
```

### Listar as consultas de um paciente

Com `apenasFuturas: true`, retorna só as próximas. Sem esse parâmetro, retorna o histórico completo.

```graphql
query {
  consultasPorPaciente(pacienteId: 3, apenasFuturas: true) {
    id
    dataHora
    observacao
  }
}
```

### Listar as próprias consultas (paciente)

```graphql
query {
  minhasConsultas {
    dataHora
    observacao
    medico { nome }
  }
}
```

## Regras e erros

- A data deve ser futura e estar no formato `2027-03-10T14:30`.
- O `pacienteId` deve ser de um usuário PACIENTE, e o `medicoId`, de um MEDICO.

| Situação | Resposta |
|---|---|
| Requisição sem token ou com token inválido | HTTP 401 |
| Perfil sem permissão para a operação | Erro `FORBIDDEN` |
| Dados inválidos ou registro não encontrado | Erro `BAD_REQUEST` |

Os erros `FORBIDDEN` e `BAD_REQUEST` vêm no campo `errors` da resposta do GraphQL, normalmente com HTTP 200.