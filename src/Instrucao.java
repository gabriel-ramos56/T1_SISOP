public class Instrucao {


    String mnemonico;       // ex: LOAD, ADD, BRZERO, SYSCALL
    String operando;        // nome da variável, label, ou número (sem o #)
    boolean imediato;       // true se veio com '#' (modo imediato)

    public Instrucao(String mnemonico, String operando, boolean imediato) {
        this.mnemonico = mnemonico;
        this.operando = operando;
        this.imediato = imediato;
    }
}
