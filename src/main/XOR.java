package main;

import org.deeplearning4j.nn.conf.MultiLayerConfiguration;
import org.deeplearning4j.nn.conf.NeuralNetConfiguration;
import org.deeplearning4j.nn.conf.layers.DenseLayer;
import org.deeplearning4j.nn.conf.layers.OutputLayer;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.nn.weights.WeightInit;
import org.jfree.data.xy.XYSeries;
import org.nd4j.evaluation.classification.Evaluation;
import org.nd4j.linalg.activations.Activation;
import org.nd4j.linalg.dataset.DataSet;
import org.nd4j.linalg.dataset.ViewIterator;
import org.nd4j.linalg.factory.Nd4j;
import org.nd4j.linalg.learning.config.Nesterovs;
import org.nd4j.linalg.lossfunctions.LossFunctions.LossFunction;

public class XOR {

    XYSeries seriesAccuracy = new XYSeries("Accuracy");
    XYSeries seriesScore = new XYSeries("Score");
    XYSeries seriesPrecision = new XYSeries("Precision");

    void XOR() {
        int seed = 123;
        int hiddenNeurons = 4;
        double learningRate = 0.1;
        int nIn = 2;
        int nOut = 2;
        int nEpochs = 500;
        int batchSize = 1;

        double[][] features = new double[][]{
                {0, 0},
                {0, 1},
                {1, 0},
                {1, 1}
        };

        double[][] labels = new double[][]{
                {0, 1},
                {1, 0},
                {1, 0},
                {0, 1}
        };

        DataSet ds = new DataSet(Nd4j.create(features), Nd4j.create(labels));

        MultiLayerConfiguration conf = new NeuralNetConfiguration.Builder()
                .seed(seed)
                .updater(new Nesterovs(learningRate, 0.95))
                .weightInit(WeightInit.XAVIER)
                .list()
                .layer(0, new DenseLayer.Builder()
                        .nIn(nIn)
                        .nOut(hiddenNeurons)
                        .activation(Activation.SIGMOID)
                        .build())
                .layer(1, new OutputLayer.Builder(LossFunction.NEGATIVELOGLIKELIHOOD)
                        .activation(Activation.SOFTMAX)
                        .nOut(nOut)
                        .build())
                .build();

        MultiLayerNetwork model = new MultiLayerNetwork(conf);
        model.init();

        for (int i = 0; i < nEpochs; i++) {
            model.fit(ds);

            Evaluation eval2 = new Evaluation();
            eval2.eval(ds.getLabels(), model.output(ds.getFeatures()));

            System.out.println(i + "  " + eval2.accuracy() + "  " + eval2.precision() + "  " + model.score());

            seriesAccuracy.add(i, eval2.accuracy());
            seriesPrecision.add(i, eval2.precision());
            seriesScore.add(i, model.score());
        }

        Evaluation eval = model.evaluate(new ViewIterator(ds, batchSize));
        System.out.println(eval.stats());
        System.out.println(model.output(ds.getFeatures()));
        double[][] test = new double[][]{
                {1, 0}
        };

        System.out.println("true xor false:");
        System.out.println(model.output(Nd4j.create(test)));

        Plot.plot(seriesScore, seriesAccuracy, seriesPrecision);
    }
}