import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Programa {


    List<Instrucao> codigo;                  // lista de instruções na ordem do .code
    HashMap<String, Integer> labels;         // nome do label -> índice no código
    HashMap<String, Integer> dados;          // nome da variável -> valor atual

    public Programa() {
        this.codigo = new ArrayList<>();
        this.labels = new HashMap<>();
        this.dados = new HashMap<>();
    }

    // número de posições de memória ocupadas (instruções + variáveis)
    public int tamanho() {
        return codigo.size() + dados.size();
    }
}
