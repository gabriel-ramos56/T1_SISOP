import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {
        String arquivoConfig = args.length > 0 ? args[0] : "src/Arquivos/simulacao.txt";
        ConfigSimulacao config = ConfigSimulacao.carregar(arquivoConfig);
        List<Processos> processos = new ArrayList<>();

        for (ConfigSimulacao.ItemProcesso item : config.processos) {
            Programa programa = Parser.carregar(item.arquivoPrograma);
            processos.add(new Processos(item.nome, item.ci, item.periodo, item.inicio, programa));
        }

        Core core = new Core(processos, config.tempoTotal);
        core.run();
    }
}
