# Validation as a Service (VaaS)

Uma aplicação robusta construída sobre **Quarkus** e **Kotlin**, com suporte a **PostgreSQL** (produção), **HSQLDB** (desenvolvimento), versionamento de API e integração com abstrações de validadores de identidade.

## Tecnologias e Arquitetura
- **Kotlin 2.0+**
- **Quarkus 3+**
- **Hibernate ORM com Panache** (Padrão DAO/Repository)
- **HSQLDB** (Em Memória para o Profile `%dev`)
- **PostgreSQL** (Profile `%prod`)
- **OpenAPI / Swagger** para documentação 

## Requisitos Atendidos
- **Persistência**: RDBMS (JPA Panache).
- **APIs Versionadas**: `/v1/source` e `/v1/validation`.
- **ACL (Access Control List)**: Fontes têm indicativo se são públicas ou privadas. Para fontes privadas, é informada a lista de `client_ids` permitidos.
- **Checagem de ACL**: O header HTTP `X-Client-Id` é validado recursivamente nos testes.
- **Autenticação Dupla (Dual Auth)**: A Credencial do Source agora suporta enum `BASIC` e `OAUTH2`.
- **OCP nas Validações**: Pattern Strategy utilizado para acomodar os validadores base (Registration Validation, Facial, Documental, etc).
- **Totalmente Stateless**: O container processa chamadas individualmente sem armazenar sessão no backend (Pronto para escalar).

## Arquitetura e Modelagem

Os detalhes de engenharia de software da aplicação, abordando os Design Patterns e relacionamentos entre Entidades, assim como Padrões Estruturais e de Banco de Dados foram extraídos para uma documentação dedicada.

🔗 **Consulte a Documentação de Arquitetura completa com Diagramas VaaS aqui**: [docs/architecture.md](docs/architecture.md)

## Como Executar Localmente (HSQLDB)

Para rodar em modo desenvolvimento, o banco HSQLDB já sobe automaticamente em memória ao instanciar o app com a URI `jdbc:hsqldb:mem:vaas`:

```bash
# Necessório apenas Java 21+ instalado.
# No Windows execute:
mvnw.cmd quarkus:dev
# No Linux/Mac execute:
./mvnw quarkus:dev
```
A aplicação estará disponível em `http://localhost:8080`.

### Usando banco PostgreSQL em Produção (Profile `%prod`)

Para inicializar a base de dados de produção, utilize o script disponibilizado em [`src/main/resources/schema.sql`](src/main/resources/schema.sql) para realizar a criação (DDL) das tabelas no seu PostgreSQL.

Para plugar a aplicação ao seu banco conectando em produção, é necessário definir as seguintes **Variáveis de Ambiente**:

- `QUARKUS_PROFILE`: Define o profile ativo. Deve ser sempre `prod`.
- `DB_URL`: A string de conexão JDBC com o PostgreSQL. (Padrão: `jdbc:postgresql://localhost:5432/vaas`)
- `DB_USER`: O usuário do banco de dados. (Padrão: `postgres`)
- `DB_PASSWORD`: A senha do usuário do banco de dados. (Padrão: `postgres`)

Exemplo de execução via Docker setando as variáveis de ambiente:

```bash
docker run -e QUARKUS_PROFILE=prod \
           -e DB_URL=jdbc:postgresql://host.docker.internal:5432/vaas \
           -e DB_USER=my_user \
           -e DB_PASSWORD=my_password \
           -p 8080:8080 vaas-api
```

Exemplo de execução do binário `.jar` (JVM):

```bash
export QUARKUS_PROFILE=prod
export DB_URL=jdbc:postgresql://localhost:5432/vaas_prod
export DB_USER=my_user
export DB_PASSWORD=my_password
java -jar target/quarkus-app/quarkus-run.jar
```

## Como Gerar Imagem Docker (RNF-07)

Criamos um `Dockerfile` multi-stage pronto para containerizar o app:

```bash
docker build -t vaas-api .
docker run -i --rm -p 8080:8080 vaas-api
```

## Swagger UI / OpenAPI

🔗 **URL**: [http://localhost:8080/swagger-ui/](http://localhost:8080/swagger-ui/)

## Cobertura de Testes (Jacoco)

A aplicação conta com o plugin Jacoco integrado no ecossistema do Quarkus (`quarkus-jacoco`).

Para rodar os testes e gerar um relatório completo de cobertura (Coverage) do projeto inteiro:
```bash
mvn clean verify
```

Após o build com sucesso, o report interativo em formato HTML estará disponível na pasta:
👉 `target/jacoco-report/index.html`. Você pode abrir este arquivo diretamente no seu navegador ver detalhes da saúde das classes testadas.

## Próximos Passos

Atividades elencadas que ainda precisam ser implementadas para colocar a aplicação em Produção:

🔗 **Consulte a Lista de Tarefas / Checklist de Produção (VaaS) aqui:** [TODO.md](TODO.md)
