import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        List<Processos> processos = new ArrayList<>();

        processos.add(new Processos("P1_LOOP", 6, 10, 0));
        processos.add(new Processos("P2_LOOP", 4, 7, 0));
        processos.add(new Processos("P3_LOOP", 2, 5, 0));

        Core core = new Core(processos);

        core.run();
    }
}