import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {

        List<Processos> lista = new ArrayList<>();

        lista.add(new Processos("T1", 2, 5, 0));
        lista.add(new Processos("T2", 1, 3, 0));

        EscalonadorEDF esc = new EscalonadorEDF(lista);
        esc.executar(20);
    }
}