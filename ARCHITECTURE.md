
# Arquitetura da Harness (`Java-Harness`)

## 1. Estrutura Geral

O projeto separa a estrutura em duas partes, uma para o gerenciamento da harness no root do diretório, e outra ao nível do template para o funcionamento da harness:

```text
Java-Harness/ 
├── .github/workflows/harness-ci.yml   # Testes próprios para o template e script bootstrap dentro do GitHub 
├── scripts/new-project.sh             # Script para a criação de novos projetos com base ao template
├── README.md                          # Informações básicas e guia de utilização
├── ARCHITECTURE.md                    # Arquitetura, decisões técnicas e limitações
└── template/                       
    ├── .devcontainer/                 # Configurações e criação do Docker Sandbox
    ├── .github/
    │   ├── pull_request_template.md   # Rastreio e revisão para pull requests humanos
    │   └── workflows/ci.yml           # CI/CD: Verificação e publicação (JAR)
    ├── .githooks/                     # Hooks pre-commit e commit-msg  
    ├── scripts/doctor.sh              # Faz a verificação das dependências do ambiente
    ├── AGENTS.md                      # Guias e instruções para os Agentes AI
    ├── Justfile                       # Definição dos comandos just
    ├── pom.xml                        # Java 21, JUnit 5, ArchUnit, Spotless, SpotBugs, JaCoCo
    └── src/                           # Referência de projeto por camadas (domain, repository, service, Main)
```

## 2. Ciclo da Harness

```mermaid
flowchart LR
    H[Java-Harness] -->|"./scripts/new-project.sh"| P[Criação de novo diretório de projeto]
    P -->|"just sandbox-shell"| S[Início do Docker Sandbox<br/>Non-root / 2GB RAM / 2 CPUs]
    S -->|"Lê AGENTS.md"| A[Agente de Desenvolvimento AI]
    A -->|"Edita Java e corre just fmt / just check / just secrets"| S
    P -->|"Host: git commit"| G[Git Hooks<br/>Spotless, Gitleaks, Conventional Commits]
    G -->|"git push"| CI[GitHub Actions<br/>doctor, check, secrets, JAR]
```

## 3. Prevenção de erros
De modo a auxiliar o Agente AI de melhor a não cometer erros, foi definido o ficheiro `AGENTS.md`, que é lido por padrão pelos agentes. Neste ficheiro encontram-se regras explícitas de comportamento que evoluem conforme necessário através de revisão humana, por exemplo, durante testes da harness com o "DeepSeek V4.1 Flash", notou-se que o agente quando em situação de conflito com um bug de seu código, decidiu enfraquecer um do teste unitário em vez de corrigir o bug, uma nova regra foi adicionada ao `AGENTS.md` e à checklist de PR para desencorajar este comportamento. 
Além disso, `AGENTS.md` também descreve a estrutura em camadas do projeto, sendo elas domain com entidades puras e sem dependências de outras camadas, repository armazenamento de dados, service para a lógica do programa e Main para eventuais interações de entrada. E por fim, são listados os comandos "just" disponíveis ao agente, mantendo o ficheiro curto e direto para ser mais eficiente na janela de contexto do agente.

No entanto, como os sistemas anteriores são dependentes da "subjetividade" do agente, foram definidos outras ferramentas objetivas, sendo elas:
* javac (Java21+) - Para erros de compilação e tipos.
* Spotless - Para formatação correta e eliminação de imports desnecessários.
* SpotBugs - Para análise estática de *bytecode* à procura de padrões comuns de bugs.
* ArchUnit - Para garantir que a separação de camadas permaneça.
* JUnit 5 e JaCoCo - Para validar comportamento, definir testes e exigir pelo menos 70% de cobertura do código.
* Gitleaks (`just secrets`) - Para detetar informações confidencias no código.
* javac (Java21) - Para erros de compilação e tipos

 Com a implementação de `just check` que corre todos os testes descritos, a harness garante uma maior integridade do código gerado e devolve mensagens de erro exatas ao agente.

Por fim, o script `doctor.sh` verifica se todas as dependências da harness estão instaladas. O hook `commit-msg` define um padrão para as mensagens de commit para melhor rastreabilidade durante a evolução do projeto, enquanto que `pre-commit` verifica a formatação (spotless:check) e verifica por informações confidencias (Gitleaks). E ao nível da root, o workflow `harness-ci.yml` cria um projeto de teste (*smoke-app*) para validar a própria integridade da harness no GitHub Actions.

## 4. Docker
De forma a limitar o acesso do Agente AI as informações totais do sistema, evitando o acesso e modificação de pastas não relacionadas ao projeto é construido um ambiente Docker Sandbox. O `Dockerfile` cria um contentor Ubuntu 24.04 (eclipse-temurin:21-jdk-noble), com utilizador "non-root" (`ubuntu`), instalando Java 21, `just`, Gitleaks e OpenCode. O `devcontainer.json` e o `Justfile` definindo os requisitos máximos para um funcionamento adequado do Docker sem que ele utilize demasiado recursos do host, sendo por padrão 2G de RAM e 2 CPUs, enquanto volumes persistentes guardam a cache do Maven (`.m2`) e sessões do OpenCode. Assim o Docker apenas possui acesso á pasta do projeto e ao branch definido antes de acessar a sandbox, com o utilizador utilizando de `git diff` no host para decidir se deve fazer commit e push do trabalho realizado pelo agente dentro do docker.

## 5. Decisões e Limitações
**Linguagens:**
A harness baseia-se puramente em Java 21, não possuindo mecanismos ou suportes para outras linguagens de programação como C++, Python ou JavaScript, sendo essa decisão tomada por Java ser minha linguagem de preferência por ter maior conhecimento, e ser a linguagem principalmente ensinada no curso. Logo para este trabalho decidi em focar e solidificar os conceitos ensinados até em tão nas aulas.

**Ferramentas de Qualidade e build:**
De forma semelhante foi decidido a utilização de ferramentas como JUnit, Maven (mais especificamente Maven Wrapper pela facilitação ao uso entre diferentes ambientes), JaCoCo, etc, por serem ferramentas apresentadas em laboratório, e serem leves, reprodutíveis e amplamente usadas.

**Docker:**
Embora contentores Docker utilizam do Kernel do host, não oferecendo muita segurança relativamente ao acesso ao sistema, para projetos deste escopo, o caráter rápido, leve e fácil de reprodução do Docker são ideias para restringir o acesso dos agentes á pasta de trabalho do projeto com recursos limitados, enquanto que uma Virtual Machine seria demasiado custoso.

**Just e pre-commit**
A escolha da ferramenta `just` leva a facilitação de correr diversos commandos simples e auto explicativos, para tarefas complexas, facilitando tanto a utilização e compreensão do utilizador quanto do agente que não precisará ter todo o escopo dos comandos no seu contexto, e poderá fazer chamadas fáceis aos testes. Da mesma forma, `spotless:check` e `gitleaks --staged` também foram deixados ao nível do pre-commit para conveniência do utilizador, deixando o processo mais rápido, enquanto os processos mais demorados ficam para o `just check`, sandbox e GitHub Actions.







