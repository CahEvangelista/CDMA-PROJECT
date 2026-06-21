package cdma;

import java.util.Arrays;

public class Main {
    
    private static int[] geradorMensagem(int length){
        int[] mensagem = new int[length];
        for (int i=0; i < mensagem.length; i++){
            mensagem[i] = (Math.random() > 0.5) ? 1 : -1;
        }
        return mensagem;
    }

    // função para imprimir o sinal CDMA
    public static void printCDMA(double[] cdma) {
        String mensagem = "";
        for(int i=0; i < cdma.length - 1; i++) {
            mensagem += cdma[i] + ",";
        }
        mensagem += cdma[cdma.length - 1];
        System.out.println(mensagem);
    }

    //esticar os bits até 1 e -1 para facilitar a visualização do gráfico
    private static double[] formatarBitsParaDegrau(int[] bits) {
        int fator = 20; 
        double[] res = new double[bits.length * fator];
        for (int i = 0; i < bits.length; i++) {
            double val = (bits[i] > 0) ? 1.0 : -1.0; 
            for (int j = 0; j < fator; j++) res[i * fator + j] = val;
        }
        return res;
    }

    //calcular ber, comparar a mensagem original com a recuperada e se tiver erro dá err+, depois devide pelo numero total
    private static double calculateBER(int[] signalinitial, int[] signalreceived) {
        int error = 0;
        for(int i=0; i < signalinitial.length; i++) {
            if(i >= signalreceived.length || signalinitial[i] != signalreceived[i]) 
            error++;
        }
        return (double) error / signalinitial.length;
    }

    public static void imprimirCrescimentoBER(double[][] dadosBER, String nomeEmissor) {
        
        System.out.println("  EVOLUÇÃO DO BER - " + nomeEmissor);
        System.out.println("  SNR (dB)  |  Taxa de Erro (BER)");
        for (int i = 0; i < dadosBER.length; i++) {
        // dadosBER[i][0] é o nível de ruído em dB
        // dadosBER[i][1] é o valor do BER calculado
        System.out.printf("   %5.1f dB  |  %10.4f\n", dadosBER[i][0], dadosBER[i][1]);
    }
  }
    private static double[] simularAtraso(double[] sinalOriginal, int atraso, int tamanhoJanela) {
        
        // Cria a "janela" de tempo total com o tamanho que definimos
        double[] sinalComAtraso = new double[tamanhoJanela];

        for (int i = 0; i < tamanhoJanela; i++) {
            
            // colocar atraso
            if (i < atraso) {
                sinalComAtraso[i] = 0.0; // O emissor ainda não começou a transmitir, então o sinal é zero
            } 
            
            //enviar mensagem
            else if (i >= atraso && i < atraso + sinalOriginal.length) { 
                //a mensagem é enviada apartir de quando acaba o atraso
                sinalComAtraso[i] = sinalOriginal[i - atraso]; 
            } 
            
            // final
            else {
                sinalComAtraso[i] = 0.0; // O emissor já se calou
            }
        }  
        return sinalComAtraso; 
    }
    // função para extrair a coluna do BER para o gráfico
    private static double[] extrairColunaBER(double[][] matrizBER) {
        double[] colunaY = new double[matrizBER.length];
        for (int i = 0; i < matrizBER.length; i++) {
            double valorBER = matrizBER[i][1]; 

            //quando o log é 0 ele é -infinito logo temos de dar um numero mt pequeno para o gráfico não ficar com um pico infinito
            if(valorBER == 0.0) {
                valorBER = 1e-9; 
            }
            colunaY[i] = valorBER;
        }
        return colunaY;
    }
//main da demo1 e 2
    //main das primeiras fases
    public static void main1e2(String[] args) {
        
        int[][] codigodeespalhamento = Matriz_Hadamard.gerador_matriz_hadamard(4);
        Matriz_Hadamard.print_matriz(codigodeespalhamento);
        int amostragem = 4;

        // Mensagens originais
        int[] msg1 = geradorMensagem(16);
        int[] msg2 = geradorMensagem(16);
        int[] msg3 = geradorMensagem(16);
        int[] msg4 = geradorMensagem(16);
        int[] msg5 = geradorMensagem(16);

        System.out.println("Mensagem E1: " + Arrays.toString(msg1));
        System.out.println("Codigo E1:   " + Arrays.toString(codigodeespalhamento[1]));
        System.out.println("Mensagem E2: " + Arrays.toString(msg2));
        System.out.println("Codigo E2:   " + Arrays.toString(codigodeespalhamento[2]));


        // Geração de Sinais
        Emissor e1 = new Emissor("E1", codigodeespalhamento[1], amostragem);
        Emissor e2 = new Emissor("E2", codigodeespalhamento[2], amostragem);
        Emissor e3 = new Emissor("E3", codigodeespalhamento[3], amostragem);
        Emissor e4 = new Emissor("E4", codigodeespalhamento[4], amostragem);
        Emissor e5 = new Emissor("E5", codigodeespalhamento[5], amostragem);
        
        // Gerar os sinais CDMA para cada emissor
        double[] s1 = e1.generateCDMASignal(msg1);
        double[] s2 = e2.generateCDMASignal(msg2);
        double[] s3 = e3.generateCDMASignal(msg3);
        double[] s4 = e4.generateCDMASignal(msg4);
        double[] s5 = e5.generateCDMASignal(msg5);

        //1º fase - Canal com 2 emissores
        Canal canal = new Canal(20);
        double[] at = {1.0, 1.0}; 
        double[] sinalNoCanal = canal.getChannelOutputSignal(at, s1, s2);
       
        //ver o sinal que esta a passar no sinal
        // System.out.println("\n Sinal no Canal ");
        //printCDMA(sinalNoCanal);

        Plot.grafico(formatarBitsParaDegrau(msg1), "Emissor 1 Sinal Original");
        Plot.grafico(formatarBitsParaDegrau(msg2), "Emissor 2 Sinal Original");
        Plot.grafico(sinalNoCanal, "A passar no canal (sinal1+sinal2 + ruído)");
        
        Recetor r1 = new Recetor();
        Recetor r2 = new Recetor();

        int[] menrecuperada1 = r1.finalSignal(sinalNoCanal, codigodeespalhamento[1], amostragem);
        int[] menrecuperada2 = r2.finalSignal(sinalNoCanal, codigodeespalhamento[2], amostragem);
       

        Plot.grafico(formatarBitsParaDegrau(menrecuperada1), " Sinal1 Recuperado");
        Plot.grafico(formatarBitsParaDegrau(menrecuperada2), " Sinal2 Recuperado");

        // fase com 3 emissores
        System.out.println("/n");
        System.out.println("Mensagem E3: " + Arrays.toString(msg3));
        System.out.println("Codigo E3:   " + Arrays.toString(codigodeespalhamento[3]));
        System.out.println("Mensagem E4: " + Arrays.toString(msg4));
        System.out.println("Codigo E4:   " + Arrays.toString(codigodeespalhamento[4])); 
        System.out.println("Mensagem E5: " + Arrays.toString(msg5));
        System.out.println("Codigo E5:   " + Arrays.toString(codigodeespalhamento[5]));
        
        Plot.grafico(formatarBitsParaDegrau(msg3), "Emissor3 Sinal Original");
        Plot.grafico(formatarBitsParaDegrau(msg4), "Emissor4 Sinal Original");
        Plot.grafico(formatarBitsParaDegrau(msg5), "Emissor5 Sinal Original");

        double[] at3 = {1.0, 0.5, 0.2};
        double[] sinal3 = canal.getChannelOutputSignal(at3, s3, s4, s5);
        
        Plot.grafico(sinal3, " Canal (sinal3,sinal4,sinal5 + Ruído + Atenuação)");

        Recetor r3 = new Recetor();
        Recetor r4 = new Recetor();
        Recetor r5 = new Recetor();

        int[] menrecuperada3 = r3.finalSignal(sinal3, codigodeespalhamento[3], amostragem);
        int[] menrecuperada4 = r4.finalSignal(sinal3, codigodeespalhamento[4], amostragem);
        int[] menrecuperada5 = r5.finalSignal(sinal3, codigodeespalhamento[5], amostragem);

        Plot.grafico(formatarBitsParaDegrau(menrecuperada3), "Emissor3 Sinal Recuperado");
        Plot.grafico(formatarBitsParaDegrau(menrecuperada4), "Emissor4 Sinal Recuperado");
        Plot.grafico(formatarBitsParaDegrau(menrecuperada5), "Emissor5 Sinal Recuperado");
    
    }  


    private static double[][] MainBER_Cen1(int[] msg, int[] codigo, int amostragem, double[] s1) {
        double[][] dadosBERSNR = new double[11][2]; 
        Recetor r = new Recetor(); 
        int aux = 0; 
        for (int i = -30; i <= 20; i += 5) {
            Canal c = new Canal(i); 
            double[] at = {1.0}; // Apenas 1 sinal
            double[] sinalMisturado = c.getChannelOutputSignal(at, s1);
            int[] msgRecuperada = r.finalSignal(sinalMisturado, codigo, amostragem);
            dadosBERSNR[aux][0] = i; 
            dadosBERSNR[aux][1] = calculateBER(msg, msgRecuperada); 
            aux++;
        }
        return dadosBERSNR;
    }
    private static double[][] MainBER_Cen2(int[] msg1,int[] codigo1, int amostragem1, double[] s1, double[] s2, double[] s3, double[] s4, double[] s5) {
        double[][] dadosBERSNR = new double[11][2]; 
        Recetor r = new Recetor(); 
        int aux = 0; 
        for (int i = -30; i <= 20; i += 5) {
            Canal c = new Canal(i); 
            double[] at = {1.0, 1.0, 1.0, 1.0, 1.0}; 
            double[] sinalMisturado = c.getChannelOutputSignal(at, s1, s2, s3, s4, s5);
            int[] msgRecuperada1 = r.finalSignal(sinalMisturado, codigo1, amostragem1);
            dadosBERSNR[aux][0] = i; 
            dadosBERSNR[aux][1] = calculateBER(msg1, msgRecuperada1); 
            aux++;
        }
        return dadosBERSNR;
    }
    
    private static double[][] MainBER_Cen3(int[] msg, int[] codigo, int amostragem, double[] s1, double[] s2, double[] s3, double[] s4, double[] s5) {
        double[][] dadosBERSNR = new double[11][2]; 
        Recetor r = new Recetor(); 
        int aux = 0; 
        for (int i = -30; i <= 20; i += 5) {
            Canal c = new Canal(i); 
            double[] at = {1.0, 1.0, 1.0, 1.0, 1.0}; // Misturamos 5 sinais 
            double[] sinalMisturado = c.getChannelOutputSignal(at, s1, s2, s3, s4, s5);
            int[] msgRecuperada = r.finalSignal(sinalMisturado, codigo, amostragem);
            dadosBERSNR[aux][0] = i; 
            dadosBERSNR[aux][1] = calculateBER(msg, msgRecuperada); 
            aux++;
        }
        return dadosBERSNR;
    }
    private static double[][] MainBER_Cen4(int[] msg, int[] codigo, int amostragem, double[] s1, double[] s2, double[] s3, double[] s4, double[] s5) {
        double[][] dadosBERSNR = new double[11][2]; 
        Recetor r = new Recetor(); 
        int aux = 0; 
        for (int i = -30; i <= 20; i += 5) {
            Canal c = new Canal(i); 
            double[] at = {1.0, 1.0, 1.0, 1.0, 1.0}; 
            double[] sinalMisturado = c.getChannelOutputSignal(at, s1, s2, s3, s4, s5);
            
            // A MAGIA ESTÁ AQUI: Chamamos a tua nova função!
            int[] msgRecuperada = r.finalSignalWithSync(sinalMisturado, codigo, amostragem);
            
            dadosBERSNR[aux][0] = i; 
            dadosBERSNR[aux][1] = calculateBER(msg, msgRecuperada); 
            aux++;
        }
        return dadosBERSNR;
    }
    //main da demo3
  public static void main3(String[] args) {
        
        int[][] codigodeespalhamento = Matriz_Hadamard.gerador_matriz_hadamard(4);
        int amostragem = 8; // 32 amostras por bit para garantir que o gráfico do BER vs SNR fica suave

        // 10000 bits para garantir que a curva do gráfico fica suave
        int[] msg1 = geradorMensagem(100000); 
        int[] msg2 = geradorMensagem(100000);
        int[] msg3 = geradorMensagem(100000);
        int[] msg4 = geradorMensagem(100000);
        int[] msg5 = geradorMensagem(100000);

        Emissor e1 = new Emissor("E1", codigodeespalhamento[1], amostragem);
        Emissor e2 = new Emissor("E2", codigodeespalhamento[2], amostragem);
        Emissor e3 = new Emissor("E3", codigodeespalhamento[3], amostragem);
        Emissor e4 = new Emissor("E4", codigodeespalhamento[4], amostragem);
        Emissor e5 = new Emissor("E5", codigodeespalhamento[5], amostragem);
        
        double[] s1 = e1.generateCDMASignal(msg1);
        double[] s2 = e2.generateCDMASignal(msg2);
        double[] s3 = e3.generateCDMASignal(msg3);
        double[] s4 = e4.generateCDMASignal(msg4);
        double[] s5 = e5.generateCDMASignal(msg5);

        // cenario 1
        System.out.println("\ncenario 1: Emissor Único ");
        double[][] berCenario1 = MainBER_Cen1(msg1, codigodeespalhamento[1], amostragem, s1);
        imprimirCrescimentoBER(berCenario1, " 1 - E1 Isolado");
        Plot.graficoComparacao(
            "DEMO 3: CENÁRIO 1 - Desempenho do E1 Isolado", 
            new String[]{"Cenário 1 (Sinal Limpo Isolado)"}, 
            extrairColunaBER(berCenario1)
        );

        // cenario 2
        System.out.println("\ncenario 2: Vários Emissores Sincronizados");
        double[][] berCenario2 = MainBER_Cen2(msg1, codigodeespalhamento[1], amostragem, s1, s2, s3, s4, s5);
        double[][] berCen2_E2 = MainBER_Cen2(msg2, codigodeespalhamento[2], amostragem, s1, s2, s3, s4, s5);
        double[][] berCen2_E3 = MainBER_Cen2(msg3, codigodeespalhamento[3], amostragem, s1, s2, s3, s4, s5);
        double[][] berCen2_E4 = MainBER_Cen2(msg4, codigodeespalhamento[4], amostragem, s1, s2, s3, s4, s5);
        double[][] berCen2_E5 = MainBER_Cen2(msg5, codigodeespalhamento[5], amostragem, s1, s2, s3, s4, s5);  
         imprimirCrescimentoBER(berCenario2, "CENÁRIO 2 - E1 com 5 Utilizadores Sync");
        imprimirCrescimentoBER(berCen2_E2, "CENÁRIO 2 - E2 com 5 Utilizadores Sync");
        imprimirCrescimentoBER(berCen2_E3, "CENÁRIO 2 - E3 com 5 Utilizadores Sync");
        imprimirCrescimentoBER(berCen2_E4, "CENÁRIO 2 - E4 com 5 Utilizadores Sync");
        imprimirCrescimentoBER(berCen2_E5, "CENÁRIO 2 - E5 com 5 Utilizadores Sync");
        //desenhar os gráficos do BER vs SNR para cada sinal
        double[] linhaCen1_E1 = extrairColunaBER(berCenario1);
        double[] linhaCen2_E1 = extrairColunaBER(berCenario2);

        
        Plot.graficoComparacao(
                "DEMO 3: CENÁRIO 2 - Comparação (Isolado vs Sincronizados)", 
                new String[]{"Cenário 1 (E1 Isolado)", "Cenário 2 (E1 com 5 Sync)"}, 
                linhaCen1_E1, 
                linhaCen2_E1
        );

        // cenario 3
        System.out.println("\ncenario3: Emissores Dessincronizados");
        int tamanhoJanelaDemo3 = s1.length + 80; 
        double[] s1_atrasado = simularAtraso(s1, 20, tamanhoJanelaDemo3);   
        double[] s2_sematrasado = simularAtraso(s2, 0, tamanhoJanelaDemo3); 
        double[] s3_sematrasado = simularAtraso(s3, 0, tamanhoJanelaDemo3); 
        double[] s4_sematrasado = simularAtraso(s4, 0, tamanhoJanelaDemo3); 
        double[] s5_sematrasado = simularAtraso(s5, 0, tamanhoJanelaDemo3); 

        double[][] berCenario3 = MainBER_Cen3(msg1, codigodeespalhamento[1], amostragem, s1_atrasado, s2_sematrasado, s3_sematrasado, s4_sematrasado, s5_sematrasado);
        double[][] berCen3_E2 = MainBER_Cen3(msg2, codigodeespalhamento[2], amostragem, s1_atrasado, s2_sematrasado, s3_sematrasado, s4_sematrasado, s5_sematrasado);
        double[][] berCen3_E3 = MainBER_Cen3(msg3, codigodeespalhamento[3], amostragem, s1_atrasado, s2_sematrasado, s3_sematrasado, s4_sematrasado, s5_sematrasado);
        double[][] berCen3_E4 = MainBER_Cen3(msg4, codigodeespalhamento[4], amostragem, s1_atrasado, s2_sematrasado, s3_sematrasado, s4_sematrasado, s5_sematrasado);
        double[][] berCen3_E5 = MainBER_Cen3(msg5, codigodeespalhamento[5], amostragem, s1_atrasado, s2_sematrasado, s3_sematrasado, s4_sematrasado, s5_sematrasado);
        imprimirCrescimentoBER(berCenario3, "CENÁRIO 3 - E1 com 5 Utilizadores DESSINC");
        imprimirCrescimentoBER(berCen3_E2, "CENÁRIO 3 - E2 com 5 Utilizadores DESSINC");
        imprimirCrescimentoBER(berCen3_E3, "CENÁRIO 3 - E3 com 5 Utilizadores DESSINC");
        imprimirCrescimentoBER(berCen3_E4, "CENÁRIO 3 - E4 com 5 Utilizadores DESSINC");
        imprimirCrescimentoBER(berCen3_E5, "CENÁRIO 3 - E5 com 5 Utilizadores DESSINC");
        //grafico do BER vs SNR para cada sinal
     double[] linhaCen3_E1 = extrairColunaBER(berCenario3);

        // Compara o Cenário 1, o Cenário 2 e o Cenário 3 na mesma janela
        Plot.graficoComparacao(
                "DEMO 3: CENÁRIO 3 - A Grande Comparação da Degradação do E1", 
                new String[]{
                        "Cenário 1 (Sinal Limpo Isolado)", 
                        "Cenário 2 (5 Emissores Sincronizados)", 
                        "Cenário 3 (5 Emissores Dessincronizados)"
                }, 
                linhaCen1_E1, 
                linhaCen2_E1, 
                linhaCen3_E1
        );
    }
//demo4
public static void main(String[] args) {
        
        int[][] codigodeespalhamento = Matriz_Hadamard.gerador_matriz_hadamard(6);
        int amostragem = 8; 

        int[] msg1 = geradorMensagem(10000); 
        int[] msg2 = geradorMensagem(10000);
        int[] msg3 = geradorMensagem(10000);
        int[] msg4 = geradorMensagem(10000);
        int[] msg5 = geradorMensagem(10000);

        Emissor e1 = new Emissor("E1", codigodeespalhamento[1], amostragem);
        Emissor e2 = new Emissor("E2", codigodeespalhamento[2], amostragem);
        Emissor e3 = new Emissor("E3", codigodeespalhamento[3], amostragem);
        Emissor e4 = new Emissor("E4", codigodeespalhamento[4], amostragem);
        Emissor e5 = new Emissor("E5", codigodeespalhamento[5], amostragem);
        
        double[] s1 = e1.generateCDMASignal(msg1);
        double[] s2 = e2.generateCDMASignal(msg2);
        double[] s3 = e3.generateCDMASignal(msg3);
        double[] s4 = e4.generateCDMASignal(msg4);
        double[] s5 = e5.generateCDMASignal(msg5);

        // cenario 1
        System.out.println("\n=== CENÁRIO 1: Emissor Único ===");
        double[][] berCenario1 = MainBER_Cen1(msg1, codigodeespalhamento[1], amostragem, s1);
        imprimirCrescimentoBER(berCenario1, " 1 - E1 Isolado");
        
        Plot.graficoComparacao(
            "DEMO 3: CENÁRIO 1 - Desempenho do E1 Isolado", 
            new String[]{"Cenário 1 (Sinal Limpo Isolado)"}, 
            extrairColunaBER(berCenario1)
        );

        // cenario 2
        System.out.println("\n=== CENÁRIO 2: Vários Emissores Sincronizados ===");
        double[][] berCenario2 = MainBER_Cen2(msg1, codigodeespalhamento[1], amostragem, s1, s2, s3, s4, s5);
        double[][] berCen2_E2 = MainBER_Cen2(msg2, codigodeespalhamento[2], amostragem, s1, s2, s3, s4, s5);
        double[][] berCen2_E3 = MainBER_Cen2(msg3, codigodeespalhamento[3], amostragem, s1, s2, s3, s4, s5);
        double[][] berCen2_E4 = MainBER_Cen2(msg4, codigodeespalhamento[4], amostragem, s1, s2, s3, s4, s5);
        double[][] berCen2_E5 = MainBER_Cen2(msg5, codigodeespalhamento[5], amostragem, s1, s2, s3, s4, s5);  
        
        imprimirCrescimentoBER(berCenario2, "CENÁRIO 2 - E1 com 5 Utilizadores Sync");
        imprimirCrescimentoBER(berCen2_E2, "CENÁRIO 2 - E2 com 5 Utilizadores Sync");
        imprimirCrescimentoBER(berCen2_E3, "CENÁRIO 2 - E3 com 5 Utilizadores Sync");
        imprimirCrescimentoBER(berCen2_E4, "CENÁRIO 2 - E4 com 5 Utilizadores Sync");
        imprimirCrescimentoBER(berCen2_E5, "CENÁRIO 2 - E5 com 5 Utilizadores Sync");
        
        double[] linhaCen1_E1 = extrairColunaBER(berCenario1);
        double[] linhaCen2_E1 = extrairColunaBER(berCenario2);

        Plot.graficoComparacao(
                "DEMO 3: CENÁRIO 2 - Comparação (Isolado vs Sincronizados)", 
                new String[]{"Cenário 1 (E1 Isolado)", "Cenário 2 (E1 com 5 Sync)"}, 
                linhaCen1_E1, 
                linhaCen2_E1
        );

        // cenario 3
        System.out.println("\n=== CENÁRIO 3: Emissores Dessincronizados ===");
        int tamanhoJanelaDemo3 = s1.length + 80; 
        double[] s1_atrasado = simularAtraso(s1, 3, tamanhoJanelaDemo3);   
        double[] s2_sematrasado = simularAtraso(s2, 0, tamanhoJanelaDemo3); 
        double[] s3_sematrasado = simularAtraso(s3, 0, tamanhoJanelaDemo3); 
        double[] s4_sematrasado = simularAtraso(s4, 0, tamanhoJanelaDemo3); 
        double[] s5_sematrasado = simularAtraso(s5, 0, tamanhoJanelaDemo3); 

        double[][] berCenario3 = MainBER_Cen3(msg1, codigodeespalhamento[1], amostragem, s1_atrasado, s2_sematrasado, s3_sematrasado, s4_sematrasado, s5_sematrasado);
        double[][] berCen3_E2 = MainBER_Cen3(msg2, codigodeespalhamento[2], amostragem, s1_atrasado, s2_sematrasado, s3_sematrasado, s4_sematrasado, s5_sematrasado);
        double[][] berCen3_E3 = MainBER_Cen3(msg3, codigodeespalhamento[3], amostragem, s1_atrasado, s2_sematrasado, s3_sematrasado, s4_sematrasado, s5_sematrasado);
        double[][] berCen3_E4 = MainBER_Cen3(msg4, codigodeespalhamento[4], amostragem, s1_atrasado, s2_sematrasado, s3_sematrasado, s4_sematrasado, s5_sematrasado);
        double[][] berCen3_E5 = MainBER_Cen3(msg5, codigodeespalhamento[5], amostragem, s1_atrasado, s2_sematrasado, s3_sematrasado, s4_sematrasado, s5_sematrasado);
        
        imprimirCrescimentoBER(berCenario3, "CENÁRIO 3 - E1 com 5 Utilizadores DESSINC");
        imprimirCrescimentoBER(berCen3_E2, "CENÁRIO 3 - E2 com 5 Utilizadores DESSINC");
        imprimirCrescimentoBER(berCen3_E3, "CENÁRIO 3 - E3 com 5 Utilizadores DESSINC");
        imprimirCrescimentoBER(berCen3_E4, "CENÁRIO 3 - E4 com 5 Utilizadores DESSINC");
        imprimirCrescimentoBER(berCen3_E5, "CENÁRIO 3 - E5 com 5 Utilizadores DESSINC");
        
        double[] linhaCen3_E1 = extrairColunaBER(berCenario3);

        Plot.graficoComparacao(
                "DEMO 3: CENÁRIO 3 - Comparação da Degradação da Desincronização do E1", 
                new String[]{
                        "Cenário 1 (Sinal Limpo Isolado)", 
                        "Cenário 2 (5 Emissores Sincronizados)", 
                        "Cenário 3 (5 Emissores Dessincronizados)"
                }, 
                linhaCen1_E1, 
                linhaCen2_E1, 
                linhaCen3_E1
        );

       //cenario da demo 4
        System.out.println("\n=== CENÁRIO 4: Emissores Dessincronizados Mas Recetor c/ Sincronização ===");
        
        // gerar os sinais com o preâmbulo
        double[] s1_pre = e1.generateCDMASignalWithPreamble(msg1);
        double[] s2_pre = e2.generateCDMASignalWithPreamble(msg2);
        double[] s3_pre = e3.generateCDMASignalWithPreamble(msg3);
        double[] s4_pre = e4.generateCDMASignalWithPreamble(msg4);
        double[] s5_pre = e5.generateCDMASignalWithPreamble(msg5);

        // atrasar 
        int tamanhoJanelaDemo4 = s1_pre.length + 80; // Garantir que a janela é grande o suficiente para conter o sinal completo + atraso
        double[] s1_pre_atrasado = simularAtraso(s1_pre, 4, tamanhoJanelaDemo4);   
        double[] s2_pre_sematrasado = simularAtraso(s2_pre, 0, tamanhoJanelaDemo4); 
        double[] s3_pre_sematrasado = simularAtraso(s3_pre, 0, tamanhoJanelaDemo4); 
        double[] s4_pre_sematrasado = simularAtraso(s4_pre, 0, tamanhoJanelaDemo4); 
        double[] s5_pre_sematrasado = simularAtraso(s5_pre, 0, tamanhoJanelaDemo4); 

        
        double[][] berCenario4 = MainBER_Cen4(msg1, codigodeespalhamento[1], amostragem, s1_pre_atrasado, s2_pre_sematrasado, s3_pre_sematrasado, s4_pre_sematrasado, s5_pre_sematrasado);
        imprimirCrescimentoBER(berCenario4, "CENÁRIO 4 - E1 (Recetor Com Sincronização)");
        double[] linhaCen4_E1 = extrairColunaBER(berCenario4);

       //aqui eu crio um array de 4 posições onde cada é um cenário
       Plot.graficoComparacao(
                "DEMO 4: O Poder da Sincronização", 
                new String[]{
                        "Cenário 1 (Sinal Limpo Isolado)", 
                        "Cenário 2 (5 Emissores Sincronizados)", 
                        "Cenário 3 (5 Emissores Dessincronizados)", 
                        "Cenário 4 (Salvo pela Sincronização)"
                }, 
                linhaCen1_E1, 
                linhaCen2_E1, 
                linhaCen3_E1, 
                linhaCen4_E1  
                
        );
        
    }
}