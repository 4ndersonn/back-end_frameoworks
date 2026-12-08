# Evidências de execução

- **Projeto:** API de Controle de Equipamentos de Robótica
- **Data:** 08/12/2026 (horário de Brasília)
- **Ambiente:** Windows, JDK 21, Maven 3.9.16, Docker Engine 29.9.2

Os arquivos vinculados abaixo são saídas capturadas durante a execução neste ambiente. Eles permitem conferir os comandos e as respostas sem depender apenas de uma descrição do resultado. Não foram usadas capturas de tela.

## Testes automatizados

Comando executado: `mvn test`.

**Resultado:** `BUILD SUCCESS`; 7 testes executados, 0 falhas, 0 erros e 0 ignorados. São 5 testes do Service e 2 do Controller. Veja [trechos do resultado Maven](evidencias/maven-resultados.txt). A saída integral fica apenas no ambiente local.

## Build e JAR executável

Comando executado: `mvn clean package`.

**Resultado:** `BUILD SUCCESS`; os 7 testes passaram e o plugin do Spring Boot reempacotou o JAR executável em `target/controle-equipamentos-0.0.1-SNAPSHOT.jar` com dependências em `BOOT-INF/`. Veja [trechos do resultado Maven](evidencias/maven-resultados.txt). O JAR e a saída integral ficam apenas no ambiente local.

O JAR foi iniciado fora da IDE com `java -jar target/controle-equipamentos-0.0.1-SNAPSHOT.jar`, usando o PostgreSQL do Compose em `localhost:55432`. Durante essa execução, `/actuator/health` respondeu **HTTP 200** com `{"status":"UP"}` e `GET /api/equipamentos` respondeu **HTTP 200**. O processo Java foi encerrado após a verificação. Veja [registro da execução](evidencias/jar-execucao.txt), [trechos da inicialização](evidencias/jar-inicializacao.txt), [resposta do health](evidencias/jar-health.http) e [resposta da API](evidencias/jar-equipamentos.http).

## Containers com Docker Compose

Comando executado: `docker compose up --build -d`.

**Resultado:** imagem `projeto1-api` construída; containers `projeto1-api-1` e `projeto1-db-1` iniciados. O banco ficou `healthy` e o volume nomeado `projeto1_postgres_data` foi criado. Veja [trechos do build e inicialização](evidencias/compose-inicializacao.txt), [estado dos serviços](evidencias/compose-ps.txt) e [volume](evidencias/volume.txt).

Com a API em container, foram observadas estas respostas:

| Requisição | Resultado | Arquivo |
| --- | --- | --- |
| `GET /actuator/health` | HTTP 200, `{"status":"UP"}` | [Resposta HTTP](evidencias/compose-health.http) |
| `GET /api/equipamentos` | HTTP 200 | [Resposta HTTP](evidencias/compose-equipamentos.http) |
| `GET /api/equipamentos/999999` | HTTP 404, mensagem de recurso não encontrado | [Resposta HTTP](evidencias/compose-404.http) |

O PostgreSQL usa a porta **5432 dentro da rede Docker** e a porta **55432 apenas no host**. A mudança da porta publicada resolveu um conflito com outro processo local que já usava `5432`.

## Limites destas evidências

Os testes com Mockito verificam regras e respostas HTTP isoladas. O teste do JAR e o teste via Compose confirmam a inicialização, a conexão básica com o banco e as respostas acima. Não foi medido desempenho, nem testada a recuperação após uma queda do banco. O status `UP` representa os indicadores de saúde configurados no instante da consulta.
