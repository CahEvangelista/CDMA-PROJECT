package cdma;

public class Matriz_Hadamard {
	//gera a primeira matriz de hadamard
	public static int[][] gerador_matriz_hadamard(int indice_ordem){
		int[][] matriz = new int[1][1];
		matriz[0][0]=1;
		int ih=1;
		//vai gerando as matrizes seguintes e depois complementando o quarto bloco
    	while(ih<=indice_ordem) {
    		matriz = matriz_seguinte(ih,matriz);
    		matriz = matriz_complementar(ih,matriz);
    		ih++;
    	}
    	return matriz;
    }
	
	/*
	 * Inverter o 4 bloco de uma matriz quadrada
	 * 
	 * Ex:
	 * H1 = 	[1  1	->	[1  1
     *			 1  1]		 1 -1]
	 * 
	 */
    private static int[][] matriz_complementar(int io,int[][] matriz) {
    	for(int linha = io;linha<matriz.length;linha++) {
    		for(int coluna = io;coluna<matriz[linha].length;coluna++) {
				//inverto o valor do ultimo bloco da matriz
    			matriz[linha][coluna] =-matriz[linha][coluna];
    		}
    	}
    	return matriz;
	}
    /*
	 * Cria a matriz quadrada da ordem de hadamard fornecida
	 * O indice de hadamard começa em 0
	 * 
	 * H(0) = [1];
	 * 
	 * H(1) = [1   1
	 * 	       1  -1]
	 * Ex: matriz_seguinte(matriz,2)
	 * H1 = 	[1  1	->	[1  1 	1	1
	 * 			1  1]		 1  1	1	1
	 * 						 1	1	1	1
     *			 			 1  1	1	-1]
	 * 
	 */
    private static int[][] matriz_seguinte(int io,int[][] matriz){
    	int tamanho_matriz = (int)Math.pow(2, io);//defenir o tamanho para 2 elevado a io
    	int linha = tamanho_matriz;
    	int coluna = tamanho_matriz;
    	int[][] nova_matriz = new int[linha][coluna];
    	int ciclo=0;
    	int auxl = 0;
    	int auxc = 0;
    	while(ciclo<=3) {
			for(linha = 0;linha<matriz.length;linha++) {
	    		for(coluna = 0;coluna<matriz.length;coluna++) {
	        		nova_matriz[linha+auxl][coluna+auxc]= matriz[linha][coluna];
	        	}
	    	}
			ciclo++;
			switch(ciclo) {
				case 1:
					auxl=(int)Math.pow(2, io-1);
					break;
				case 2:
					auxl=0;
					auxc=(int)Math.pow(2, io-1);		
							break;
				case 3:
					auxl=(int)Math.pow(2, io-1);
					auxc=(int)Math.pow(2, io-1);
					break;
				default:
					break;
			}
    	}
    	return nova_matriz;
    }
    
    public static void print_matriz(int[][] matriz) {
    	String mensagem="";
    	for(int linha=0;linha<matriz.length;linha++) {
    		mensagem+="|";
    		for(int coluna=0;coluna<matriz[linha].length;coluna++) {
    			mensagem+=" " + matriz[linha][coluna]+" ";
    		}
    		mensagem+="|\n";
    	}
    	System.out.println("Matriz de Hadamard:\n"+mensagem);
    }
}
