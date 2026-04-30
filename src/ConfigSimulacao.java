import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ConfigSimulacao {

    int tempoTotal;
    List<ItemProcesso> processos;

    public ConfigSimulacao() {
        this.processos = new ArrayList<>();
    }

    public static ConfigSimulacao carregar(String caminho) throws IOException {
        ConfigSimulacao config = new ConfigSimulacao();

        try (BufferedReader br = new BufferedReader(new FileReader(caminho))) {
            String linha;
            int numeroLinha = 0;

            while ((linha = br.readLine()) != null) {
                numeroLinha++;
                String trimmed = linha.trim();

                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }

                if (trimmed.startsWith("tempo_total=")) {
                    String valor = trimmed.substring("tempo_total=".length()).trim();
                    config.tempoTotal = Integer.parseInt(valor);
                    continue;
                }

                String payload = trimmed;
                if (payload.startsWith("processo=")) {
                    payload = payload.substring("processo=".length()).trim();
                }

                String[] partes = payload.split(";");
                if (partes.length != 5) {
                    throw new IllegalArgumentException(
                            "Formato inválido na linha " + numeroLinha
                                    + ". Use: processo=nome;arquivo;ci;periodo;inicio");
                }

                String nome = partes[0].trim();
                String arquivoPrograma = partes[1].trim();
                int ci = Integer.parseInt(partes[2].trim());
                int periodo = Integer.parseInt(partes[3].trim());
                int inicio = Integer.parseInt(partes[4].trim());

                config.processos.add(new ItemProcesso(nome, arquivoPrograma, ci, periodo, inicio));
            }
        }

        if (config.tempoTotal <= 0) {
            throw new IllegalArgumentException("tempo_total deve ser maior que 0 no arquivo de configuração");
        }
        if (config.processos.isEmpty()) {
            throw new IllegalArgumentException("Nenhum processo encontrado no arquivo de configuração");
        }

        return config;
    }

    public static class ItemProcesso {
        String nome;
        String arquivoPrograma;
        int ci;
        int periodo;
        int inicio;

        public ItemProcesso(String nome, String arquivoPrograma, int ci, int periodo, int inicio) {
            this.nome = nome;
            this.arquivoPrograma = arquivoPrograma;
            this.ci = ci;
            this.periodo = periodo;
            this.inicio = inicio;
        }
    }
}
