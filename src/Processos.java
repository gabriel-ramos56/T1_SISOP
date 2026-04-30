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

    // estado da VM (cada processo tem o seu)
    Programa programa;
    int acc;
    int pc;
    java.util.HashMap<String, Integer> dados;

    public Processos(String nome, int unidades_CPU, int periodo, int inicio) {
        this.nome = nome;
        this.unidades_CPU = unidades_CPU;
        this.periodo = periodo;
        this.arrivalTime = inicio;

        this.proximaAtivacao = inicio;
        this.deadline = inicio + periodo;
        this.tempoRestante = 0;
        this.estado = EstadoProcessoEnum.DORMINDO;   // só vira PRONTO quando ativar
    }

    public Processos(String nome, int unidades_CPU, int periodo, int inicio, Programa programa) {
        this(nome, unidades_CPU, periodo, inicio);
        this.programa = programa;
        this.acc = 0;
        this.pc = 0;
        this.dados = new java.util.HashMap<>(programa.dados);   // cópia das variáveis
    }

    public void ativar(int tempoAtual) {
        tempoRestante = unidades_CPU;
        deadline = tempoAtual + periodo;
        proximaAtivacao = tempoAtual + periodo;
        estado = EstadoProcessoEnum.PRONTO;
        perdeuDeadline = false;

        // nova instância da tarefa periódica: reseta o estado da VM
        if (programa != null) {
            acc = 0;
            pc = 0;
            dados = new java.util.HashMap<>(programa.dados);
        }
    }

    public boolean terminou() {
        return tempoRestante <= 0;
    }

    public boolean estaPronto() {
        return estado == EstadoProcessoEnum.PRONTO;
    }

    private static final java.util.Random rand = new java.util.Random();

    public void bloquear(int tempoAtual) {
        estado = EstadoProcessoEnum.BLOQUEADO;
        int duracao = 1 + rand.nextInt(3);   // 1, 2 ou 3
        desbloqueiaEm = tempoAtual + duracao;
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
