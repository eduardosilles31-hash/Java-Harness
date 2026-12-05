# Harness Para Desenvolvimento Java (`Java-Harness`)

Harness desenvolvida para o trabalho de **Práticas de Engenharia de Software 2026/2027** com objetivo de desenvolvimento de código Java 21+ com auxílio de Agentes de Desenvolvimento AI como OpenCode, Claude Code, Codex ou Cursor.

O projeto foi feito através da utilização de AGENTS.md e uma Arquitetura de Camadas para guiar o Agente AI, utilizando também de testes, plugins e hooks para resultados objetivos (compiler, Spotless, ArchUnit, SpotBugs, JaCoCo, Gitleaks, Git hooks e GitHub Actions). É possível utilizar o harness dentro de um ambiente Docker ou ao nível do host, caso possua todos os requisitos.


## Pré-Requisitos

**Necessário** possuir instalado no host:
- **Git**
- **just** (`apt install just` Ubuntu 24.0+)
- **Docker** (Docker Engine ou Docker Desktop, por exemplo)

**Opcional** para o desenvolvimento de código fora do Docker (Todos já vêm instalados no Docker):
- **Java 21+ JDK** (`openjdk-21-jdk`)
- **Gitleaks**
- **Agente de Desenvolvimento AI** (**OpenCode** instalado como padrão)

## Guia de Utilização

### 1. Clone ou download do repositório
```bash
git clone https://github.com/eduardosilles31-hash/Java-Harness.git
cd Java-Harness 
```

### 2. Começar novo projeto

(O nome do projeto deve conter apenas letras minúsculas, números e hífens)
```bash
./scripts/new-project.sh <nome> <base-package> [diretorio]
```
Exemplo:
```bash
./scripts/new-project.sh projeto-trabalho com.atributos.trabalho ../projeto-trabalho
cd ../projeto-trabalho
```
1. O comando copia o template do projeto: .devcontainer/, .githooks/, .github/, Justfile, AGENTS.md e código base Java.

2. Atualiza os atributos do Maven (groupId, artifactId, mainClass) e os pacotes Java src/test e src/main.

3. Começa um novo repositório Git, ativa .githooks/, faz diagnósticos do sistema (doctor.sh), e cria o commit inicial.

### 3. Verificar dependências do sistema e qualidade do projeto
```bash
just doctor    # Verifica a existência de Java, Maven Wrapper, just, Git hooks, Gitleaks, OpenCode
just check     # Compila Spotless, SpotBugs, ArchUnit, JUnit 5 e JaCoCo (>= 70%)
just run       # Faz package do executável JAR e executa Main
```

### 4. Criar Docker para desenvolvimento com o Agente AI
(É necessário fazer checkout da branch desejada antes de entrar no Docker)
```bash
just sandbox-check  # Cria o container Docker e faz just doctor, just check e just secrets 
just sandbox-shell  # Abre uma shell isolada no Docker (Já com OpenCode CLI & Gitleaks)
```

### 5. Utilizar Agente AI dentro do Docker
```bash
opencode  # Abre o terminal do OpenCode 
```
(Para utilizar outro Agente de preferência dentro do Docker, será necessário instalar o Agente pelo terminal do Docker)

## Comandos just disponíveis:
| Comando | Função |
| :--- | :--- |
| `just doctor` | Verifica dependências do ambiente (`[OK]` / `[WARN]` / `[FAIL]`) |
| `just fmt` | Formata o código Java e remove imports não usados (Spotless) |
| `just lint` | Verifica formatação e padrões de bugs comuns (Spotless e SpotBugs) |
| `just test` | Corre testes JUnit 5 unit e ArchUnit |
| `just check` | Maven `verify` completo (compile, Spotless, SpotBugs, tests, JaCoCo) |
| `just secrets` | Procura no diretório de trabalho e no histórico git por informações confidenciais dentro do código como chaves API e de acesso (Gitleaks) |
| `just build` | Cria o executável JAR (`target/*.jar`) |
| `just run` | Cria e corre o executável JAR |
| `just hooks-install` | Configura `git config core.hooksPath .githooks` |
| `just task-new <nome>`  | Cria um Git worktree isolado (`../worktree-<nome>`) no ramo `feat/<nome>` |
| `just sandbox-build` | Cria a imagem Docker `java-harness-sandbox:local` |
| `just sandbox-check` | Faz `just doctor && just check && just secrets` dentro do Docker|
| `just sandbox-shell` | Abre uma shell interativa dentro do Docker |



(Nota: README e ARCHITECTURE feitos em português ao contrário do código em inglês por eu ter mais confiança para explicar a documentação dessa forma)