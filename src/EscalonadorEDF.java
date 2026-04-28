import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EscalonadorEDF {

    private final Integer FIRST_PCB_PRONTO = 0;

    List<Processos> processos;

    public EscalonadorEDF(List<Processos> processos) {
        this.processos = processos;
    }

    public EscalonadorEDF() {}

    public Processos run(List<Processos> processos, int tempo) {

        List<Processos> prontos = new ArrayList<>();

        // pega processos prontos no tempo atual
        for (Processos p : processos) {
            if (tempo == p.getProximaAtivacao() && p.getEstado() != EstadoProcessoEnum.FINALIZADO) {
                p.ativar(tempo);
                prontos.add(p);
            }

            if (p.getEstado() == EstadoProcessoEnum.PRONTO) {
                prontos.add(p);
            }
        }

        if (prontos.isEmpty()) {
            return null;
        }

        // PEGA O PROCESSO COM MENOR DEADLINE AQUI :D <3
        prontos.sort(Comparator.comparingInt(Processos::getDeadline));

        return prontos.get(0);
    }
}
