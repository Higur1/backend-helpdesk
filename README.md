# Helpdesk API

[![CI](https://github.com/Higur1/backend-helpdesk/actions/workflows/ci.yml/badge.svg)](https://github.com/Higur1/backend-helpdesk/actions/workflows/ci.yml)

API REST de um sistema de helpdesk para abertura, atendimento e acompanhamento de chamados técnicos. O sistema atende três perfis de usuário, administradores, técnicos e clientes, com controle de acesso por perfil em cada endpoint e autenticação stateless com JWT.

Este é o backend do projeto. O frontend em Angular fica no repositório [front-helpdesk](https://github.com/Higur1/front-helpdesk).

## O que o projeto tem

- **Autenticação e autorização com JWT**: login retorna o token no header `Authorization`, senhas armazenadas com BCrypt e acesso controlado por perfil com `@PreAuthorize` em cada recurso.
- **Regras de negócio no service**: unicidade de CPF e e-mail validada na criação e na atualização, deleção bloqueada para clientes e técnicos com chamados em aberto e fechamento de chamado preenchendo a data de encerramento automaticamente.
- **Modelo de domínio com herança JPA**: `Person` é a entidade base de `Customer` e `Technician`, com herança `JOINED` e perfis acumuláveis por usuário.
- **Erros padronizados**: todas as exceções passam por um `@ControllerAdvice` e retornam JSON estruturado, incluindo a lista de campos inválidos nas falhas de validação.
- **Testes e cobertura**: 233 testes automatizados, 95% de cobertura de instruções e 97% de cobertura de branches pelo JaCoCo, com a suíte completa rodando no GitHub Actions a cada push e pull request.

## Tecnologias

| Área | Tecnologia |
|---|---|
| Linguagem | Java 11 |
| Framework | Spring Boot 2.3.12 |
| Segurança | Spring Security e JWT (jjwt 0.7.0), assinatura HS512 |
| Persistência | Spring Data JPA e Hibernate |
| Banco de dados | MySQL 8 no perfil `dev`, H2 em memória no perfil `test` |
| Validação | Bean Validation, incluindo validação de CPF |
| Build | Maven, com wrapper incluso |
| Testes | JUnit 5, Mockito, MockMvc e TestRestTemplate |
| Cobertura | JaCoCo |
| Integração contínua | GitHub Actions |

## Arquitetura

O projeto segue a arquitetura em camadas clássica do Spring Boot, com responsabilidades bem separadas:

```
resources/     Controllers REST, recebem a requisição e delegam ao service
service/       Regras de negócio
repository/    Interfaces Spring Data JPA
domain/        Entidades, DTOs, enums, mappers e validators
security/      Filtros JWT de autenticação e autorização, UserDetails
config/        SecurityConfig e configuração dos perfis dev e test
```

Alguns pontos da estrutura:

- **DTOs de entrada e saída**: cada entidade tem DTO de requisição, com as anotações de validação, e DTO de resposta, sem expor a entidade nem campos sensíveis como a senha.
- **Mappers manuais**: a conversão entre entidade e DTO é código explícito, sem biblioteca de mapeamento, o que deixa o fluxo fácil de seguir e de testar.
- **Validators dedicados**: as regras de unicidade de CPF e e-mail e a proteção contra deleção com chamados em aberto vivem em classes próprias, testadas isoladamente.
- **Enums salvos como número**: `Profile`, `Status` e `Priority` são gravados no banco como inteiros e convertidos na borda da aplicação.

### Modelo de domínio

```
Person (abstrata, herança JOINED)
├── Technician    possui a lista de tickets atribuídos
└── Customer      possui a lista de tickets abertos

Ticket
├── Customer      ManyToOne, quem abriu o chamado
├── Technician    ManyToOne, quem atende o chamado
├── Priority      LOW, MEDIUM ou HIGH
└── Status        OPEN, PROCEEDING ou CLOSED
```

Com a herança `JOINED`, existe uma tabela `person` com os campos comuns e tabelas separadas para `technician` e `customer`. A autenticação consulta o `PersonRepository`, então qualquer pessoa cadastrada, cliente, técnico ou administrador, faz login pelo mesmo endpoint.

### Perfis de acesso

| Perfil | Código | Role no Spring Security |
|---|---|---|
| ADMIN | 0 | `ROLE_ADMIN` |
| CUSTOMER | 1 | `ROLE_CUSTOMER` |
| TECHNICIAN | 2 | `ROLE_TECHNICIAN` |

Os perfis ficam numa tabela `profiles` como coleção de inteiros, e um usuário pode acumular mais de um. No seed de dados, por exemplo, existem técnicos com `ADMIN` e `TECHNICIAN` ao mesmo tempo.

## Autenticação

O fluxo é completamente stateless, sem sessão no servidor:

1. O cliente envia `POST /login` com e-mail e senha em JSON.
2. O `JWTAuthenticationFilter` autentica as credenciais pelo `AuthenticationManager`, conferindo a senha com BCrypt.
3. Em caso de sucesso, o token JWT volta no header `Authorization: Bearer <token>`.
4. As requisições seguintes enviam esse header.
5. O `JWTAuthorizationFilter` valida a assinatura e a expiração do token e popula o `SecurityContext` com os perfis do usuário.

Credencial inválida retorna `401` com JSON de erro padronizado. Rota protegida sem token retorna `403`, e token válido sem o perfil exigido pelo endpoint também retorna `403`.

## Endpoints

### Autenticação

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| POST | `/login` | Público | Autentica e retorna o JWT no header `Authorization` |

### Clientes

| Método | Rota | Perfis | Descrição |
|---|---|---|---|
| GET | `/customers` | ADMIN, TECHNICIAN | Lista todos os clientes |
| GET | `/customers/{id}` | ADMIN, TECHNICIAN | Busca um cliente pelo id |
| POST | `/customers` | ADMIN, TECHNICIAN | Cadastra um cliente |
| PUT | `/customers/{id}` | ADMIN, TECHNICIAN | Atualiza um cliente |
| DELETE | `/customers/{id}` | ADMIN, TECHNICIAN | Remove um cliente, bloqueado com chamados em aberto |

### Técnicos

| Método | Rota | Perfis | Descrição |
|---|---|---|---|
| GET | `/technicians` | ADMIN | Lista todos os técnicos |
| GET | `/technicians/{id}` | ADMIN | Busca um técnico pelo id |
| POST | `/technicians` | ADMIN | Cadastra um técnico |
| PUT | `/technicians/{id}` | ADMIN | Atualiza um técnico |
| DELETE | `/technicians/{id}` | ADMIN | Remove um técnico, bloqueado com chamados em aberto |

### Chamados

| Método | Rota | Perfis | Descrição |
|---|---|---|---|
| GET | `/tickets` | ADMIN, TECHNICIAN | Lista todos os chamados |
| GET | `/tickets/{id}` | ADMIN, TECHNICIAN | Busca um chamado pelo id |
| POST | `/tickets` | ADMIN, TECHNICIAN, CUSTOMER | Abre um chamado |
| PUT | `/tickets/{id}` | ADMIN, TECHNICIAN | Atualiza um chamado, incluindo cliente e técnico responsáveis |

Ao mudar o status de um chamado para `CLOSED`, o campo `closedAt` é preenchido com a data atual. Se o chamado for reaberto, `closedAt` volta a ficar vazio. Manter um chamado fechado numa edição preserva a data de fechamento original.

## Regras de negócio

- **CPF e e-mail únicos**: a unicidade é validada na criação e na atualização. Na atualização, a checagem só roda quando o campo muda, para não acusar conflito com o próprio registro.
- **Deleção protegida**: cliente ou técnico com chamado `OPEN` ou `PROCEEDING` não pode ser removido. Com todos os chamados fechados, a remoção é permitida.
- **Senha com BCrypt**: a senha nunca é gravada em texto puro. Na atualização, se o valor enviado for igual ao hash já salvo, ele não é codificado de novo.
- **Chamado sempre com cliente e técnico válidos**: abrir ou atualizar um chamado com cliente ou técnico inexistente retorna erro, sem gravar nada.

## Tratamento de erros

Todas as exceções são interceptadas pelo `ResourceExceptionHandler` e retornam o mesmo formato de JSON:

```json
{
  "timestamp": "2026-12-23T01:58:00",
  "status": 404,
  "error": "Object Not Found",
  "message": "Object Not Found!",
  "path": "/customers/99"
}
```

Falhas de validação retornam `400` com a lista detalhada dos campos inválidos e a mensagem de cada um. Conflitos de integridade, como CPF ou e-mail duplicado, também retornam `400` no mesmo formato.

## Como rodar

### Pré-requisitos

- Java 11 ou superior
- Maven 3.6 ou superior, ou o wrapper `./mvnw` incluso no projeto
- MySQL 8, apenas para o perfil `dev`

### Variáveis de ambiente

| Variável | Descrição |
|---|---|
| `JWT_SECRET` | Chave usada para assinar os tokens JWT |
| `EXPIRATION_TIME` | Tempo de expiração do token, em milissegundos |
| `DB_DEV_URL` | URL JDBC do MySQL, apenas no perfil `dev` |
| `DB_DEV_USERNAME` | Usuário do banco, apenas no perfil `dev` |
| `DB_DEV_PASSWORD` | Senha do banco, apenas no perfil `dev` |

### Perfil test, sem configuração externa

Roda com H2 em memória e os dados de exemplo já cadastrados:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=test
```

O console do H2 fica em `http://localhost:8080/h2-console`, com JDBC URL `jdbc:h2:mem:testdb`, usuário `sa` e senha vazia. O console só é público nesse perfil.

### Perfil dev, com MySQL

```bash
export JWT_SECRET=minha-chave-secreta
export EXPIRATION_TIME=86400000
export DB_DEV_URL=jdbc:mysql://localhost:3306/helpdesk
export DB_DEV_USERNAME=root
export DB_DEV_PASSWORD=senha

./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### Build

```bash
./mvnw clean package
java -jar target/helpdesk-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
```

## Testes e cobertura

A suíte tem **233 testes** em 32 arquivos, com **95% de cobertura de instruções** e **97% de cobertura de branches** medidos pelo JaCoCo:

| Camada | O que é testado |
|---|---|
| Services | Regras de negócio de clientes, técnicos e chamados, incluindo conflitos, deleção protegida e ciclo de vida do chamado |
| Validators | Unicidade de CPF e e-mail e proteção contra deleção com chamados em aberto |
| Controllers | Status HTTP, corpo JSON, header `Location` na criação e erros de validação, com MockMvc |
| Segurança | Geração e validação de JWT, filtros de autenticação e autorização e integração da configuração de segurança subindo a aplicação completa |
| Domínio e DTOs | Entidades, enums, mappers e validação dos DTOs de requisição |
| Repositório | Consultas do `PersonRepository` contra H2 |

```bash
./mvnw test
```

O relatório de cobertura é gerado em `target/site/jacoco/index.html` ao final da execução. Todo push e pull request para a `master` roda a suíte completa no GitHub Actions.

## Dados de exemplo

Ao iniciar nos perfis `dev` ou `test`, o banco já vem com 12 técnicos, 12 clientes e 10 chamados em estados variados, para explorar a API sem precisar cadastrar nada.

| E-mail | Senha | Perfis |
|---|---|---|
| `higor@mail.com` | `123` | ADMIN e TECHNICIAN |
| `linus@mail.com` | `234` | TECHNICIAN |
| `torvalds@mail.com` | `abc` | CUSTOMER |

## Estrutura de pastas

```
io.github.higur.helpdesk
├── config/          SecurityConfig, DevConfig e TestConfig
├── domain/          Entidades, enums, DTOs, mappers e validators
├── repository/      Interfaces Spring Data JPA
├── resources/       Controllers REST e tratamento de exceções
├── security/        Filtros JWT, JWTUtils e UserDetails
└── service/         Regras de negócio e seed de dados
```

## Autor

**Higor Amaral Hungria**, desenvolvedor backend Java e Spring Boot.

- GitHub: [github.com/Higur1](https://github.com/Higur1)
- LinkedIn: [linkedin.com/in/higorhungria](https://www.linkedin.com/in/higorhungria)
