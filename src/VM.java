import java.util.Random;
public class VM {

    //MAQUINA QUE EXECUTA O ASSEMBLY TOTALMENTE MOCADA FAZER TAMBÉM



    private Random rand = new Random();

    public ResultadoVm executarUmaInstrucao(Processos p) {

        p.tempoRestante--;

        if (p.tempoRestante <= 0) {
            return ResultadoVm.FIM_CICLO;
        }

        if (rand.nextInt(10) == 0) {
            return ResultadoVm.IO;
        }

        return ResultadoVm.OK;
    }
}
