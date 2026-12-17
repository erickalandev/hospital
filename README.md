# Hospital — Agendamento e Notificações

Sistema de gerenciamento de consultas hospitalares composto por dois microsserviços Spring Boot: **Agendamento**, responsável por usuários e consultas, e **Notificação**, que consome eventos de consulta e envia e-mails. PostgreSQL armazena os dados do agendamento; RabbitMQ integra os serviços de forma assíncrona.

## Arquitetura

```text
Cliente (REST / GraphQL)
          |
          v
Agendamento (Java 21, Spring Boot) -----> PostgreSQL
          |
          | evento JSON: notificacao_exchange
          | routing key: notificacao.enviar
          v
RabbitMQ -----> Notificação (consumer) -----> SMTP (e-mail)
```

- **Agendamento** (`agendamento/`): API REST para cadastro de médicos, enfermeiros e pacientes; API GraphQL para consultas; persistência via Spring Data JPA/Hibernate.
- **Notificação** (`notificacao/`): consumidor RabbitMQ, sem endpoints HTTP de negócio identificados. Envia e-mail quando uma consulta é criada ou editada.
- **PostgreSQL**: banco do serviço Agendamento. O Hibernate está configurado com `ddl-auto: update`.
- **RabbitMQ**: transporte assíncrono. O consumer escuta `notificacao_email_queue`, ligada ao exchange `notificacao_exchange`.

## Tecnologias

- Java 21 e Spring Boot
- Spring MVC, Spring GraphQL, Spring Security e Spring Data JPA
- PostgreSQL
- RabbitMQ
- Docker Compose

## Serviços e portas locais

| Serviço | Porta local | Uso |
|---|---:|---|
| Agendamento | `8080` | API; contexto `/api/v1` |
| Notificação | `8081` | Serviço consumidor de mensagens |
| PostgreSQL do projeto | `5433` | Banco `dev` (porta interna Docker `5432`) |
| RabbitMQ AMQP | `5672` | Comunicação entre microsserviços |
| RabbitMQ Management | `15672` | Interface de gerenciamento |

## Requisitos

- Docker Desktop com Docker Compose v2, iniciado.
- Credenciais de uma conta SMTP. Para Gmail, use uma **senha de app** se a conta exigir autenticação em duas etapas; não use a senha normal da conta.

## Configuração e execução com Docker

Execute os comandos a partir da pasta raiz do projeto (a pasta que contém `docker-compose.yml`). Crie um arquivo `.env` nessa pasta com suas credenciais SMTP e, se necessário, altere os valores locais de banco e RabbitMQ:

```dotenv
# Obrigatórias para iniciar o serviço de notificações
MAIL_USERNAME=seu-email@exemplo.com
MAIL_PASSWORD=sua-senha-de-app-smtp

# Opcionais: estes valores são os padrões para desenvolvimento local
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
POSTGRES_USER=postgres
POSTGRES_DB=dev
POSTGRES_PASSWORD=postgres
RABBITMQ_USER=hospital
RABBITMQ_PASSWORD=hospital
```

`MAIL_USERNAME` e `MAIL_PASSWORD` são obrigatórias: o Compose interrompe a inicialização se não forem definidas. As demais variáveis têm padrões no `docker-compose.yml`. Não versione o `.env` nem use as credenciais padrão em produção.

Construa as imagens e inicie os serviços em segundo plano:

```powershell
docker compose up --build -d
```

Verifique os containers e acompanhe os logs:

```powershell
docker compose ps
docker compose logs -f agendamento-app notificacao-app
```

Para parar os serviços sem apagar os dados persistidos:

```powershell
docker compose down
```

Os dados ficam nos volumes `db_data` e `rabbit_data`. Para apagar também os volumes — **isso remove os dados do banco e das filas** — use `docker compose down -v`.

### Credenciais locais padrão

Com o `.env` acima (ou sem definir as variáveis opcionais), o PostgreSQL do projeto usa usuário `postgres`, senha `postgres` e banco `dev`; o RabbitMQ usa usuário `hospital` e senha `hospital`. A interface do RabbitMQ fica em [http://localhost:15672](http://localhost:15672). São valores apenas para desenvolvimento local.

## API de Agendamento

A URL base é `http://localhost:8080/api/v1`. Os endpoints de cadastro REST aceitam JSON e estão liberados sem autenticação para permitir o cadastro inicial:

| Método | Caminho | Finalidade | Autenticação |
|---|---|---|---|
| `POST` | `/usuarios/cadastro-medico` | Cadastrar médico | Não |
| `POST` | `/usuarios/cadastro-enfermeiro` | Cadastrar enfermeiro | Não |
| `POST` | `/usuarios/cadastro-paciente` | Cadastrar paciente | Não |

Exemplos de corpos JSON (campos esperados):

**Médico**

```json
{
  "nome": "Ana Silva",
  "email": "ana@example.com",
  "contato": "11999990000",
  "crm": "CRM12345",
  "especialidade": "Cardiologia",
  "senha": "troque-esta-senha"
}
```

**Enfermeiro**

```json
{
  "nome": "João Santos",
  "contato": "11999990001",
  "email": "joao@example.com",
  "coren": "COREN12345",
  "setor": "Clínica",
  "senha": "troque-esta-senha"
}
```

**Paciente**

```json
{
  "nome": "Maria Souza",
  "email": "maria@example.com",
  "contato": "11999990002",
  "cpf": "12345678900",
  "senha": "troque-esta-senha",
  "endereco": {
    "rua": "Rua Exemplo",
    "cidade": "São Paulo",
    "estado": "SP",
    "cep": "01000-000",
    "numero": "100",
    "complemento": "Apto 10"
  }
}
```

### GraphQL — consultas

O endpoint GraphQL é `POST http://localhost:8080/api/v1/graphql`. A interface GraphiQL está habilitada e normalmente fica em `http://localhost:8080/api/v1/graphiql`.

| Operação | Descrição | Perfil exigido |
|---|---|---|
| `buscarConsultaPorId(idConsulta: ID!)` | Busca uma consulta pelo ID | Médico ou enfermeiro |
| `buscarTodasConsultas` | Lista consultas; para paciente, retorna apenas as próprias | Usuário autenticado |
| `registrarConsulta(consulta: RegistrarConsultaInput!)` | Agenda consulta por CPF, CRM e COREN | Enfermeiro |
| `editarConsulta(consulta: EditarConsultaInput!)` | Edita consulta | Médico |

Exemplo de mutation para cadastrar consulta (data/hora no formato `yyyy-MM-dd'T'HH:mm:ss`):

```graphql
mutation {
  registrarConsulta(consulta: {
    cpfPaciente: "12345678900"
    crmMedico: "CRM12345"
    corenEnfermeiro: "COREN12345"
    dataHoraMarcada: "2030-05-20T14:30:00"
    descricao: "Consulta de retorno"
  }) {
    id
    dataHoraMarcada
    descricao
  }
}
```

A criação valida se a data está no futuro e impede conflito de horário para paciente, médico ou enfermeiro. Criações e edições publicam notificações no RabbitMQ.

> **Observação sobre edição:** o schema GraphQL atual de `EditarConsultaInput` exige `idConsulta`, `descricao`, `prescricaoMedica` e `observacao`, mas não expõe `dataHoraMarcada`, embora o DTO Java tenha esse campo. Para mudar o horário via API, o schema precisa ser alinhado com o DTO.

### Autenticação e documentação da API

- O Spring Security aceita HTTP Basic e JWT Bearer. Os endpoints `/usuarios/**` são públicos; as demais rotas exigem autenticação.
- As senhas de usuários são armazenadas com BCrypt. Para HTTP Basic, use o e-mail cadastrado como usuário e a senha informada no cadastro.
- **Atenção:** os endpoints de cadastro retornam entidades diretamente. Como a entidade de usuário possui um getter para `senha`, a resposta pode incluir o hash BCrypt. Não exponha esses endpoints publicamente em produção antes de usar DTOs de resposta que removam esse campo.
- As operações de consulta também aplicam autorização por perfil: enfermeiro agenda, médico edita; médico e enfermeiro consultam por ID. Pacientes veem apenas suas próprias consultas na listagem.
- Há uma regra permitindo `/auth/login`, mas não foi encontrado um controller para emitir token nesse caminho. Portanto, não há fluxo de obtenção de JWT documentado no projeto; HTTP Basic é a opção disponível para testes.
- OpenAPI: `http://localhost:8080/api/v1/v3/api-docs`. Swagger UI: `http://localhost:8080/api/v1/swagger-ui.html`.

## Fluxo de notificações

1. Agendamento grava a consulta no PostgreSQL.
2. Agendamento publica uma mensagem JSON no exchange `notificacao_exchange`, com a routing key `notificacao.enviar`.
3. Notificação consome a mensagem da fila `notificacao_email_queue` e envia um e-mail ao paciente pelo SMTP configurado.

O serviço Notificação não possui API HTTP de negócio identificada; sua porta `8081` é a porta configurada para a aplicação consumidora.

## Desenvolvimento e testes sem Docker

Cada microsserviço possui Maven Wrapper. É necessário ter Java 21; execute os comandos na raiz do repositório:

```powershell
Push-Location .\agendamento
.\mvnw.cmd test
Pop-Location

Push-Location .\notificacao
.\mvnw.cmd test
Pop-Location
```

Para executar localmente, inicie PostgreSQL e RabbitMQ primeiro, configure as variáveis correspondentes (incluindo as variáveis SMTP para Notificação) e execute o wrapper de cada serviço com `spring-boot:run`. Dentro do Docker, os serviços se encontram pelos nomes `postgres` e `rabbitmq`; fora dele, ajuste os hosts para `localhost` e use as portas publicadas pelo Compose.



