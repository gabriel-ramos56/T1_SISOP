public class Processos {

    String nome;
    int unidades_CPU;
    int tempoRestante;
    int periodo;
    int deadline;
    int proximaAtivacao;
    int arrivalTime;
    EstadoProcessoEnum estado;
    int desbloqueiaEm;
    int tempoBloqueado;
    boolean perdeuDeadline;

    public Processos(String nome, int unidades_CPU, int periodo, int inicio) {
        this.nome = nome;
        this.unidades_CPU = unidades_CPU;
        this.periodo = periodo;
        this.arrivalTime = inicio;

        this.proximaAtivacao = inicio;
        this.deadline = inicio + periodo;
        this.tempoRestante = 0;
        this.estado = EstadoProcessoEnum.PRONTO;
    }

    public void ativar(int tempoAtual) {
        tempoRestante = unidades_CPU;
        deadline = tempoAtual + periodo;
        proximaAtivacao = tempoAtual + periodo;
        estado = EstadoProcessoEnum.PRONTO;
        perdeuDeadline = false;
    }

    public boolean terminou() {
        return tempoRestante <= 0;
    }

    public boolean estaPronto() {
        return estado == EstadoProcessoEnum.PRONTO;
    }

    public void bloquear(int tempoAtual) {
        estado = EstadoProcessoEnum.BLOQUEADO;
        desbloqueiaEm = tempoAtual + 2; // ou random 1-3
    }

    public void verificarDesbloqueio(int tempoAtual) {
        if (estado == EstadoProcessoEnum.BLOQUEADO && tempoAtual >= desbloqueiaEm) {
            estado = EstadoProcessoEnum.PRONTO;
        }
    }

//    -----------------------------------------------------------------------------------


    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getUnidades_CPU() {
        return unidades_CPU;
    }

    public void setUnidades_CPU(int unidades_CPU) {
        this.unidades_CPU = unidades_CPU;
    }

    public int getTempoRestante() {
        return tempoRestante;
    }

    public void setTempoRestante(int tempoRestante) {
        this.tempoRestante = tempoRestante;
    }

    public int getPeriodo() {
        return periodo;
    }

    public void setPeriodo(int periodo) {
        this.periodo = periodo;
    }

    public int getDeadline() {
        return deadline;
    }

    public void setDeadline(int deadline) {
        this.deadline = deadline;
    }

    public int getProximaAtivacao() {
        return proximaAtivacao;
    }

    public void setProximaAtivacao(int proximaAtivacao) {
        this.proximaAtivacao = proximaAtivacao;
    }

    public EstadoProcessoEnum getEstado() {
        return estado;
    }

    public void setEstado(EstadoProcessoEnum estado) {
        this.estado = estado;
    }

    public int getTempoBloqueado() {
        return tempoBloqueado;
    }

    public void setTempoBloqueado(int tempoBloqueado) {
        this.tempoBloqueado = tempoBloqueado;
    }
}
