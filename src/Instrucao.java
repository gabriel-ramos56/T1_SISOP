public class Instrucao {

    String mnemonico;
    String operando;
    boolean imediato;

    public Instrucao(String mnemonico, String operando, boolean imediato) {
        this.mnemonico = mnemonico;
        this.operando = operando;
        this.imediato = imediato;
    }
}
