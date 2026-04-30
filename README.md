Como usar:

1. Editar este arquivo para configurar a simulação:
src/Arquivos/simulacao.txt

2. O formato do arquivo é:
tempo_total=120
processo=Processo 1;src/Arquivos/prog1.txt;30;100;0
processo=Processo 2;src/Arquivos/prog2.txt;30;100;0
processo=Processo 3;src/Arquivos/prog3.txt;30;100;0

3. Rodar:
./scripts/run.sh

4. Compilar sem rodar:
./scripts/build.sh
