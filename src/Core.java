import java.util.List;

import static java.lang.Math.random;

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
        while (!acabou()) {

            // 1. atualizar processos (chegada / desbloqueio)
            atualizarEstados();

            // 2. escolher processo
            Processos processo = escalonador.run(processos, tempo);

            // 3. executar 1 instrução
            if (processo != null && processo.getEstado() == EstadoProcessoEnum.PRONTO) {
                ResultadoVm resultadoVm = Vm.executarUmaInstrucao(processo);

                if (resultadoVm == ResultadoVm.IO) {
                    processo.bloquear(tempo);
                }

                if (resultadoVm == ResultadoVm.FIM_CICLO) {
                    processo.ativar(tempo);
                }
            }
            tempo++;
        }
    }

    private void atualizarEstados() {

        for (Processos p : processos) {

            // 1. desbloqueio de IO
            p.verificarDesbloqueio(tempo);

            // 2. ativação periódica
            if (tempo == p.getProximaAtivacao()) {
                p.ativar(tempo);
            }
        }
    }

    private boolean acabou() {
        return tempo > 100;
    }
}
