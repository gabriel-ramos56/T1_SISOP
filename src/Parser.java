import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Parser {

    public static Programa carregar(String caminho) throws IOException {

        Programa prog = new Programa();

        BufferedReader br = new BufferedReader(new FileReader(caminho));

        String linha;
        boolean lendoCodigo = false;
        boolean lendoDados = false;

        while ((linha = br.readLine()) != null) {

            String trimmed = linha.trim();
            if (trimmed.isEmpty()) continue;

            String[] tokens = trimmed.split("\\s+");

            tokens = removerComentarios(tokens);
            if (tokens.length == 0) continue;

            String primeiro = tokens[0].toLowerCase();

            if (primeiro.equals(".code"))    { lendoCodigo = true;  lendoDados  = false; continue; }
            if (primeiro.equals(".endcode")) { lendoCodigo = false;                      continue; }
            if (primeiro.equals(".data"))    { lendoDados  = true;  lendoCodigo = false; continue; }
            if (primeiro.equals(".enddata")) { lendoDados  = false;                      continue; }

            if (lendoCodigo) {
                lerLinhaCodigo(tokens, prog);
            } else if (lendoDados) {
                lerLinhaDados(tokens, prog);
            }
        }

        br.close();
        return prog;
    }

    static String[] removerComentarios(String[] tokens) {

        List<String> resultado = new ArrayList<>();

        for (String t : tokens) {

            if (t.equals("#")) break;

            if (t.startsWith("#") && t.length() > 1) {
                if (ehNumero(t.substring(1))) {
                    resultado.add(t);
                } else {
                    break;
                }
            } else {
                resultado.add(t);
            }
        }

        return resultado.toArray(new String[0]);
    }

    static void lerLinhaCodigo(String[] tokens, Programa prog) {

        int i = 0;

        if (tokens[i].endsWith(":")) {
            String nomeLabel = tokens[i].substring(0, tokens[i].length() - 1);
            prog.labels.put(nomeLabel, prog.codigo.size());
            i++;
            if (i >= tokens.length) return;
        }

        String mnemonico = tokens[i].toUpperCase();
        i++;

        String operando = null;
        boolean imediato = false;

        if (i < tokens.length) {
            String op = tokens[i];
            if (op.startsWith("#")) {
                operando = op.substring(1);
                imediato = true;
            } else {
                operando = op;
            }
        }

        prog.codigo.add(new Instrucao(mnemonico, operando, imediato));
    }

    static void lerLinhaDados(String[] tokens, Programa prog) {

        if (tokens.length < 2) return;

        String nome = tokens[0];
        int valor = Integer.parseInt(tokens[1]);
        prog.dados.put(nome, valor);
    }

    static boolean ehNumero(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
