import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EscalonadorEDF {

    public EscalonadorEDF() {}

    // devolve o processo com menor deadline absoluto entre os PRONTOS
    public Processos run(List<Processos> processos, int tempo) {

        List<Processos> prontos = new ArrayList<>();

        for (Processos p : processos) {
            if (p.getEstado() == EstadoProcessoEnum.PRONTO) {
                prontos.add(p);
            }
        }

        if (prontos.isEmpty()) {
            return null;
        }

        // EDF -> menor deadline absoluto vence
        prontos.sort(Comparator.comparingInt(Processos::getDeadline));

        return prontos.get(0);
    }
}
