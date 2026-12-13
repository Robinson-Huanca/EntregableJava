package LOGICA;

import java.util.Locale;
import java.util.Random;

import weka.classifiers.Classifier;
import weka.classifiers.Evaluation;
import weka.classifiers.bayes.NaiveBayes;
import weka.classifiers.rules.ZeroR;
import weka.classifiers.trees.J48;
import weka.classifiers.trees.RandomForest;
import weka.core.Instances;

// Validación cruzada (10-fold cross-validation) de los modelos de clasificación
public class ValidacionModelos {

	public static String comparar(Instances data) throws Exception {
		Classifier[] modelos = { new ZeroR(), new J48(), new RandomForest(), new NaiveBayes() };
		String[] nombres = { "ZeroR (linea base)", "J48 (arbol decision)", "RandomForest", "NaiveBayes" };
		StringBuilder sb = new StringBuilder();
		sb.append(String.format("%-22s %10s %10s %8s %8s %8s %8s%n",
				"Modelo", "Exactitud", "Precision", "Recall", "F1", "AUC", "ms"));
		for (int i = 0; i < modelos.length; i++) {
			long t0 = System.currentTimeMillis();
			Evaluation ev = new Evaluation(data);
			ev.crossValidateModel(modelos[i], data, 10, new Random(1)); // clase positiva "si" = indice 0
			long ms = System.currentTimeMillis() - t0;
			sb.append(String.format(Locale.US, "%-22s %9.2f%% %10.3f %8.3f %8.3f %8.3f %8d%n", nombres[i],
					ev.pctCorrect(), ev.precision(0), ev.recall(0), ev.fMeasure(0), ev.areaUnderROC(0), ms));
		}
		return sb.toString();
	}

	public static String matrizConfusionJ48(Instances data) throws Exception {
		J48 j48 = new J48();
		j48.setMinNumObj(5);
		Evaluation ev = new Evaluation(data);
		ev.crossValidateModel(j48, data, 10, new Random(1));
		return ev.toMatrixString("Matriz de confusion J48 (10-fold)");
	}
}
