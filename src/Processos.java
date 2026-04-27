public class Processos {


    String nome;
    int Ci;                // execution time
    int tempoRestante;
    int periodo;           // Pi
    int deadline;          // absolute deadline
    int proximaAtivacao;   // next release time

    public Processos(String nome, int Ci, int periodo, int inicio) {
        this.nome = nome;
        this.Ci = Ci;
        this.periodo = periodo;
        this.proximaAtivacao = inicio;
        this.deadline = inicio + periodo;
        this.tempoRestante = 0; // só ativa quando chegar
    }

    public void ativar(int tempoAtual) {
        this.tempoRestante = Ci;
        this.deadline = tempoAtual + periodo;
        this.proximaAtivacao = tempoAtual + periodo;
    }

    public boolean terminou() {
        return tempoRestante <= 0;
    }
}
