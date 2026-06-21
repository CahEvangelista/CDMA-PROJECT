package cdma;

import java.util.Arrays;

public class Recetor {
    
    public Recetor() {}
    
    //da o codigo do tamanho do sinal
    private int[] resizeCode(int tamanhoSinal, int[] spreadingCode, int samplingFrequency) {
        int[] resizedCode = new int[tamanhoSinal]; // Cria um array com o tamanho do codigo esticado
        int i = 0; 
        // Preenche o array com o código de espalhamento esticado
        while(i < tamanhoSinal) {
            for(int bitCodigo : spreadingCode) { 
                for(int k = 0; k < samplingFrequency; k++) { 
                    if(i < tamanhoSinal) { 
                        resizedCode[i] = bitCodigo; 
                        i++;
                    }
                }
            }
        }
        return resizedCode;
    }
    
    //multiplica o sinal pelo codigo esplahdo pra conseguir recuperar o sinal original de cada emissor
    
    private double[] multSignal(double[] signal, int[] spreadingCode, int samplingFrequency) {
        double[] multipliedSignal = new double[signal.length]; 
        
        // Cobtem o codigo de esplamento esticado
        int[] codigo = resizeCode(signal.length, spreadingCode, samplingFrequency);
        
        // Multiplica o sinal do canal pelo codigo esticado
        for(int i = 0; i < signal.length; i++) {
            multipliedSignal[i] = signal[i] * codigo[i];
        }
        return multipliedSignal;
    }
    
   //decisao final
    public int[] finalSignal(double[] composedCDMA, int[] spreadingCode, int samplingFrequency) {
        
        //pega no sinal multiplicado
        double[] signal = multSignal(composedCDMA, spreadingCode, samplingFrequency);
        
        //  calcula quantas amostras no array formam apenas UM bit da mensagem original
        int amostrasPorBit = spreadingCode.length * samplingFrequency; 
        
        //  descobre quantos bits a mensagem final vai ter
        int totalDeBits = signal.length / amostrasPorBit;
        int[] decodedMessage = new int[totalDeBits]; // Array que vai guardar o sinal final
        
        // percorre o sinal 
        for(int i = 0; i < totalDeBits; i++) {
            double sum = 0.0; 
            
            // esta soma é onde vai ficar o valor de um bit
            for(int j = 0; j < amostrasPorBit; j++) {
                sum += signal[i * amostrasPorBit + j]; //integração
            }
            
            
            if(sum >= 0) {
                decodedMessage[i] = 1;
            } else {
                decodedMessage[i] = -1; 
            }
        }
        
        return decodedMessage; // Retorna a mensagem decodificada
    }

  //demo4 sincronização com o preambulo

    public int[] finalSignalWithSync(double[] composedCDMA, int[] spreadingCode, int samplingFrequency) {
        
        int[] preambuloBits = {1, -1, 1, -1, 1, -1, 1, 1}; 
        int amostrasPorBit = spreadingCode.length * samplingFrequency; 
        int tamanhoPreambulo = preambuloBits.length * amostrasPorBit; 

        // esticar o codigo de espalhamento para o tamanho do preambulo
        int[] codigoEsticado = resizeCode(tamanhoPreambulo, spreadingCode, samplingFrequency);
        double[] preambuloEspalhadoAmostrado = new double[tamanhoPreambulo];
        
        //espalhar o preambulo
        int idx = 0;
        for (int bit : preambuloBits) {
            for (int k = 0; k < amostrasPorBit; k++) {
                preambuloEspalhadoAmostrado[idx] = codigoEsticado[idx] * bit;
                idx++;
            }
        }
int posicaoDeInicio = -1;
        double maiorSemelhanca = 0.0;
        //este limite de aceitação vinha para tentar ajudar nas partes + ruidosas.
        double limiteDeAceitacao = tamanhoPreambulo * 0.7; 

         //limite do tamanho de busca para n ficar a ir até ao final sem necessidade
        int limiteDeBusca = 500; 

        //para cada posição até ao limte de busca e o o tamnho do array com o preambulo tem de ser menor ou igual ao que passou no canal
        for (int i = 0; i <= limiteDeBusca && (i + tamanhoPreambulo) <= composedCDMA.length; i++) {
            
            double semelhanca = 0.0;
            
            // temos um j que percorre o preambulo espalhado e guarda a semalhança
            //que é a posição do sdinal do canal * o suposto preambulo na mesma posição
            for (int j = 0; j < tamanhoPreambulo; j++) {
                semelhanca += composedCDMA[i + j] * preambuloEspalhadoAmostrado[j];
            }

            // se essa soma for mairo que o limite de aceitação
            //este limite de aceitação tem de ser maior pelo facto de ao multiplicar
            //o preambul real com o "preambulo" do canal se este for igual, a soma vai dar o tamanho do preambulo real
            if (semelhanca > limiteDeAceitacao && semelhanca > maiorSemelhanca) {
                maiorSemelhanca = semelhanca;
                posicaoDeInicio = i + tamanhoPreambulo; //e guarda a posição do inicio do sinal
            }
        }

        // caso nao encontre nada o array fica vazio como se nao houvesse sinal
        if (posicaoDeInicio == -1) {
            return new int[0]; 
        }

        //Array_Origem, Posição_Origem, Quantidade_a_Copiar
        double[] sinalAlinhado = Arrays.copyOfRange(composedCDMA, posicaoDeInicio, composedCDMA.length);
        
        // depois de alinhar o sinal, ele é enviado normal
        return finalSignal(sinalAlinhado, spreadingCode, samplingFrequency);
    }
}