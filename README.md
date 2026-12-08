# API de Controle de Equipamentos de Robótica

- **Autor:** Anderson Vieira dos Santos
- **Repositório:** [4ndersonn/back-end_frameoworks](https://github.com/4ndersonn/back-end_frameoworks)

API REST para cadastrar, consultar, atualizar e excluir equipamentos e componentes de robótica. Cada item registra nome, categoria, código de patrimônio, quantidade em estoque e tensão de operação. A API valida os dados de entrada e responde com `400` para dados inválidos e `404` quando um ID não existe.

## Tecnologias

- Java 21, Spring Boot 3, Spring Web e Spring Data JPA
- PostgreSQL para persistência
- Bean Validation e Spring Boot Actuator (`/actuator/health`)
- JUnit 5, Mockito e MockMvc para testes
- Maven para build, Docker e Docker Compose para execução em containers

## Estrutura do projeto

O pacote base é `br.com.robotica`, em `src/main/java/br/com/robotica`:

| Pacote | Responsabilidade |
| --- | --- |
| `controller` | Expõe os endpoints HTTP em `/api/equipamentos`. |
| `service` | Aplica as regras de negócio e coordena as operações. |
| `repository` | Acessa o PostgreSQL por meio de Spring Data JPA. |
| `model` | Contém a entidade JPA `EquipamentoRobotica`. |
| `dto` | Define os dados de entrada e saída da API. |
| `exception` | Define exceções e respostas globais de erro. |

Os testes ficam em `src/test/java/br/com/robotica`, separados em `service` e `controller`. A configuração da aplicação fica em `src/main/resources/application.properties`.

## Pré-requisitos

- JDK 21 e Maven disponíveis no terminal.
- Docker com Docker Compose para iniciar o PostgreSQL e a API em containers.
- Porta `8080` livre. Para executar o JAR diretamente com o banco do Compose, a porta local `55432` também deve estar livre.

Execute os comandos a seguir na raiz do projeto.

## Testes automatizados

```sh
mvn test
```

Os testes unitários usam Mockito. Os testes de controller usam apenas a fatia MVC do Spring; nenhum deles precisa de PostgreSQL.

## Gerar e executar o JAR

O comando abaixo executa os testes e gera `target/controle-equipamentos-0.0.1-SNAPSHOT.jar`:

```sh
mvn clean package
```

Para executar o JAR fora da IDE, inicie somente o banco do Compose:

```sh
docker compose up -d db
```

No **PowerShell**, passe as variáveis de conexão e inicie a API:

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:55432/robotica_db"
$env:SPRING_DATASOURCE_USERNAME = "postgres"
$env:SPRING_DATASOURCE_PASSWORD = "postgres"
java -jar target/controle-equipamentos-0.0.1-SNAPSHOT.jar
```

No **Bash**, os comandos equivalentes são:

```sh
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:55432/robotica_db
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=postgres
java -jar target/controle-equipamentos-0.0.1-SNAPSHOT.jar
```

Os valores acima correspondem aos padrões locais. Se alterar `POSTGRES_DB`, `POSTGRES_USER` ou `POSTGRES_PASSWORD`, ajuste também as variáveis `SPRING_DATASOURCE_*` para apontar ao mesmo banco e usar as mesmas credenciais.

## Executar API e PostgreSQL com Docker Compose

O arquivo [.env.example](.env.example) lista as variáveis aceitas. Para personalizá-las, copie-o para `.env` e edite os valores. O arquivo `.env` está ignorado pelo Git. Sem ele, o Compose usa os padrões locais.

```sh
mvn clean package
docker compose up --build -d
```

O serviço `db` usa PostgreSQL 16 Alpine e persiste os dados no volume `postgres_data`. O serviço `api` aguarda o banco ficar saudável antes de iniciar. A API fica disponível em `http://localhost:8080`.

Verifique a saúde da aplicação:

```sh
curl -i http://localhost:8080/actuator/health
```

Quando a aplicação estiver pronta, a resposta terá HTTP `200` e `"status":"UP"`. Para encerrar os containers sem apagar o volume de dados, use `docker compose down`.

## Exemplos de requisições

Os exemplos abaixo usam `curl` em Bash (Linux, macOS, Git Bash ou WSL). Substitua os IDs se o banco já tiver registros. Em uma base vazia, os três cadastros normalmente recebem os IDs `1`, `2` e `3`.

### Cadastrar equipamentos — POST

```sh
curl -i -X POST http://localhost:8080/api/equipamentos \
  -H 'Content-Type: application/json' \
  -d '{"nome":"ESP32 DevKit V1 30 Pinos","categoria":"Microcontrolador","codigoPatrimonio":"ROB-001","quantidadeEstoque":5,"tensaoOperacao":"3.3V"}'

curl -i -X POST http://localhost:8080/api/equipamentos \
  -H 'Content-Type: application/json' \
  -d '{"nome":"Ponte H L298N","categoria":"Driver de Motor","codigoPatrimonio":"ROB-002","quantidadeEstoque":3,"tensaoOperacao":"12V"}'

curl -i -X POST http://localhost:8080/api/equipamentos \
  -H 'Content-Type: application/json' \
  -d '{"nome":"Sensor Ultrassônico HC-SR04","categoria":"Sensor","codigoPatrimonio":"ROB-003","quantidadeEstoque":8,"tensaoOperacao":"5V"}'
```

Cada cadastro válido retorna HTTP `201 Created`, o equipamento criado e o cabeçalho `Location`.

### Listar todos — GET

```sh
curl -i http://localhost:8080/api/equipamentos
```

### Buscar por ID — GET

```sh
curl -i http://localhost:8080/api/equipamentos/1
```

### Atualizar por ID — PUT

```sh
curl -i -X PUT http://localhost:8080/api/equipamentos/1 \
  -H 'Content-Type: application/json' \
  -d '{"nome":"ESP32 DevKit V1 30 Pinos","categoria":"Microcontrolador","codigoPatrimonio":"ROB-001","quantidadeEstoque":10,"tensaoOperacao":"3.3V"}'
```

### Excluir por ID — DELETE

```sh
curl -i -X DELETE http://localhost:8080/api/equipamentos/2
```

A exclusão retorna HTTP `204 No Content`.

### Consultar ID inexistente — 404

```sh
curl -i http://localhost:8080/api/equipamentos/999999
```

A API retorna HTTP `404 Not Found` com uma mensagem indicando o ID não encontrado.
