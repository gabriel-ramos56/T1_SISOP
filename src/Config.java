import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Config {


    // Lê um arquivo de configuração com uma tarefa por linha:
    //   nome  caminhoPrograma  Ci  Pi  arrivalTime
    // Linhas em branco e linhas começando com '#' são ignoradas.
    public static List<Processos> carregar(String caminho) throws IOException {

        List<Processos> processos = new ArrayList<>();
        HashMap<String, Programa> cache = new HashMap<>();   // não recarrega o mesmo .txt

        BufferedReader br = new BufferedReader(new FileReader(caminho));
        String linha;

        while ((linha = br.readLine()) != null) {

            String trimmed = linha.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;

            String[] tokens = trimmed.split("\\s+");
            if (tokens.length < 5) {
                System.out.println("config: linha ignorada (formato inválido): " + linha);
                continue;
            }

            String nome           = tokens[0];
            String caminhoPrograma = tokens[1];
            int Ci                = Integer.parseInt(tokens[2]);
            int Pi                = Integer.parseInt(tokens[3]);
            int arrivalTime       = Integer.parseInt(tokens[4]);

            Programa prog = cache.get(caminhoPrograma);
            if (prog == null) {
                prog = Parser.carregar(caminhoPrograma);
                cache.put(caminhoPrograma, prog);
            }

            processos.add(new Processos(nome, Ci, Pi, arrivalTime, prog));
        }

        br.close();
        return processos;
    }
}
