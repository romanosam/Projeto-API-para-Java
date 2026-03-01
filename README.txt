# Projeto Java - Demo

Este é um projeto de exemplo Spring Boot que expõe uma API REST para gerenciar produtos.

## Tecnologias
- Java 21
- Spring Boot 3.5.11
- Spring Data JPA
- H2 (banco em memória)
- Maven

## Como executar
1. Compile e execute com Maven:
   ```sh
   mvn clean spring-boot:run
   ```
2. A aplicação inicializará em `http://localhost:8080`.

## Endpoints disponíveis
- `GET /api/produtos` - listar todos os produtos
- `GET /api/produtos/{id}` - obter produto por ID
- `POST /api/produtos` - criar novo produto
- `PUT /api/produtos/{id}` - atualizar produto
- `DELETE /api/produtos/{id}` - deletar produto

Também há o actuator em `/actuator`.

## Banco de dados
O projeto utiliza H2 em memória (`jdbc:h2:mem:testdb`). Os dados são perdidos ao parar a aplicação.

## Observações
- Use uma ferramenta como Postman, curl ou `Invoke-RestMethod` para testar os endpoints.
- O comando `curl` nativo do PowerShell é um alias; use `curl.exe` ou `Invoke-RestMethod` para requisições HTTP reais.
