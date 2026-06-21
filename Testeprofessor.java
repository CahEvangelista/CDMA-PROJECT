package cdma;

import java.io.File;
import java.util.Scanner;

public class Testeprofessor {

    // Função que lê o ficheiro txt e converte para um array de doubles
    public static double[] lerSinal(String caminho) {
        try {
            Scanner scanner = new Scanner(new File(caminho));
            String linha = scanner.nextLine(); // O ficheiro tem os valores na mesma linha separados por vírgula
            String[] valores = linha.split(",");
            double[] sinal = new double[valores.length];
            
            for (int i = 0; i < valores.length; i++) {
                sinal[i] = Double.parseDouble(valores[i]);
            }
            scanner.close();
            return sinal;
        } catch (Exception e) {
            System.out.println("Erro ao ler o ficheiro! Verifica se o colocaste na pasta correta.");
            e.printStackTrace();
            return null;
        }
    }

    public static void main(String[] args) {
        // 1. Ler o sinal do ficheiro do professor
        String caminhoFicheiro = "/Users/catarinaevangelista/Downloads/cdma-signal-generator-master/src/cdma/c1-2.txt";
        double[] sinalDoProfessor = lerSinal(caminhoFicheiro);
        
        if (sinalDoProfessor == null) return; // Se falhar a leitura, para o programa
        
        System.out.println("Sinal do professor lido com sucesso!");
        System.out.println("Total de amostras no canal: " + sinalDoProfessor.length);

        // 2. Os dados fornecidos pelo professor
        int amostragem = 7; // "Sampling rate is 7 samples/chip"
        System.out.println("Amostragem definida: " + amostragem);
        
        // 3. Descobrir os códigos (Assumindo Matriz de Hadamard de Ordem 4)
        int[][] matriz = Matriz_Hadamard.gerador_matriz_hadamard(4); 
        Recetor r = new Recetor();
        
        // 4. Descodificar a mensagem do Emissor 1 (usando a linha 1 da matriz)
        int[] mensagem1 = r.finalSignal(sinalDoProfessor, matriz[1], amostragem);
        System.out.println("\n--- MENSAGEM DO EMISSOR 1 RECUPERADA ---");
        imprimirBits(mensagem1);
        
        // 5. Descodificar a mensagem do Emissor 2 (usando a linha 2 da matriz)
        int[] mensagem2 = r.finalSignal(sinalDoProfessor, matriz[2], amostragem);
        System.out.println("\n--- MENSAGEM DO EMISSOR 2 RECUPERADA ---");
        imprimirBits(mensagem2);
        
        // 6. Desenhar os Gráficos
        Plot.grafico(sinalDoProfessor, "1. Canal (Sinal do Professor)");
        Plot.grafico(formatarBitsParaDegrau(mensagem1), "2. Mensagem Recuperada - Emissor 1");
        Plot.grafico(formatarBitsParaDegrau(mensagem2), "3. Mensagem Recuperada - Emissor 2");
    }
    
    
    
    // Função  para imprimir 
    private static void imprimirBits(int[] mensagem) {
        for (int i = 0; i < mensagem.length; i++) {
            System.out.print(mensagem[i] + " ");
        }
        System.out.println();
    }

    // desenhar o gráfico em degrau sem declives
    private static double[] formatarBitsParaDegrau(int[] bitsOriginais) {
        int fatorLargura = 50; 
        double[] sinalDegrau = new double[bitsOriginais.length * fatorLargura];
        for (int i = 0; i < bitsOriginais.length; i++) {
            double valorVisual = (bitsOriginais[i] > 0) ? 1.0 : 0.0; 
            for (int j = 0; j < fatorLargura; j++) {
                sinalDegrau[i * fatorLargura + j] = valorVisual;
            }
        }
        return sinalDegrau;
    }
}