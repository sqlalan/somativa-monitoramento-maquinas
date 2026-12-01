# Monitoramento de Máquinas Industriais

API REST desenvolvida em Java com Spring Boot para a CloudTech Solutions. A aplicação permite cadastrar as máquinas industriais monitoradas e registrar os dados de produção de cada uma: consumo de energia em kW, horário de acionamento e quantidade de peças produzidas.

Projeto da Situação de Aprendizagem de Backend, DevOps e Computação em Nuvem (UniSENAI Campinas).

## Tecnologias

- Java 21
- Spring Boot 4.1.1 (Spring Web MVC)
- Maven
- JUnit 5 e MockMvc
- GitHub Actions (CI)
- Railway (deploy)

## Estrutura do projeto

```
monitoramento-maquinas/
├── src/main/java/com/senai/monitoramento/
│   ├── models/        Maquina e Producao
│   ├── controller/    HomeController, MaquinaController e ProducaoController
│   └── service/       MaquinaService e ProducaoService (dados em memória)
├── tests/java/        testes automatizados com JUnit 5 e MockMvc
├── README.md
├── .gitignore
├── pom.xml
└── .github/workflows/pipeline.yml
```

Os dados ficam em memória (listas dentro dos services). A aplicação já sobe com duas máquinas e três registros de produção de exemplo. Ao reiniciar, os dados voltam ao estado inicial.

## Endpoints

| Método | Endpoint | Descrição | Retorno |
|--------|----------|-----------|---------|
| GET | `/` | Página inicial com a lista de endpoints | 200 |
| GET | `/status` | Verifica se a aplicação está online (RF05) | 200 |
| GET | `/versao` | Versão da aplicação | 200 |
| GET | `/maquinas` | Lista as máquinas cadastradas (RF03) | 200 |
| GET | `/maquinas/{id}` | Consulta uma máquina | 200 / 404 |
| POST | `/maquinas/cadastro` | Cadastra uma máquina (RF01) | 201 / 400 |
| PUT | `/maquinas/{id}` | Altera os dados de uma máquina | 200 / 404 |
| DELETE | `/maquinas/{id}` | Exclui uma máquina | 200 / 404 |
| GET | `/producao` | Consulta os dados de produção e consumo (RF04) | 200 |
| GET | `/producao/{id}` | Consulta um registro de produção | 200 / 404 |
| GET | `/producao/maquina/{maquinaId}` | Histórico de produção e consumo da máquina | 200 / 404 |
| POST | `/producao` | Registra dados de produção (RF02) | 201 / 400 / 404 |
| PUT | `/producao/{id}` | Altera um registro de produção | 200 / 400 / 404 |
| DELETE | `/producao/{id}` | Exclui um registro de produção | 200 / 404 |

### Exemplos

Cadastro de máquina (`POST /maquinas/cadastro`):

```json
{
  "nome": "Máquina CNC 01",
  "tipo": "CNC",
  "setor": "Usinagem",
  "status": "em operação"
}
```

Registro de produção (`POST /producao`):

```json
{
  "maquinaId": 1,
  "consumoKw": 12.5,
  "horarioAcionamento": "08:30",
  "pecasProduzidas": 150
}
```

Status (`GET /status`):

```json
{
  "status": "online",
  "mensagem": "Aplicação de monitoramento em execução"
}
```

## Como executar

Pré-requisito: JDK 21 ou superior.

```bash
./mvnw spring-boot:run
```

No Windows:

```bash
mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080`. A porta pode ser trocada pela variável de ambiente `PORT` (é ela que a Railway usa).

Para gerar o jar:

```bash
./mvnw package
java -jar target/monitoramento-maquinas-0.0.1-SNAPSHOT.jar
```

## Testes automatizados

Os testes ficam na pasta `tests/` e usam JUnit 5 com MockMvc. Eles verificam a página inicial, o `/status`, o cadastro e a listagem de máquinas, o registro de produção e os códigos HTTP de cada endpoint.

```bash
./mvnw test
```

## Integração contínua

O workflow `.github/workflows/pipeline.yml` roda a cada push e pull request. Ele baixa o código, configura o Java 21, instala as dependências com Maven, compila, executa os testes e gera o arquivo jar, que fica disponível como artefato da execução.

## Fluxo de branches

- `main`: versão estável, publicada na Railway
- `develop`: integração das funcionalidades
- `feature/*`: uma branch por funcionalidade (cadastro-maquinas, producao, status-versao, testes, pipeline-ci, documentacao)

Cada feature é integrada na `develop` por merge e, ao final, a `develop` é integrada na `main`.

## Deploy

A aplicação é publicada na Railway a partir da branch `main` deste repositório.
