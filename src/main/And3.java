package main;

import org.deeplearning4j.nn.conf.MultiLayerConfiguration;
import org.deeplearning4j.nn.conf.NeuralNetConfiguration;
import org.deeplearning4j.nn.conf.layers.DenseLayer;
import org.deeplearning4j.nn.conf.layers.OutputLayer;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.nn.weights.WeightInit;
import org.nd4j.evaluation.classification.Evaluation;
import org.nd4j.linalg.activations.Activation;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.dataset.DataSet;
import org.nd4j.linalg.dataset.ViewIterator;
import org.nd4j.linalg.factory.Nd4j;
import org.nd4j.linalg.learning.config.Nesterovs;
import org.nd4j.linalg.lossfunctions.LossFunctions.LossFunction;

public class And3 {

    public void run() {
        int seed = 123;
        double learningRate = 0.1;
        int nIn = 3;
        int nOut = 2;
        int hiddenNeurons = 4;
        int nEpochs = 500;
        int batchSize = 1;

        double[][] features = {
                {0, 0, 0},
                {0, 0, 1},
                {0, 1, 0},
                {0, 1, 1},
                {1, 0, 0},
                {1, 0, 1},
                {1, 1, 0},
                {1, 1, 1}
        };

        // [1, 0] = true, [0, 1] = false
        double[][] labels = {
                {0, 1},
                {0, 1},
                {0, 1},
                {0, 1},
                {0, 1},
                {0, 1},
                {0, 1},
                {1, 0}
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
        }

        Evaluation eval = model.evaluate(new ViewIterator(ds, batchSize));

        System.out.println("\n=== Модель x and y and z ===");
        System.out.println(eval.stats());

        System.out.println("Результати для всіх значень:");
        System.out.println(model.output(ds.getFeatures()));

        double[][] test = {
                {1, 1, 1}
        };

        INDArray output = model.output(Nd4j.create(test));
        int result = output.argMax(1).getInt(0);

        System.out.println("x and y and z для 1 1 1:");
        System.out.println(output);
        System.out.println("Клас: " + result);
    }
}