import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {

        int sch_pol = 1;   // política de escalonamento (EDF)

        Programa prog1 = Parser.carregar("src/Arquivos/prog1.txt");

        List<Processos> processos = new ArrayList<>();
        processos.add(new Processos("Processo 1", 30, 100, 0, prog1));
        Core core = new Core(processos);
        core.run();
    }
}
