import java.util.ArrayList;
import java.util.List;

public class Core {

    Integer tempo = 0;
    List<Processos> processos;
    EscalonadorEDF escalonador;
    VM Vm;

    // gantt[i] = nome de quem rodou no tique i ("." = ociosa)
    List<String> gantt = new ArrayList<>();

    Core(  List<Processos> processos){
        this.processos = processos;
        this.escalonador = new EscalonadorEDF();
        this.Vm = new VM();
    }

    public void run(int tempoMax) {

        System.out.println("=== Início da simulação ===");

        while (!acabou(tempoMax)) {

            // 1. atualizar processos (chegada / desbloqueio / deadline)
            atualizarEstados();

            // 2. escolher processo
            Processos processo = escalonador.run(processos, tempo);

            // 3. executar 1 instrução
            if (processo != null && processo.getEstado() == EstadoProcessoEnum.PRONTO) {

                gantt.add(processo.nome);

                Instrucao ins = processo.programa.codigo.get(processo.pc);
                System.out.println("t=" + tempo + ": " + processo.nome
                        + " executa pc=" + processo.pc + " " + descrever(ins));

                ResultadoVm resultadoVm = Vm.executarUmaInstrucao(processo);

                if (resultadoVm == ResultadoVm.IO) {
                    processo.bloquear(tempo);
                    System.out.println("t=" + tempo + ":   " + processo.nome
                            + " BLOQUEADO até t=" + processo.desbloqueiaEm);
                }

                if (resultadoVm == ResultadoVm.HALT) {
                    processo.estado = EstadoProcessoEnum.FINALIZADO;
                    System.out.println("t=" + tempo + ":   " + processo.nome + " FINALIZADO");
                }

                if (resultadoVm == ResultadoVm.FIM_CICLO) {
                    processo.estado = EstadoProcessoEnum.DORMINDO;
                    System.out.println("t=" + tempo + ":   " + processo.nome
                            + " FIM_CICLO (dorme até t=" + processo.proximaAtivacao + ")");
                }
            } else {
                gantt.add(".");
                System.out.println("t=" + tempo + ": CPU ociosa");
            }

            tempo++;
        }

        System.out.println("=== Fim da simulação (t=" + tempo + ") ===");
        imprimirGantt();
    }

    private void imprimirGantt() {

        System.out.println();
        System.out.println("=== Gantt ===");

        // largura da coluna do nome (maior nome + ":")
        int largura = 4;
        for (Processos p : processos) {
            if (p.nome.length() + 2 > largura) largura = p.nome.length() + 2;
        }
        String fmtNome = "%-" + largura + "s";

        // cabeçalho com os tempos
        System.out.print(String.format(fmtNome, ""));
        for (int t = 0; t < gantt.size(); t++) {
            System.out.print(String.format("%-3d", t));
        }
        System.out.println();

        // uma linha por processo
        for (Processos p : processos) {
            System.out.print(String.format(fmtNome, p.nome + ":"));
            for (String quem : gantt) {System.out.print(quem.equals(p.nome) ? "X  " : ".  ");
            }
            System.out.println();
        }
    }

    private void atualizarEstados() {

        for (Processos p : processos) {

            if (p.getEstado() == EstadoProcessoEnum.FINALIZADO) continue;

            // 1. desbloqueio de IO
            if (p.getEstado() == EstadoProcessoEnum.BLOQUEADO) {
                EstadoProcessoEnum antes = p.getEstado();
                p.verificarDesbloqueio(tempo);
                if (antes == EstadoProcessoEnum.BLOQUEADO
                        && p.getEstado() == EstadoProcessoEnum.PRONTO) {
                    System.out.println("t=" + tempo + ": " + p.nome + " DESBLOQUEADO");
                }
            }

            // 2. deadline perdido (antes da reativação)
            if (tempo >= p.deadline
                    && p.getEstado() != EstadoProcessoEnum.DORMINDO
                    && p.getEstado() != EstadoProcessoEnum.FINALIZADO
                    && !p.perdeuDeadline) {
                System.out.println("!! DEADLINE PERDIDO: " + p.nome + " em t=" + tempo);
                p.perdeuDeadline = true;
            }

            // 3. ativação periódica
            if (tempo == p.getProximaAtivacao()
                    && p.getEstado() != EstadoProcessoEnum.BLOQUEADO) {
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

    private boolean acabou(int tempoMax) {
        if (tempo > tempoMax) return true;
        for (Processos p : processos) {
            if (p.getEstado() != EstadoProcessoEnum.FINALIZADO) return false;
        }
        return true;
    }
}
