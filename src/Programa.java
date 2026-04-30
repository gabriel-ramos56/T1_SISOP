import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Programa {

    List<Instrucao> codigo;
    HashMap<String, Integer> labels;
    HashMap<String, Integer> dados;

    public Programa() {
        this.codigo = new ArrayList<>();
        this.labels = new HashMap<>();
        this.dados = new HashMap<>();
    }

    public int tamanho() {
        return codigo.size() + dados.size();
    }
}
