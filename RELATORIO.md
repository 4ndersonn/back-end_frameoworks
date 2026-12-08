# Relatório — testes, aplicação executável, Docker e observabilidade

- **Projeto:** API de Controle de Equipamentos de Robótica
- **Modalidade:** individual
- **Aluno:** Anderson Vieira dos Santos
- **Repositório individual:** [4ndersonn/back-end_frameoworks](https://github.com/4ndersonn/back-end_frameoworks)
- **Data da pesquisa e da verificação local:** 08/12/2026

## 1. Introdução e questão central

Esta API cadastra equipamentos e componentes de robótica, como ESP32, drivers de motor e sensores. Cada registro possui ID, nome, categoria, código de patrimônio, quantidade em estoque e tensão de operação. O projeto usa Java 21, Spring Boot 3, Spring Data JPA e PostgreSQL. As rotas REST estão em `EquipamentoRoboticaController`; as regras de negócio, em `EquipamentoRoboticaService`; e o acesso aos dados, em `EquipamentoRoboticaRepository`.

**Questão central:** para uma API funcionar de modo confiável em outros ambientes, é preciso verificar seu comportamento com testes, produzir um artefato executável reproduzível, receber configurações do ambiente, reunir API e banco com uma forma clara de inicialização e observar falhas por logs e indicadores de saúde. Cada recurso resolve uma parte do problema; nenhum deles, isoladamente, prova que toda a aplicação funciona. [Maven — ciclo de build](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html), [Spring Boot — configuração externa](https://docs.spring.io/spring-boot/3.4/reference/features/external-config.html), [Spring Boot — Actuator](https://docs.spring.io/spring-boot/3.4/reference/actuator/endpoints.html).

## 2. Parte I — pesquisa sobre testes automatizados

1. **O que é um teste automatizado?** É um programa que executa uma condição de entrada, compara o resultado com um comportamento esperado e sinaliza falha sem depender de uma pessoa para repetir os passos. Neste projeto, `EquipamentoRoboticaServiceTest` verifica cadastro, busca, atualização e erros por meio de JUnit 5. [JUnit — asserções](https://docs.junit.org/5.11.4/api/org.junit.jupiter.api/org/junit/jupiter/api/Assertions.html).

2. **Teste manual e teste automatizado.** No teste manual, alguém faz requisições e interpreta as respostas; ele é útil para exploração e experiência de uso. No automatizado, os passos e expectativas ficam em código e podem ser repetidos após cada mudança. Os exemplos `curl` do `README.md` apoiam a checagem manual; os testes JUnit detectam regressões de modo repetível.

3. **Arrange, Act e Assert.** `Arrange` prepara dados e configura dependências; `Act` chama o comportamento testado; `Assert` compara o resultado com o esperado. Todos os métodos de teste deste projeto trazem esses três comentários. A separação facilita localizar se uma falha veio da preparação, da operação ou da expectativa.

4. **Função do JUnit.** JUnit 5 identifica métodos anotados com `@Test`, executa os testes e fornece asserções como `assertEquals`, `assertNotNull` e `assertThrows`. O Maven executa esses testes na fase `test`. [JUnit — asserções](https://docs.junit.org/5.11.4/api/org.junit.jupiter.api/org/junit/jupiter/api/Assertions.html), [Maven — ciclo de build](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html).

5. **Função do Mockito.** Mockito cria objetos simulados, define respostas para chamadas e verifica interações. Aqui ele simula `EquipamentoRoboticaRepository` para que o teste do Service controle o resultado de `save` e `findById`. [Mockito — documentação](https://site.mockito.org/).

6. **O que é um Mock?** É um objeto de teste que assume o papel de uma dependência. O `repository` anotado com `@Mock` não consulta a tabela real: ele responde conforme o cenário configurado no teste. [Mockito — documentação](https://site.mockito.org/).

7. **Por que o teste unitário de Service não depende de PostgreSQL?** O objetivo é isolar as regras do Service. Se o banco estivesse envolvido, uma indisponibilidade, migração ou dado residual poderia causar falha sem defeito na regra. A integração com PostgreSQL precisa de verificação própria; os testes unitários não a substituem. Neste projeto, o Repository é simulado com Mockito. [Mockito — documentação](https://site.mockito.org/).

8. **Diferença entre `@Mock` e `@InjectMocks`.** `@Mock` cria a dependência simulada (`repository`). `@InjectMocks` cria o objeto em teste (`service`) e injeta nele os mocks compatíveis. Assim, o Service real executa sua lógica com um Repository controlado pelo teste. [Mockito — documentação](https://site.mockito.org/).

9. **`when(...).thenReturn(...)`, `verify(...)` e `assertThrows(...)`.** O primeiro define o retorno do Mock, como `findById(1L)` devolvendo um equipamento. `verify` confirma que uma chamada ocorreu ou não ocorreu, como `save` uma vez ou `never().save(...)`. `assertThrows` confirma a classe da exceção lançada, usada para ID inexistente e estoque negativo. [Mockito — documentação](https://site.mockito.org/), [JUnit — asserções](https://docs.junit.org/5.11.4/api/org.junit.jupiter.api/org/junit/jupiter/api/Assertions.html).

10. **Teste de Service e teste de Controller.** O de Service verifica regras e interações com o Repository sem iniciar Spring. O de Controller verifica a camada HTTP: rota, status e corpo JSON. `EquipamentoRoboticaControllerTest` usa `@WebMvcTest`, que carrega apenas a infraestrutura MVC necessária, e simula o Service com `@MockitoBean`. [Spring Boot — testes MVC](https://docs.spring.io/spring-boot/3.4/reference/testing/spring-boot-applications.html).

11. **Para que serve MockMvc?** Ele envia requisições simuladas ao controlador e permite verificar respostas HTTP sem abrir um servidor de rede. Neste projeto, confirma `200` para `GET /api/equipamentos/1` e `404` para ID inexistente. [Spring Boot — testes MVC](https://docs.spring.io/spring-boot/3.4/reference/testing/spring-boot-applications.html).

12. **Por que 100% de cobertura não garante correção?** Cobertura informa quais trechos foram executados, mas não se as expectativas estavam certas nem se casos importantes foram escolhidos. Um teste pode passar com uma asserção fraca. Por exemplo, verificar apenas que a resposta do cadastro não é nula deixaria de detectar um código de patrimônio incorreto. Por isso o teste do projeto compara campos específicos e a interação com `save`.

### 2.1 Exemplo comentado de teste do Service

O trecho abaixo reproduz a estrutura do teste `deveCadastrarEquipamentoValido` em `src/test/java/br/com/robotica/service/EquipamentoRoboticaServiceTest.java`, resumindo as asserções para destacar as etapas:

```java
@ExtendWith(MockitoExtension.class)
class EquipamentoRoboticaServiceTest {
    @Mock
    private EquipamentoRoboticaRepository repository;

    @InjectMocks
    private EquipamentoRoboticaService service;

    @Test
    void deveCadastrarEquipamentoValido() {
        // Arrange: dados válidos e resposta controlada do Repository.
        var dados = new EquipamentoRoboticaRequest(
                "ESP32 30 Pinos", "Microcontrolador", "ROB-010", 5, "3.3V");
        var salvo = new EquipamentoRobotica(
                dados.nome(), dados.categoria(), dados.codigoPatrimonio(),
                dados.quantidadeEstoque(), dados.tensaoOperacao());
        ReflectionTestUtils.setField(salvo, "id", 1L);
        when(repository.save(any(EquipamentoRobotica.class))).thenReturn(salvo);

        // Act: execução do método real do Service.
        var resposta = service.cadastrar(dados);

        // Assert: conteúdo retornado e interação com a dependência.
        assertNotNull(resposta);
        assertEquals(1L, resposta.id());
        assertEquals("ROB-010", resposta.codigoPatrimonio());
        verify(repository, times(1)).save(any(EquipamentoRobotica.class));
    }
}
```

`@ExtendWith(MockitoExtension.class)` integra Mockito ao ciclo de execução do JUnit. O `when` faz o Mock devolver uma entidade com ID como se ela tivesse sido persistida. As asserções verificam o DTO de saída; `verify` confirma que o Repository recebeu exatamente uma chamada de gravação. `ReflectionTestUtils` atribui um ID somente ao objeto de teste, pois o ID real é gerado pelo banco. O teste completo também verifica nome, categoria, estoque e tensão. [Mockito — documentação](https://site.mockito.org/), [JUnit — asserções](https://docs.junit.org/5.11.4/api/org.junit.jupiter.api/org/junit/jupiter/api/Assertions.html).

## 3. Parte II — aplicação executável, Docker e observabilidade

1. **O que significa realizar o build?** É transformar o código e os recursos em um artefato distribuível, compilando, executando verificações configuradas e empacotando. Neste projeto, o resultado é um JAR em `target/`. [Maven — ciclo de build](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html).

2. **O que faz `mvn clean package`?** `clean` remove resultados anteriores; `package` percorre as fases anteriores do ciclo padrão, incluindo compilação e testes, e cria o JAR. O `spring-boot-maven-plugin` reempacota o artefato para execução. Se os testes falharem, o empacotamento normal falha. [Maven — ciclo de build](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html), [Spring Boot — JAR executável](https://docs.spring.io/spring-boot/3.4/tutorial/first-application/index.html).

3. **O que é um JAR?** É um arquivo Java que reúne classes e recursos. No JAR executável do Spring Boot, o carregador e as dependências empacotadas permitem iniciar a aplicação com `java -jar`. O manifesto gerado neste projeto aponta para `JarLauncher` e `ControleEquipamentosApplication`. [Spring Boot — JAR executável](https://docs.spring.io/spring-boot/3.4/tutorial/first-application/index.html).

4. **Como executar sem IntelliJ?** Com JDK 21, um PostgreSQL acessível e as variáveis do banco definidas, execute `java -jar target/controle-equipamentos-0.0.1-SNAPSHOT.jar`. O `README.md` mostra comandos para PowerShell e Bash. O banco do Compose é acessível pelo host em `localhost:55432`. O JAR foi iniciado dessa forma e respondeu HTTP 200 no Actuator e na listagem de equipamentos, conforme `EVIDENCIAS.md`. [Spring Boot — JAR executável](https://docs.spring.io/spring-boot/3.4/tutorial/first-application/index.html).

5. **Por que não guardar senhas no código-fonte?** Porque código pode ser compartilhado, copiado ou publicado, levando credenciais junto. O Dockerfile não contém senha; `.env` é ignorado pelo Git. Os valores `postgres` existentes como fallback são conveniências locais e devem ser substituídos fora do ambiente de desenvolvimento.

6. **Como variáveis de ambiente ajudam?** Elas permitem usar o mesmo JAR com URL, usuário e senha diferentes sem recompilar. `application.properties` lê `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD`; `compose.yaml` as fornece ao container da API. [Spring Boot — configuração externa](https://docs.spring.io/spring-boot/3.4/reference/features/external-config.html).

7. **O que são profiles do Spring?** São conjuntos de configuração e componentes ativados conforme o ambiente, por exemplo `dev` ou `prod`, geralmente via `spring.profiles.active`. Esta API ainda não define arquivos ou componentes específicos por profile; a separação necessária hoje é feita por variáveis de ambiente. [Spring Boot — profiles](https://docs.spring.io/spring-boot/3.4/reference/features/profiles.html).

8. **Imagem Docker e container.** A imagem é o pacote usado como base para criar instâncias; o container é a instância em execução com seus processos e estado temporário. O Dockerfile descreve a imagem da API; `docker compose up` criaria os containers `api` e `db`. [Docker — conceitos de container](https://docs.docker.com/get-started/docker-concepts/the-basics/what-is-a-container/).

9. **`FROM`, `WORKDIR`, `COPY` e `ENTRYPOINT`.** `FROM` escolhe a base Java 21; `WORKDIR` fixa `/app`; `COPY` leva o JAR construído para a imagem; `ENTRYPOINT` define `java -jar app.jar` como processo de inicialização. `EXPOSE 8080` documenta a porta em que a API escuta; a publicação ao host está no Compose. [Docker — referência do Dockerfile](https://docs.docker.com/reference/dockerfile/).

10. **Para que serve Docker Compose?** Ele descreve e inicia serviços relacionados em um arquivo. O `compose.yaml` do projeto define PostgreSQL e API na rede `robotica`, além de variáveis, porta, volume e dependência de saúde. [Docker — ordem de inicialização no Compose](https://docs.docker.com/compose/how-tos/startup-order/).

11. **Por que não usar `localhost` entre containers?** Dentro do container da API, `localhost` aponta para a própria API. O PostgreSQL está em outro container, descoberto pelo nome de serviço `db`; por isso a URL no Compose usa `jdbc:postgresql://db:5432/robotica_db`. Fora do Docker, o JAR usa `localhost:55432` pela porta publicada no host. [Docker — rede no Compose](https://docs.docker.com/compose/how-tos/networking/).

12. **Para que servem volumes?** Um volume guarda dados fora da camada gravável de um container. `postgres_data:/var/lib/postgresql/data` preserva o banco quando o container `db` é recriado ou removido, desde que o volume não seja apagado. [Docker — volumes](https://docs.docker.com/engine/storage/volumes/).

13. **Qual é a função dos logs?** Registrar eventos relevantes para entender o que ocorreu e localizar falhas. O Service usa SLF4J para registrar cadastro, busca, atualização, exclusão e IDs. Logs precisam ser legíveis e moderados para não esconder eventos importantes. [Spring Boot — logging](https://docs.spring.io/spring-boot/3.4/reference/features/logging.html).

14. **O que não deve aparecer nos logs?** Senhas, tokens, segredos, dados pessoais desnecessários e corpos de requisições que possam conter esses valores. Os logs escritos no Service registram operações e IDs, não credenciais nem o conteúdo integral das requisições.

15. **Para que serve o Actuator?** Ele disponibiliza recursos de observação e gestão. O projeto expõe por HTTP apenas `health`, em `/actuator/health`, e configura detalhes como `when-authorized`. Restringir a exposição evita divulgar informações desnecessárias. [Spring Boot — Actuator](https://docs.spring.io/spring-boot/3.4/reference/actuator/endpoints.html).

16. **O que significa a resposta de `/actuator/health`?** `UP` indica que os verificadores de saúde configurados naquele momento consideram a aplicação saudável; `DOWN` indica problema detectado e normalmente resulta em HTTP `503`. `UP` não testa todos os endpoints nem prova que cada regra de negócio funciona. Neste projeto, o endpoint respondeu HTTP 200 com `{"status":"UP"}` tanto no JAR executado diretamente quanto na API em container, conforme `EVIDENCIAS.md`. [Spring Boot — Actuator](https://docs.spring.io/spring-boot/3.4/reference/actuator/endpoints.html).

### 3.1 Dockerfile comentado

Este é o Dockerfile do projeto com comentários explicativos adicionados ao exemplo do relatório:

```dockerfile
# Base de execução com Java 21; o Maven gera o JAR antes do build da imagem.
FROM eclipse-temurin:21-jre

# Diretório em que o processo Java e o arquivo da aplicação ficarão.
WORKDIR /app

# Copia o JAR gerado em target para o caminho usado pelo ENTRYPOINT.
COPY target/*.jar app.jar

# Documenta a porta da aplicação; o Compose publica 8080:8080.
EXPOSE 8080

# Inicia a API quando o container é criado.
ENTRYPOINT ["java", "-jar", "app.jar"]
```

O arquivo `.dockerignore` exclui arquivos de desenvolvimento e preserva `target/*.jar`. É necessário executar `mvn clean package` antes de construir a imagem. As credenciais entram na execução por variáveis do Compose, não pela imagem. [Docker — referência do Dockerfile](https://docs.docker.com/reference/dockerfile/).

### 3.2 Como o Compose integra API e PostgreSQL

O serviço `db` usa `postgres:16-alpine` e guarda dados no volume nomeado `postgres_data`. Seu `healthcheck` chama `pg_isready`. O serviço `api` depende de `db` com `condition: service_healthy` e acessa o banco pelo nome `db` na mesma rede. Isso reduz a chance de a API iniciar antes de o PostgreSQL aceitar conexões; não substitui tratamento de falhas posteriores de rede ou banco. A porta interna `5432` do banco está publicada apenas em `127.0.0.1:55432`, para permitir executar o JAR no host sem conflitar com outro PostgreSQL local. [Docker — ordem de inicialização](https://docs.docker.com/compose/how-tos/startup-order/), [Docker — rede no Compose](https://docs.docker.com/compose/how-tos/networking/), [Docker — volumes](https://docs.docker.com/engine/storage/volumes/).

## 4. Estudo de caso: API que funciona apenas no computador do aluno

No caso proposto, uma API de pedidos depende da IDE, guarda credenciais no arquivo de configuração, não tem testes e não informa automaticamente se está saudável. A solução abaixo foi aplicada à API de equipamentos quando compatível. A coluna de cuidado delimita o que cada medida ainda exige.

| Medida | Problema que resolve | Aplicação neste projeto | Cuidados |
| --- | --- | --- | --- |
| Testes de Service e Controller | Regressões passam despercebidas. | Cinco testes unitários do Service e dois testes MVC verificam resultados, erros e HTTP. | Manter cenários relevantes; mocks não comprovam a integração com PostgreSQL. |
| JAR executável | A execução depende da IDE. | O plugin do Spring Boot gera JAR em `target/` com `mvn clean package`. | Usar JDK 21, fornecer banco e verificar a inicialização real. |
| Configuração externa | URL e credenciais locais não servem em outros ambientes. | `application.properties` lê `SPRING_DATASOURCE_*`; Compose fornece os valores. | Não publicar credenciais reais nem deixar os defaults de desenvolvimento em produção. |
| Dockerfile | Cada máquina instala a aplicação de forma diferente. | Imagem com `eclipse-temurin:21-jre` e JAR compilado. | Construir o JAR antes da imagem e validar o build no Docker. |
| Docker Compose | API e banco exigem inicialização coordenada. | `api` depende de `db` saudável e usa o nome `db` na URL JDBC. | Disponibilidade inicial não garante que o banco nunca cairá. |
| Volume do PostgreSQL | Remover o container poderia apagar os dados gravados nele. | `postgres_data` guarda o diretório de dados. | Preservar o volume e planejar backup; volume não é backup. |
| Logs | Falhas e operações ficam difíceis de investigar. | O Service registra operações e IDs com SLF4J. | Evitar senhas, tokens e dados sensíveis; controlar volume e retenção. |
| Actuator `health` | Não há verificação automática básica da saúde. | Apenas `/actuator/health` é exposto por HTTP. | Restringir detalhes e não tratar `UP` como teste funcional completo. |

## 5. Aplicação prática e questões de verificação

A entidade `EquipamentoRobotica` possui cinco atributos além do ID. O Controller oferece `POST`, `GET` de lista, `GET` por ID, `PUT` e `DELETE` em `/api/equipamentos`; o Service aplica as regras; o Repository estende `JpaRepository`. `RecursoNaoEncontradoException` gera `404`; regras inválidas e erros de validação geram `400`. Os testes do Service cobrem três sucessos e dois erros. O teste MVC cobre `200` e `404` sem PostgreSQL.

Respostas curtas às questões de verificação da atividade:

| Questão | Resposta aplicada ao projeto |
| --- | --- |
| Qual dependência simular no teste de Service? | `EquipamentoRoboticaRepository`, pois fornece acesso externo aos dados. |
| E se um Mock não tiver comportamento configurado? | Mockito devolve um valor padrão apropriado ao tipo, como `null`, zero ou coleção vazia; a regra pode então produzir resultado inesperado. [Mockito — API](https://javadoc.io/static/org.mockito/mockito-core/5.24.0/org.mockito/org/mockito/Mockito.html). |
| `assertEquals` e `verify` fazem a mesma coisa? | Não. O primeiro compara valores; o segundo verifica uma interação com o Mock. |
| O teste unitário deve iniciar toda a aplicação? | Não para isolar o Service. O teste MVC usa apenas a parte web do contexto. |
| O que Maven coloca em `target/`? | Classes compiladas, relatórios de teste e o JAR gerado. |
| Por que o JAR roda sem IDE? | Ele contém classes, recursos, dependências e um ponto de entrada executável. |
| Por que não inserir segredos no Dockerfile? | Eles poderiam ser incorporados à imagem e distribuídos com ela. |
| O que `localhost` representa dentro da API em container? | O próprio container da API. Para chegar ao banco, usa-se `db`. |
| Parar e remover um container são iguais? | Não. Parar encerra o processo; remover apaga o container. Um volume nomeado persiste separadamente. |
| O que ocorreria com dados gravados apenas no container do banco? | A remoção do container eliminaria sua camada gravável. O volume evita essa perda específica. |
| `UP` garante todas as regras de negócio? | Não. Ele resume os verificadores de saúde configurados. |
| Por que configurar o Actuator com cuidado? | Alguns endpoints e detalhes podem expor informações internas; a API expõe só `health`. |

## 6. O que foi verificado no próprio projeto

| Verificação | Resultado observado em 08/12/2026 |
| --- | --- |
| `mvn test` | Passou: 7 testes, 0 falhas e 0 erros. |
| `mvn clean package` | Passou: testes executados e JAR gerado em `target/`. |
| Manifesto do JAR | Contém `Main-Class: org.springframework.boot.loader.launch.JarLauncher` e `Start-Class: br.com.robotica.ControleEquipamentosApplication`. |
| `docker compose -f compose.yaml config --quiet` | Passou: arquivo Compose aceito pelo CLI. |
| `java -jar target/controle-equipamentos-0.0.1-SNAPSHOT.jar` | JAR iniciado fora da IDE com PostgreSQL em `localhost:55432`; health e listagem responderam HTTP 200. |
| `docker compose up --build -d` | Imagem construída; API e PostgreSQL iniciados. Banco observado como `healthy`. |
| `/actuator/health` na API em container | HTTP 200 com `{"status":"UP"}`. A listagem respondeu 200 e um ID inexistente respondeu 404. |

As saídas de Maven, do JAR, do Compose e das requisições HTTP foram registradas em [EVIDENCIAS.md](EVIDENCIAS.md) e nos arquivos da pasta `evidencias/`. Os relatórios Surefire também ficam em `target/surefire-reports/`, diretório gerado e ignorado pelo Git. A configuração validada por `docker compose config` foi complementada por uma execução real dos containers e por consultas HTTP.

## 7. Conclusão

O projeto demonstra testes isolados, empacotamento reproduzível, configuração por ambiente e execução de containers com persistência e verificação de saúde. O JAR, os containers, a API e o Actuator foram iniciados e consultados, com resultados registrados em `EVIDENCIAS.md`. Testes automatizados e status `UP` oferecem sinais diferentes: um verifica comportamentos definidos; o outro informa a saúde observada naquele instante. A validação apresentada não cobre desempenho ou recuperação após falha do banco.

## 8. Referências

Fontes conceituais consultadas em **08/12/2026**. As seções acima distinguem essas fontes dos resultados observados no projeto.

1. **JUnit Team.** *Assertions — JUnit 5.11.4 API.* [https://docs.junit.org/5.11.4/api/org.junit.jupiter.api/org/junit/jupiter/api/Assertions.html](https://docs.junit.org/5.11.4/api/org.junit.jupiter.api/org/junit/jupiter/api/Assertions.html). Acesso em 08/12/2026.
2. **Mockito.** *Mockito framework site.* [https://site.mockito.org/](https://site.mockito.org/). Acesso em 08/12/2026.
3. **Mockito.** *Mockito API.* [https://javadoc.io/static/org.mockito/mockito-core/5.24.0/org.mockito/org/mockito/Mockito.html](https://javadoc.io/static/org.mockito/mockito-core/5.24.0/org.mockito/org/mockito/Mockito.html). Acesso em 08/12/2026.
4. **Spring.** *Testing Spring Boot Applications — Spring Boot 3.4.* [https://docs.spring.io/spring-boot/3.4/reference/testing/spring-boot-applications.html](https://docs.spring.io/spring-boot/3.4/reference/testing/spring-boot-applications.html). Acesso em 08/12/2026.
5. **Apache Software Foundation.** *Introduction to the Build Lifecycle — Maven.* [https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html). Acesso em 08/12/2026.
6. **Spring.** *Developing Your First Spring Boot Application — Spring Boot 3.4.* [https://docs.spring.io/spring-boot/3.4/tutorial/first-application/index.html](https://docs.spring.io/spring-boot/3.4/tutorial/first-application/index.html). Acesso em 08/12/2026.
7. **Spring.** *Externalized Configuration — Spring Boot 3.4.* [https://docs.spring.io/spring-boot/3.4/reference/features/external-config.html](https://docs.spring.io/spring-boot/3.4/reference/features/external-config.html). Acesso em 08/12/2026.
8. **Spring.** *Profiles — Spring Boot 3.4.* [https://docs.spring.io/spring-boot/3.4/reference/features/profiles.html](https://docs.spring.io/spring-boot/3.4/reference/features/profiles.html). Acesso em 08/12/2026.
9. **Docker Inc.** *Dockerfile reference.* [https://docs.docker.com/reference/dockerfile/](https://docs.docker.com/reference/dockerfile/). Acesso em 08/12/2026.
10. **Docker Inc.** *What is a container?* [https://docs.docker.com/get-started/docker-concepts/the-basics/what-is-a-container/](https://docs.docker.com/get-started/docker-concepts/the-basics/what-is-a-container/). Acesso em 08/12/2026.
11. **Docker Inc.** *Networking in Compose.* [https://docs.docker.com/compose/how-tos/networking/](https://docs.docker.com/compose/how-tos/networking/). Acesso em 08/12/2026.
12. **Docker Inc.** *Control startup and shutdown order in Compose.* [https://docs.docker.com/compose/how-tos/startup-order/](https://docs.docker.com/compose/how-tos/startup-order/). Acesso em 08/12/2026.
13. **Docker Inc.** *Volumes.* [https://docs.docker.com/engine/storage/volumes/](https://docs.docker.com/engine/storage/volumes/). Acesso em 08/12/2026.
14. **Spring.** *Logging — Spring Boot 3.4.* [https://docs.spring.io/spring-boot/3.4/reference/features/logging.html](https://docs.spring.io/spring-boot/3.4/reference/features/logging.html). Acesso em 08/12/2026.
15. **Spring.** *Endpoints — Spring Boot Actuator 3.4.* [https://docs.spring.io/spring-boot/3.4/reference/actuator/endpoints.html](https://docs.spring.io/spring-boot/3.4/reference/actuator/endpoints.html). Acesso em 08/12/2026.

## 9. Repositório e evidências

O código, a documentação e as evidências selecionadas deste trabalho têm como destino o repositório individual [4ndersonn/back-end_frameoworks](https://github.com/4ndersonn/back-end_frameoworks). As evidências de execução estão descritas em [EVIDENCIAS.md](EVIDENCIAS.md).
