import java.util.List;

public class Core {

    Integer tempo = 0;
    List<Processos> processos;
    EscalonadorEDF escalonador;
    VM Vm;

    Core(  List<Processos> processos){
        this.processos = processos;
        this.escalonador = new EscalonadorEDF();
        this.Vm = new VM();
    }

    public void run() {

        System.out.println("=== Início da processo ===");

        while (!acabou()) {

            // 1. atualizar processos (chegada / desbloqueio)
            atualizarEstados();

            // 2. escolher processo
            Processos processo = escalonador.run(processos, tempo);

            // 3. executar 1 instrução
            if (processo != null && processo.getEstado() == EstadoProcessoEnum.PRONTO) {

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
                    processo.setEstado(EstadoProcessoEnum.BLOQUEADO);
                    processo.desbloqueiaEm = processo.getProximaAtivacao();

                    System.out.println("t=" + tempo + ":   " + processo.nome
                            + " FIM_CICLO, aguardando próxima ativação em t="
                            + processo.desbloqueiaEm);
                }
            } else {
                System.out.println("t=" + tempo + ": CPU livre (sem tarefas para executar)");
            }
            tempo++;
        }

        System.out.println("=== Fim da processo (t=" + tempo + ") ===");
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

            // 2. ativação periódica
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

    private boolean acabou() {
        if (tempo > 100) return true;
        for (Processos p : processos) {
            if (p.getEstado() != EstadoProcessoEnum.FINALIZADO) return false;
        }
        return true;
    }
}
