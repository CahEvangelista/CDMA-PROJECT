package cdma;

public class Emissor {
    String name;
    int[] spreadingCode;
    int samplingFrequency;

    //samplingfrequencia é a amostragem e o spreadingcode é o codigo da matriz de hadmard
    public Emissor(String name, int[] spreadingCode, int samplingFrequency) {
        this.name = name;
        this.spreadingCode = spreadingCode;
        this.samplingFrequency = samplingFrequency;
    }
    //primeiro multiplica o codigo pelo sinal
    private double[] spreadSignal(int[] bitSequence) {
        //defenir o tamanho da menssagem de acordo com o tamanho do codigo de espalhamento
        double[] message = new double[bitSequence.length * this.spreadingCode.length]; 
        int cycle = 0;
        for(int bit : bitSequence) {
            for(int j = 0; j < this.spreadingCode.length; j++) {
                // Multiplica o bit da mensagem pelo bit do código de espalhamento correspondente
                message[j + cycle] = bit * this.spreadingCode[j];
            }
            cycle += this.spreadingCode.length;// Incrementa o ciclo para a próxima sequência de espalhamento
        }
        return message;
    }
    // depois estica o sinal de acordo com a amostragem
    private double[] sampleSignal(double[] bitSequence) {
        //defenir o tamanho da menssagem de acordo com a amostragem
        double[] message = new double[bitSequence.length * this.samplingFrequency]; 
        int cycle = 0;
        for(int i = 0; i < bitSequence.length; i++) {
            for(int j = 0; j < this.samplingFrequency; j++) {
                message[j + cycle] = bitSequence[i];
            }
            cycle += this.samplingFrequency;
        }
        return message;
    }
    //função que gera o sinal cdma, primeiro espalha o sinal e depois amostramos
    public double[] generateCDMASignal(int[] bitSequence) {
        double[] cdma = this.spreadSignal(bitSequence);
        return this.sampleSignal(cdma);
    }

    //gerar preambulo
    public double[] generateCDMASignalWithPreamble(int[] bitSequence) {
        int[] preambulo = {1, -1, 1, -1, 1, -1, 1, 1}; 
        
        // um array gigante que leva o preâmbulo + a mensagem
        int[] fullMessage = new int[preambulo.length + bitSequence.length];

        // Cola o preâmbulo nas primeiras 8 posições
        //Array_Origem, Posição_Origem, Array_Destino, Posição_Destino, Quantidade_a_Copiar
        System.arraycopy(preambulo, 0, fullMessage, 0, preambulo.length);
        
        // Cola a mensagem a seguir ao preâmbulo
        System.arraycopy(bitSequence, 0, fullMessage, preambulo.length, bitSequence.length);

        //gerar messagem completa
        return generateCDMASignal(fullMessage);
    }
}