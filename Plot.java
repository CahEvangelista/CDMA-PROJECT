package cdma;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.LogarithmicAxis; 
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;

import javax.swing.JFrame;
import java.awt.Color;

public class Plot {

    public static void grafico(double[] s, String m) {

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        boolean isGraficoBER = m.toUpperCase().contains("BER");

        if (isGraficoBER) {
            int snr = -30;
            for (int i = 0; i < s.length; i++) {
                dataset.addValue(s[i], "BER", snr + " dB");
                snr += 5;
            }
        } else {
            for (int i = 0; i < s.length; i++) {
                dataset.addValue(s[i], "Dados", String.valueOf(i));
            }
        }

        String eixoX = isGraficoBER ? "SNR (Relação Sinal/Ruído)" : "Índice (Tempo)";
        String eixoY = isGraficoBER ? "BER" : "Amplitude";

        JFreeChart grafico = ChartFactory.createLineChart(
                "Mensagem cdma " + m,
                eixoX,
                eixoY,
                dataset
        );

        CategoryPlot plot = grafico.getCategoryPlot();
        
        // Mantém a visualização azul estável para as linhas não se perderem na escala Log
        plot.setBackgroundPaint(new Color(230, 240, 255));
        plot.setDomainGridlinePaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.WHITE);

        if (isGraficoBER) {
            LogarithmicAxis logAxis = new LogarithmicAxis("BER (Taxa de Erro)");
            logAxis.setStrictValuesFlag(false);
            logAxis.setExpTickLabelsFlag(true); 
            
            //limites maximo e minimo do grafico
            logAxis.setRange(1e-9, 1.0); 
            
            plot.setRangeAxis(logAxis);
        }

        JFrame frame = new JFrame();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new ChartPanel(grafico));
        frame.pack();
        frame.setVisible(true);
    }
    
    public static void grafico_canal(double[] ... s) {
        DefaultCategoryDataset[] dataset = new DefaultCategoryDataset[s.length];
        for(int se = 0;se<s.length;se++) {
            for (int i = 0; i < s[se].length; i++) {
                dataset[se] = new DefaultCategoryDataset();
                dataset[se].addValue(s[se][i], "Dados", String.valueOf(i));
            }
        }
        JFreeChart[] grafico = new JFreeChart[s.length];
        for(int se = 0;se<s.length;se++) {
            grafico[se] = ChartFactory.createLineChart(
                    "Mensagem cdma ",
                    "Índice",
                    "Valor",
                    dataset[se]
            );
        }

        JFrame frame = new JFrame();
        for(JFreeChart jfc : grafico) {
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new ChartPanel(jfc));
            frame.pack();
            frame.setVisible(true);
        }
    }

    public static void grafico(int[] s, String m) {
         DefaultCategoryDataset dataset = new DefaultCategoryDataset();

            for (int i = 0; i < s.length; i++) {
                dataset.addValue(s[i], "Dados", String.valueOf(i));
            }

            JFreeChart grafico = ChartFactory.createLineChart(
                    "Mensagem cdma " + m,
                    "Índice",
                    "Valor",
                    dataset
            );

            JFrame frame = new JFrame();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new ChartPanel(grafico));
            frame.pack();
            frame.setVisible(true);
    }

    public static void graficoComparacao(String titulo, String[] nomeCenario, double[]... eixoY) {
//pega no eixoy que corresponde aos cenarios
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        int snr = -30;
        //o i vai percorrer o numero de categorias do eixo x os valores de snr
        for (int i = 0; i < eixoY[0].length; i++) {
            String nivelRuido = snr + " dB";
            //escolhe o cenário em s - neste caso sao 4
            for (int s = 0; s < eixoY.length; s++) {
               //pega no valor do ber linear,
               //diz a qual cenario pertence
               //e diz lhe qual é o niel de ruido
               
                dataset.addValue(eixoY[s][i], nomeCenario[s], nivelRuido);
            }
            snr += 5;
        }

        JFreeChart grafico = ChartFactory.createLineChart(
                titulo,
                "SNR (Relação Sinal/Ruído)",
                "BER",
                dataset
        );

        CategoryPlot plot = grafico.getCategoryPlot();
        
        plot.setBackgroundPaint(new Color(230, 240, 255));
        plot.setDomainGridlinePaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.WHITE);
        //com o logaritcaxis é uma biblioteca que tem a função de tornar o linear em logaritmo
        //é importante par ao visual, mas continuo a ter o resultado linear no terminal
        //para ter uma boa observação e perceber tbm os valores
        LogarithmicAxis logAxis = new LogarithmicAxis("BER (Taxa de Erro)");
        logAxis.setStrictValuesFlag(false);
        logAxis.setExpTickLabelsFlag(true); 
        
        //minimo e maximo
        logAxis.setRange(1e-9, 1.0); 
        
        plot.setRangeAxis(logAxis);

        LineAndShapeRenderer renderer = new LineAndShapeRenderer();
        renderer.setDefaultShapesVisible(true); 
        renderer.setDefaultShapesFilled(true);  
        plot.setRenderer(renderer);

        JFrame frame = new JFrame();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new ChartPanel(grafico));
        frame.pack();
        frame.setVisible(true);
    }
}