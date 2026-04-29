import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {

        int sch_pol = 1;   // política de escalonamento (EDF)

        Programa prog1 = Parser.carregar("../../exemplos_extraidos/prog1.txt");

        List<Processos> processos = new ArrayList<>();
        processos.add(new Processos("T1", 6, 10, 0, prog1));

        Core core = new Core(processos);
        core.run();
    }
}
