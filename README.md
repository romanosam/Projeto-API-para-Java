# API de Produtos (Spring Boot)

API REST para cadastro de produtos, feita com **Java 21** e **Spring Boot 3.5**. Tem CRUD completo, validação com mensagens em português, erros padronizados (RFC 9457), banco H2 em memória para rodar sem instalar nada e perfil PostgreSQL pronto para uso com Docker e documentação interativa com Swagger (OpenAPI 3).

É o back-end de um pequeno sistema com dois clientes: o painel web [produtos-web](https://github.com/romanosam/produtos-web) e o app desktop [Gerenciador de Produtos](https://github.com/romanosam/Gerenciador-de-Produtos-GUI-DB-).

![Java](https://img.shields.io/badge/Java-21-007396)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F)
![OpenAPI](https://img.shields.io/badge/OpenAPI-3-6BA539)
![CI](https://github.com/romanosam/Projeto-API-para-Java/actions/workflows/ci.yml/badge.svg)
![Licença](https://img.shields.io/badge/licen%C3%A7a-MIT-green)

## Endpoints

| Método | Rota | O que faz | Resposta |
| --- | --- | --- | --- |
| `GET` | `/api/produtos` | lista todos os produtos | `200` |
| `GET` | `/api/produtos/{id}` | busca um produto | `200` ou `404` |
| `POST` | `/api/produtos` | cria um produto | `201` com o cabeçalho `Location` |
| `PUT` | `/api/produtos/{id}` | atualiza um produto | `200`, `400` ou `404` |
| `DELETE` | `/api/produtos/{id}` | exclui um produto | `204` ou `404` |
| `GET` | `/actuator/health` | verifica se a aplicação está no ar | `200` |
| `GET` | `/swagger-ui.html` | documentação interativa (Swagger UI) | `200` |
| `GET` | `/v3/api-docs` | especificação OpenAPI em JSON | `200` |

### Exemplo

```bash
curl -X POST http://localhost:8080/api/produtos \
  -H "Content-Type: application/json" \
  -d '{"nome": "Teclado Mecânico", "quantidade": 10, "preco": 249.90}'
```

```json
{
  "id": 1,
  "nome": "Teclado Mecânico",
  "quantidade": 10,
  "preco": 249.90
}
```

### Validação e erros

| Campo | Regra |
| --- | --- |
| `nome` | obrigatório, até 120 caracteres |
| `quantidade` | obrigatória, zero ou mais |
| `preco` | obrigatório, zero ou mais, até 2 casas decimais |

Os erros seguem o formato Problem Details. Enviando `{"nome": "", "quantidade": -1, "preco": -5}`:

```json
{
  "title": "Dados inválidos",
  "status": 400,
  "detail": "Há campos inválidos na requisição",
  "erros": {
    "nome": "O nome é obrigatório",
    "quantidade": "A quantidade não pode ser negativa",
    "preco": "O preço não pode ser negativo"
  }
}
```

Um id que não existe devolve `404` com `"detail": "Produto não encontrado com id 99"`, e um JSON malformado ou um id não numérico devolve `400`.

## Como executar

### Opção 1: com Maven (precisa de Java 21 e Maven)

```bash
git clone https://github.com/romanosam/Projeto-API-para-Java.git
cd Projeto-API-para-Java
mvn spring-boot:run
```

A API sobe em `http://localhost:8080` com o banco H2 em memória. Os dados somem ao reiniciar.

Abra **http://localhost:8080/swagger-ui.html** para ver e testar todas as rotas pelo navegador, sem Postman.

### Opção 2: com Docker (API + PostgreSQL, sem instalar Java nem Maven)

```bash
docker compose up --build
```

Sobe um PostgreSQL 16 e a API com o perfil `postgres`. Para trocar a senha do banco: `DB_PASSWORD=outra_senha docker compose up --build`.

### Usando outro PostgreSQL

Rode com o perfil `postgres` e informe a conexão por variáveis de ambiente (veja `application-postgres.properties`):

```bash
SPRING_PROFILES_ACTIVE=postgres DB_URL=jdbc:postgresql://localhost:5432/produtos \
DB_USER=postgres DB_PASSWORD=sua_senha mvn spring-boot:run
```

### Gerar o .jar

```bash
mvn clean package
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

## Testes

```bash
mvn verify
```

| Teste | O que cobre |
| --- | --- |
| `ProdutoServiceTest` | regras do serviço com repositório simulado (Mockito) |
| `ProdutoControllerTest` | status HTTP, JSON, validação e erros da camada web (`@WebMvcTest`) |
| `ProdutoApiIntegrationTest` | aplicação inteira com H2: ciclo criar, ler, atualizar, listar e excluir, além de CORS e health |

Os testes rodam sozinhos no GitHub Actions a cada push (`.github/workflows/ci.yml`).

## CI/CD

| Workflow | Quando roda | O que faz |
| --- | --- | --- |
| `ci.yml` | a cada push e pull request | compila com Java 21, roda os testes e guarda o relatório e o `.jar` |
| `docker-publish.yml` | ao criar uma tag `v*` (ex.: `v1.0.0`) ou manualmente | roda os testes e publica a imagem no GitHub Container Registry (`ghcr.io`) |

```bash
git tag v1.0.0
git push origin v1.0.0
```

## Estrutura

```text
src/main/java/com/example/demo/
├── controller/   ProdutoController: rotas REST
├── service/      ProdutoService: regras de negócio
├── repository/   ProdutoRepository: acesso ao banco (Spring Data JPA)
├── entity/       Produto: entidade JPA
├── dto/          ProdutoDTO (entrada validada) e ProdutoResponse (saída)
├── exception/    ResourceNotFoundException e GlobalExceptionHandler
└── config/       CorsConfig (origens liberadas) e OpenApiConfig (Swagger)
docs/             coleção do Postman
```

A entidade JPA não é exposta pela API: a entrada usa `ProdutoDTO` e a saída usa `ProdutoResponse`, então o contrato do JSON não depende do modelo do banco.

## Clientes da API

```text
              ┌──────────────────────────────┐
              │  API de Produtos (este repo) │
              └──────────────┬───────────────┘
                  HTTP + JSON│
         ┌───────────────────┴───────────────────┐
┌────────┴─────────────┐              ┌──────────┴─────────────┐
│ produtos-web         │              │ Gerenciador de Produtos│
│ painel no navegador  │              │ app desktop (Tkinter)  │
└──────────────────────┘              └────────────────────────┘
```

| Cliente | Stack | Como usa a API |
| --- | --- | --- |
| [produtos-web](https://github.com/romanosam/produtos-web) | HTML, CSS e JavaScript | `fetch` direto do navegador; as origens liberadas ficam em `app.cors.allowed-origins`, em `application.properties` |
| [Gerenciador de Produtos](https://github.com/romanosam/Gerenciador-de-Produtos-GUI-DB-) | Python e Tkinter | `python AppGUI.py --api http://localhost:8080`; o CI daquele repositório sobe esta API e roda um teste de contrato contra ela |

## Próximos passos

- Autenticação com Spring Security e JWT.
- Paginação e busca por nome na listagem.
- Migrações de banco com Flyway no lugar de `ddl-auto=update`.

## Licença

Distribuído sob a licença MIT. Veja o arquivo [LICENSE](LICENSE).
