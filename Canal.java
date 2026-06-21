package cdma;

import java.util.Random;

public class Canal {
    int noiseLevelDB; // Na fórmula, isto atua como SNR (Signal-to-Noise Ratio)
    double[] atenuation;
    
    public Canal(int noiseLevelDB) {
        this.noiseLevelDB = noiseLevelDB;
    }
    
    public void set_noiseLevelDB(int noiseLevelDB) {
        this.noiseLevelDB = noiseLevelDB;
    }
    
    private int maxLengthSignal(double[][] signals) {
        int max = 0;
        for(double[] signal : signals) {
            if(max < signal.length) {
                max = signal.length;
            }
        }
        return max;
     }

    // Faz uma cópia da onda para não destruir o original
    private double[][] copySignals(double[][] signals) {
        double[][] copy = new double[signals.length][];
        for (int i = 0; i < signals.length; i++) {
            copy[i] = signals[i].clone(); 
        }
        return copy;
    }
    //sinal é multiplicado pela atenuação
    private double[][] atenuateSignal(double[] atenuation, double[][] signals) {
        for(int i=0; i < signals.length; i++) {//i é o numero de emissores
            for(int j=0; j < signals[i].length; j++) { //j é o numero de amostras do sinal
                signals[i][j] *= atenuation[i];
            }
        }
        return signals;
    }
    
    //verificar como funciona o ruido  neste caso que está mais simples para ver se faz o suposto
   // Adiciona Ruído AWGN de forma simplificada e direta
    private double[] addAWGNSignal(double[] signal) {
        Random randomGenerator = new Random();
        
        // Calcula a potência do ruído diretamente a partir do SNR em dB
        // Usa-se -noiseLevelDB porque quanto maior o SNR, menor o ruído.
        double noisePower = Math.pow(10, -this.noiseLevelDB / 10.0);
        //verificR O noiselevel nagaivo
        
        // O desvio padrão é a raiz quadrada da potência
        double noiseDeviation = Math.sqrt(noisePower);
        
        // Aplica o ruído a cada amostra
        for (int i = 0; i < signal.length; i++) {
            signal[i] += noiseDeviation * randomGenerator.nextGaussian();
        }
        
        return signal;
    }

    //compor o sinal cdma, somando os sinais de cada emissor
    public double[] composedCDMASignal(double[][] signals) {
        double[] cdmaSignalComposed = new double[maxLengthSignal(signals)];
        for(double[] signal : signals) {
            for(int i = 0; i < signal.length; i++) {
                cdmaSignalComposed[i] += signal[i];
            }
        }
        return cdmaSignalComposed;
    }
    //função que recebe os sinais dos emissores, aplica a atenuação e o ruído, e depois compõe o sinal final do canal
   // Função que recebe os sinais, atenua, soma e aplica o ruído final
    public double[] getChannelOutputSignal(double[] at, double[] ... signals) {
        
        double[][] copiedSignals = copySignals(signals);
        copiedSignals = this.atenuateSignal(at, copiedSignals);
        double[] sinalComposto = this.composedCDMASignal(copiedSignals);
       
        return this.addAWGNSignal(sinalComposto);
    }
}