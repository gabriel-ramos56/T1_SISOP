# TP1 — Projeto de Execução Dinâmica de Processos
## Manual do Usuário

Sistema de escalonamento EDF (Earliest Deadline First) com execução de
programas em uma linguagem assembly hipotética baseada em acumulador.

---

## 1. Estrutura do projeto

```
T1_SISOP/
├── src/                      # Código-fonte Java
│   ├── Main.java             # Ponto de entrada
│   ├── Core.java             # Loop principal (simula o SO)
│   ├── EscalonadorEDF.java   # Política EDF
│   ├── VM.java               # Interpretador da assembly
│   ├── Processos.java        # Tarefa (estado de escalonamento + VM)
│   ├── Programa.java         # Código + dados de um .txt já parseado
│   ├── Instrucao.java        # Uma instrução decodificada
│   ├── Parser.java           # Lê .txt e produz um Programa
│   ├── Config.java           # Lê config de tarefas
│   ├── EstadoProcessoEnum.java
│   ├── ResultadoVm.java
│   ├── manifest.mf           # Metadados do JAR
│   └── SISOP.jar             # JAR executável (gerado pelo build.bat)
├── programas/                # Programas .txt do usuário
│   ├── loop.txt
│   └── contagem.txt
├── config.txt                # Configuração padrão
├── config_deadline.txt       # Demonstra deadline missed
├── config_contagem.txt       # Demonstra saltos e SYSCALL
├── build.bat                 # Script Windows: compila + cria SISOP.jar
├── run.bat                   # Script Windows: executa SISOP.jar
└── MANUAL.md                 # Este manual
```

---

## 2. Como compilar

Requisitos: **JDK 8 ou superior**.

A partir da pasta `T1_SISOP/`:

```bash
cd src
javac *.java
```

---

## 3. Como executar

A partir da pasta `T1_SISOP/src/`:

```bash
# usa config.txt padrão e tempoMax=20
java Main

# especifica um arquivo de config
java Main ../config_deadline.txt

# especifica config E tempoMax
java Main ../config_contagem.txt 30
```

Argumentos:

1. `caminhoConfig` (opcional) — caminho do arquivo de configuração de tarefas.
   Padrão: `../config.txt`.
2. `tempoMax` (opcional) — número máximo de unidades de tempo da simulação.
   Padrão: `20`.

---

## 4. Formato do arquivo de configuração

Uma tarefa por linha, separadas por espaço:

```
nome  caminhoPrograma  Ci  Pi  arrivalTime
```

- **nome** — identificador da tarefa (string sem espaço).
- **caminhoPrograma** — caminho do `.txt` da assembly hipotética.
- **Ci** — tempo de computação (Worst Case Computation Time).
- **Pi** — período da tarefa. O deadline é igual ao período.
- **arrivalTime** — instante de tempo em que a tarefa começa a poder rodar.

Linhas em branco e linhas começando com `#` são ignoradas.

Exemplo (`config.txt`):

```
T1  ../programas/loop.txt  4  10  0
T2  ../programas/loop.txt  2   4  0
```

---

## 5. Linguagem assembly hipotética

Programas seguem o formato:

```
.code
   <instrução>
   <label>: <instrução>
   ...
.endcode

.data
   <nomeVariavel> <valorInicial>
   ...
.enddata
```

Comentários começam com `#` e vão até o fim da linha.

### Instruções suportadas

| Categoria  | Mnemônico    | Função                                  |
|------------|--------------|-----------------------------------------|
| Aritmético | `ADD op1`    | `acc = acc + (op1)`                     |
|            | `SUB op1`    | `acc = acc – (op1)`                     |
|            | `MULT op1`   | `acc = acc * (op1)`                     |
|            | `DIV op1`    | `acc = acc / (op1)`                     |
| Memória    | `LOAD op1`   | `acc = (op1)`                           |
|            | `STORE op1`  | `(op1) = acc` (apenas modo direto)      |
| Salto      | `BRANY lbl`  | `pc <- lbl`                             |
|            | `BRPOS lbl`  | Se `acc > 0`, `pc <- lbl`               |
|            | `BRZERO lbl` | Se `acc == 0`, `pc <- lbl`              |
|            | `BRNEG lbl`  | Se `acc < 0`, `pc <- lbl`               |
| Sistema    | `SYSCALL 0`  | Halt (encerra o programa)               |
|            | `SYSCALL 1`  | Imprime `acc` na tela; bloqueia 1–3 u.t.|
|            | `SYSCALL 2`  | Lê inteiro do teclado para `acc`; bloqueia 1–3 u.t. |

### Modos de endereçamento

- **Direto** — operando é nome de variável: `ADD x` → `acc = acc + valor de x`.
- **Imediato** — operando precedido por `#`: `ADD #5` → `acc = acc + 5`.

`STORE` aceita apenas o modo direto.

### Exemplo

```
.code
  LOAD a
  ADD #1
  SUB #2
  SYSCALL 1     # imprime acc
  STORE a
  SYSCALL 0
.endcode

.data
  a 10
.enddata
```

---

## 6. Política de escalonamento

A política implementada é **EDF (Earliest Deadline First)**, preemptiva e com
prioridades dinâmicas. A variável `sch_pol` em `Main.java` está definida com
valor `1`, identificando esta política.

A cada unidade de tempo, o escalonador escolhe entre os processos no estado
PRONTO o que tem o **deadline absoluto mais próximo do tempo atual**. Se uma
tarefa de prioridade maior chega enquanto outra está executando, há
preempção — a tarefa preemptada preserva seu `acc`, `pc` e dados, e retoma
exatamente do mesmo ponto quando voltar a ser escolhida.

### Estados de processo

- **DORMINDO** — esperando o próximo período (ainda não chegou ou terminou Ci).
- **PRONTO** — pode ser escolhido pelo escalonador.
- **EXECUTANDO** — está rodando agora (transitório).
- **BLOQUEADO** — em I/O (após SYSCALL 1 ou 2), por 1 a 3 unidades de tempo.
- **FINALIZADO** — recebeu SYSCALL 0.

---

## 7. Saída do programa

Durante a simulação, cada tique imprime:

- Ativações periódicas com seu deadline absoluto.
- A instrução executada por cada processo (com `pc` e mnemônico).
- Bloqueios de I/O e quando desbloqueiam.
- `FIM_CICLO` quando uma tarefa consome seu `Ci` no período.
- **`!! DEADLINE PERDIDO: <tarefa> em t=<tempo>`** quando uma tarefa não
  completa seu trabalho dentro do deadline.
- `FINALIZADO` quando uma tarefa executa SYSCALL 0.

Ao final, é impresso um **diagrama de Gantt textual** mostrando quem ocupou a
CPU em cada unidade de tempo:

```
=== Gantt ===
       0  1  2  3  4  5  6  7  8  9  10 ...
T1:    .  .  X  X  .  .  X  X  .  .  X  ...
T2:    X  X  .  .  X  X  .  .  X  X  .  ...
```

`X` indica que a tarefa daquela linha rodou nesse tique. `.` indica que outro
processo rodou (ou que a CPU ficou ociosa).

---

## 8. Configurações de exemplo incluídas

| Arquivo                | Demonstra                                              |
|------------------------|--------------------------------------------------------|
| `config.txt`           | EDF com 2 processos escalonáveis (preempção visível)   |
| `config_deadline.txt`  | Deadline missed (Ci > Pi propositalmente)              |
| `config_contagem.txt`  | Saltos condicionais (BRPOS), SYSCALL 1, e HALT         |

Para rodar cada um:

```bash
java Main ../config.txt 20
java Main ../config_deadline.txt 12
java Main ../config_contagem.txt 30
```
