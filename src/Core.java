import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Core {

    Integer tempo = 0;
    int tempoTotalSimulacao;
    List<Processos> processos;
    EscalonadorEDF escalonador;
    VM Vm;
    Map<String, StringBuilder> ganttPorProcesso;
    StringBuilder ganttCpu;
    List<String> deadlinesPerdidos;

    Core(List<Processos> processos, int tempoTotalSimulacao) {
        this.processos = processos;
        this.tempoTotalSimulacao = tempoTotalSimulacao;
        this.escalonador = new EscalonadorEDF();
        this.Vm = new VM();
        this.ganttPorProcesso = new LinkedHashMap<>();
        this.ganttCpu = new StringBuilder();
        this.deadlinesPerdidos = new ArrayList<>();
        for (Processos p : processos) {
            this.ganttPorProcesso.put(p.getNome(), new StringBuilder());
        }
    }

    public void run() {

        System.out.println("=== Início da processo ===");

        while (!acabou()) {

            atualizarEstados();

            Processos processo = escalonador.run(processos, tempo);
            Processos processoSelecionado = null;
            if (processo != null && processo.getEstado() == EstadoProcessoEnum.PRONTO) {
                processoSelecionado = processo;
            }
            registrarTickGantt(processoSelecionado);

            if (processoSelecionado != null) {

                Instrucao ins = processoSelecionado.programa.codigo.get(processoSelecionado.pc);
                System.out.println("t=" + tempo + ": " + processoSelecionado.nome
                        + " executa pc=" + processoSelecionado.pc + " " + descrever(ins));

                ResultadoVm resultadoVm = Vm.executarUmaInstrucao(processoSelecionado);

                if (resultadoVm == ResultadoVm.IO) {
                    processoSelecionado.bloquear(tempo);
                    System.out.println("t=" + tempo + ":   " + processoSelecionado.nome
                            + " BLOQUEADO até t=" + processoSelecionado.desbloqueiaEm);
                }

                if (resultadoVm == ResultadoVm.HALT) {
                    processoSelecionado.estado = EstadoProcessoEnum.FINALIZADO;
                    System.out.println("t=" + tempo + ":   " + processoSelecionado.nome + " FINALIZADO");
                }

                if (resultadoVm == ResultadoVm.FIM_CICLO) {
                    processoSelecionado.setEstado(EstadoProcessoEnum.BLOQUEADO);
                    processoSelecionado.desbloqueiaEm = processoSelecionado.getProximaAtivacao();

                    System.out.println("t=" + tempo + ":   " + processoSelecionado.nome
                            + " FIM_CICLO, aguardando próxima ativação em t="
                            + processoSelecionado.desbloqueiaEm);
                }
            } else {
                System.out.println("t=" + tempo + ": CPU livre (sem tarefas para executar)");
            }
            tempo++;
        }

        System.out.println("=== Fim da processo (t=" + tempo + ") ===");
        imprimirRelatorioFinal();
    }

    private void atualizarEstados() {

        for (Processos p : processos) {

            if (p.getEstado() == EstadoProcessoEnum.FINALIZADO) continue;

            if (p.getEstado() == EstadoProcessoEnum.BLOQUEADO) {
                EstadoProcessoEnum antes = p.getEstado();
                p.verificarDesbloqueio(tempo);
                if (antes == EstadoProcessoEnum.BLOQUEADO
                        && p.getEstado() == EstadoProcessoEnum.PRONTO) {
                    System.out.println("t=" + tempo + ": " + p.nome + " DESBLOQUEADO");
                }
            }

            if (tempo >= p.getProximaAtivacao()
                    && p.getEstado() != EstadoProcessoEnum.BLOQUEADO) {
                if (p.getTempoRestante() > 0 && p.getEstado() != EstadoProcessoEnum.FINALIZADO) {
                    p.perdeuDeadline = true;
                    String msg = "t=" + tempo + ": DEADLINE PERDIDO -> "
                            + p.nome + " (deadline=" + p.deadline
                            + ", restante=" + p.getTempoRestante() + ")";
                    deadlinesPerdidos.add(msg);
                    System.out.println(msg);
                }
                p.ativar(tempo);
                System.out.println("t=" + tempo + ": " + p.nome
                        + " ATIVADO (deadline=" + p.deadline + ")");
            }
        }
    }

    private String descrever(Instrucao ins) {
        if (ins.operando == null) return ins.mnemonico;
        return ins.mnemonico + " " + (ins.imediato ? "#" : "") + ins.operando;
    }

    private boolean acabou() {
        if (tempo >= tempoTotalSimulacao) return true;
        for (Processos p : processos) {
            if (p.getEstado() != EstadoProcessoEnum.FINALIZADO) return false;
        }
        return true;
    }

    private void registrarTickGantt(Processos processoSelecionado) {
        for (Processos p : processos) {
            char marca = simboloEstado(p, processoSelecionado);
            ganttPorProcesso.get(p.getNome()).append(marca);
        }
        ganttCpu.append(processoSelecionado == null ? 'i' : '#');
    }

    private char simboloEstado(Processos p, Processos processoSelecionado) {
        if (processoSelecionado != null && processoSelecionado == p) {
            return '#';
        }
        if (p.getEstado() == EstadoProcessoEnum.PRONTO) {
            return '.';
        }
        if (p.getEstado() == EstadoProcessoEnum.BLOQUEADO) {
            if (p.aguardandoProximaAtivacao(tempo)) {
                return '-';
            }
            return 'B';
        }
        if (p.getEstado() == EstadoProcessoEnum.FINALIZADO) {
            return '_';
        }
        return '_';
    }

    private void imprimirRelatorioFinal() {
        System.out.println();
        System.out.println("=== Gantt Consolidado ===");
        for (Processos p : processos) {
            String linha = ganttPorProcesso.get(p.getNome()).toString();
            System.out.println(p.getNome() + ": " + linha);
        }
        System.out.println("CPU: " + ganttCpu);

        System.out.println();
        System.out.println("=== Relatório de Deadlines ===");
        if (deadlinesPerdidos.isEmpty()) {
            System.out.println("Nenhum deadline perdido.");
            return;
        }
        for (String msg : deadlinesPerdidos) {
            System.out.println(msg);
        }
    }
}
