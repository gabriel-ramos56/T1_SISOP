import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EscalonadorEDF {

    List<Processos> processos;

    public EscalonadorEDF(List<Processos> processos) {
        this.processos = processos;
    }

    public void executar(int tempoMax) {

        List<Processos> prontos = new ArrayList<>();

        for (int tempo = 0; tempo < tempoMax; tempo++) {

            // ativa tarefas periódicas
            for (Processos p : processos) {
                if (tempo == p.proximaAtivacao) {
                    p.ativar(tempo);
                    prontos.add(p);
                    System.out.println("Tempo " + tempo + ": " + p.nome + " ativado (deadline " + p.deadline + ")");
                }
            }

            // remove terminados
            prontos.removeIf(Processos::terminou);

            if (prontos.isEmpty()) {
                System.out.println("Tempo " + tempo + ": CPU ociosa");
                continue;
            }

            // EDF → menor deadline
            prontos.sort(Comparator.comparingInt(p -> p.deadline));

            Processos atual = prontos.get(0);

            System.out.println("Tempo " + tempo + ": executando " + atual.nome);

            atual.tempoRestante--;

            // perdeu deadline
            if (tempo >= atual.deadline && atual.tempoRestante > 0) {
                System.out.println("DEADLINE PERDIDO: " + atual.nome + " no tempo " + tempo);
            }
        }
    }
}
