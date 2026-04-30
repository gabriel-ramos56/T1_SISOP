import java.util.Scanner;

public class VM {

    // MAQUINA QUE EXECUTA O ASSEMBLY (modo direto e imediato)


    private Scanner scanner = new Scanner(System.in);

    public ResultadoVm executarUmaInstrucao(Processos p) {

        // proteção: se o pc passou do fim do código, trata como HALT implícito
        if (p.pc < 0 || p.pc >= p.programa.codigo.size()) {
            System.out.println("[" + p.nome + "] pc=" + p.pc + " fora do código, HALT implícito");
            return ResultadoVm.HALT;
        }

        Instrucao ins = p.programa.codigo.get(p.pc);
        ResultadoVm resultado = ResultadoVm.OK;

        switch (ins.mnemonico) {

            case "LOAD":  p.acc = valor(ins, p);             p.pc++; break;
            case "STORE": p.dados.put(ins.operando, p.acc);  p.pc++; break;

            case "ADD":   p.acc = p.acc + valor(ins, p);     p.pc++; break;
            case "SUB":   p.acc = p.acc - valor(ins, p);     p.pc++; break;
            case "MULT":  p.acc = p.acc * valor(ins, p);     p.pc++; break;
            case "DIV":   p.acc = p.acc / valor(ins, p);     p.pc++; break;

            case "BRANY":  p.pc = p.programa.labels.get(ins.operando);                              break;
            case "BRPOS":  if (p.acc > 0)  p.pc = p.programa.labels.get(ins.operando); else p.pc++; break;
            case "BRZERO": if (p.acc == 0) p.pc = p.programa.labels.get(ins.operando); else p.pc++; break;
            case "BRNEG":  if (p.acc < 0)  p.pc = p.programa.labels.get(ins.operando); else p.pc++; break;

            case "SYSCALL":
                int tipo = Integer.parseInt(ins.operando);
                p.pc++;
                if (tipo == 0) {
                    resultado = ResultadoVm.HALT;
                } else if (tipo == 1) {
                    System.out.println("[" + p.nome + "] print: " + p.acc);
                    resultado = ResultadoVm.IO;
                } else if (tipo == 2) {
                    System.out.print("[" + p.nome + "] input: ");
                    p.acc = scanner.nextInt();
                    resultado = ResultadoVm.IO;
                }
                break;

            default:
                System.out.println("instrução desconhecida: " + ins.mnemonico);
                break;
        }

        // toda instrução custa 1 unidade de tempo
        p.tempoRestante--;

        // se não foi IO/HALT e o orçamento do período acabou -> FIM_CICLO
        if (resultado == ResultadoVm.OK && p.tempoRestante <= 0) {
            return ResultadoVm.FIM_CICLO;
        }

        return resultado;
    }

    // resolve o operando: imediato (#valor) -> número; direto -> valor da variável
    private int valor(Instrucao ins, Processos p) {
        if (ins.imediato) return Integer.parseInt(ins.operando);
        return p.dados.get(ins.operando);
    }
}
