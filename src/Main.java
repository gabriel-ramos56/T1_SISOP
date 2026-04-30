import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {

        int sch_pol = 1;   // política de escalonamento (EDF)

        String caminhoConfig = (args.length >= 1) ? args[0] : "../config.txt";
        int tempoMax         = (args.length >= 2) ? Integer.parseInt(args[1]) : 20;

        System.out.println("============================================");
        System.out.println("  Config carregado : " + caminhoConfig);
        System.out.println("  Tempo máximo     : " + tempoMax + " unidades");
        System.out.println("  Política (sch_pol): " + sch_pol + " (EDF)");
        System.out.println("============================================");

        List<Processos> processos = Config.carregar(caminhoConfig);

        System.out.println("  Tarefas carregadas:");
        for (Processos p : processos) {
            System.out.println("    " + p.nome
                    + "  Ci=" + p.unidades_CPU
                    + "  Pi=" + p.periodo
                    + "  arrival=" + p.arrivalTime);
        }
        System.out.println("============================================");
        System.out.println();

        Core core = new Core(processos);
        core.run(tempoMax);
    }
}
