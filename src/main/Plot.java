package main;

import java.awt.Color;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLine3DRenderer;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

public class Plot {
    static void plot (XYSeries ... datasets ){
        XYSeriesCollection dataset = new XYSeriesCollection();
        for(XYSeries D: datasets) {
            dataset.addSeries( D );
        }

        NumberAxis xAxis = new NumberAxis("X");
        xAxis.setAutoRange(true);
        NumberAxis yAxis = new NumberAxis("Y");
        yAxis.setAutoRange(true);

        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        renderer.setBaseShapesVisible(false);
        for(int i=0;i<datasets.length;i++) {
            if (i==0) {
                renderer.setSeriesPaint(i, Color.RED);
            }
            else if (i==1) {
                renderer.setSeriesPaint(i, Color.GREEN);
            }
            else if (i==2) {
                renderer.setSeriesPaint(i, Color.BLUE);
            }
            else if (i==3) {
                renderer.setSeriesPaint(i, Color.BLACK);
            }
            else if (i<6){
                renderer.setSeriesPaint(i, new Color(i*50,255,0));
            }
            else if (i<12){
                renderer.setSeriesPaint(i, new Color(255,0,i*50));
            }
            else {
                renderer.setSeriesPaint(i, new Color(255,0,255));
            }

        }

        XYPlot plot = new XYPlot(dataset, xAxis, yAxis, renderer);
        JFreeChart chart = new JFreeChart("", plot);
        JPanel panel = new ChartPanel(chart);
        JFrame f = new JFrame();
        f.add(panel);
        f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        f.pack();
        f.setTitle("Plots");
        f.setVisible(true);
        f.setLocationRelativeTo(null);
    }
}