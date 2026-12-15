# API de Produtos — Spring Boot

[![CI](https://github.com/romanosam/Projeto-API-para-Java/actions/workflows/ci.yml/badge.svg)](https://github.com/romanosam/Projeto-API-para-Java/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-brightgreen)

API REST para cadastro de produtos (CRUD), construída com **Java 21** e **Spring Boot 3.5**.
O projeto segue a arquitetura em camadas (controller → service → repository), valida os dados de
entrada, padroniza as respostas de erro e é documentado com **OpenAPI/Swagger**.

## Tecnologias

- Java 21
- Spring Boot 3.5 (Web, Data JPA, Validation, Actuator)
- Banco H2 em memória
- springdoc-openapi (Swagger UI)
- Lombok
- JUnit 5, Mockito, AssertJ e MockMvc
- Maven Wrapper e GitHub Actions (CI)

## Estrutura

```
src/main/java/com/example/demo
├── config/        # Configuração do OpenAPI (Swagger)
├── controller/    # Endpoints REST
├── dto/           # Objetos de entrada com regras de validação
├── entity/        # Entidade JPA Produto
├── exception/     # Exceções e tratamento global de erros (@RestControllerAdvice)
├── repository/    # Acesso a dados com Spring Data JPA
└── service/       # Regras de negócio
```

## Como executar

Pré-requisito: **JDK 21**. Não é preciso instalar o Maven, porque o projeto usa o Maven Wrapper.

```bash
git clone https://github.com/romanosam/Projeto-API-para-Java.git
cd Projeto-API-para-Java

# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080`.

| Recurso | Endereço |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Especificação OpenAPI (JSON) | http://localhost:8080/v3/api-docs |
| Health check | http://localhost:8080/actuator/health |

## Endpoints

| Método | Rota | Descrição | Respostas |
|---|---|---|---|
| GET | `/api/produtos` | Lista todos os produtos | 200 |
| GET | `/api/produtos/{id}` | Busca um produto pelo id | 200, 404 |
| POST | `/api/produtos` | Cadastra um produto | 201, 400 |
| PUT | `/api/produtos/{id}` | Atualiza um produto | 200, 400, 404 |
| DELETE | `/api/produtos/{id}` | Remove um produto | 204, 404 |

### Regras de validação

| Campo | Regra |
|---|---|
| `nome` | obrigatório, até 120 caracteres |
| `quantidade` | obrigatória, maior ou igual a zero |
| `preco` | obrigatório, maior ou igual a zero |

## Exemplos de requisição

### Cadastrar um produto

```bash
curl -i -X POST http://localhost:8080/api/produtos \
  -H "Content-Type: application/json" \
  -d '{"nome": "Teclado mecânico", "quantidade": 10, "preco": 249.90}'
```

```http
HTTP/1.1 201
Location: http://localhost:8080/api/produtos/1
Content-Type: application/json

{"id":1,"nome":"Teclado mecânico","quantidade":10,"preco":249.90}
```

### Listar produtos

```bash
curl http://localhost:8080/api/produtos
```

```json
[{"id":1,"nome":"Teclado mecânico","quantidade":10,"preco":249.90}]
```

### Buscar por id

```bash
curl http://localhost:8080/api/produtos/1
```

### Atualizar

```bash
curl -X PUT http://localhost:8080/api/produtos/1 \
  -H "Content-Type: application/json" \
  -d '{"nome": "Teclado mecânico RGB", "quantidade": 8, "preco": 279.90}'
```

### Remover

```bash
curl -i -X DELETE http://localhost:8080/api/produtos/1
# HTTP/1.1 204
```

## Tratamento de erros

Todos os erros seguem o mesmo formato, definido em `GlobalExceptionHandler`.

Produto inexistente (`GET /api/produtos/99`), status **404**:

```json
{
  "timestamp": "2026-12-15T14:01:31.281",
  "status": 404,
  "erro": "Not Found",
  "mensagem": "Produto não encontrado com id 99",
  "caminho": "/api/produtos/99"
}
```

Dados inválidos (`POST` com `{"nome": "", "quantidade": -1}`), status **400**:

```json
{
  "timestamp": "2026-12-15T14:01:31.307",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Dados inválidos",
  "caminho": "/api/produtos",
  "campos": {
    "nome": "O nome é obrigatório",
    "quantidade": "A quantidade não pode ser negativa",
    "preco": "O preço é obrigatório"
  }
}
```

## Testes

```bash
./mvnw test
```

São 22 testes automatizados:

- **`ProdutoServiceTest`**: testes unitários das regras de negócio, com o repositório simulado pelo Mockito.
- **`ProdutoControllerTest`**: testes da camada web com `@WebMvcTest` e MockMvc, incluindo status HTTP, validação e formato dos erros.
- **`ProdutoApiIntegrationTest`**: sobe a aplicação completa com o H2 e percorre o ciclo criar → buscar → atualizar → remover, além de verificar a documentação OpenAPI.

Os testes rodam automaticamente no GitHub Actions a cada push e pull request.

## Banco de dados

Por padrão a aplicação usa o **H2 em memória**, então os dados somem quando ela é reiniciada.
O arquivo `application.properties` traz, comentado, um exemplo de configuração para PostgreSQL.

## Autor

Desenvolvido por [romanosam](https://github.com/romanosam), estudante de Análise e Desenvolvimento de Sistemas.
