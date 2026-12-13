package LOGICA;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import weka.classifiers.trees.J48;
import weka.core.Instance;
import weka.core.Instances;

// Árbol de decisión J48: predice si a un usuario "le gustará" una película
// según sus características (edad, sexo, plan, género favorito) y las de la película.
public class RecomendadorArbol implements Recomendador {
	private final Repositorio repo;
	private J48 modelo;
	private Instances estructura;

	public RecomendadorArbol(Repositorio repo) {
		this.repo = repo;
	}

	public String nombre() {
		return "Arbol de decision J48";
	}

	public void entrenar(List<Modelo.Calificacion> train) throws Exception {
		estructura = DataSetUtil.desdeCalificaciones(repo, train);
		modelo = new J48();
		modelo.setMinNumObj(5); // hojas con al menos 5 casos (árbol más legible)
		modelo.buildClassifier(estructura);
	}

	public Map<Integer, Double> puntuar(int idUsuario, List<Integer> candidatos) throws Exception {
		Map<Integer, Double> res = new HashMap<>();
		Modelo.Usuario u = repo.usuarios.get(idUsuario);
		for (int idP : candidatos) {
			Instance fila = DataSetUtil.crearFila(estructura, repo, u, repo.peliculas.get(idP), null);
			double[] dist = modelo.distributionForInstance(fila);
			res.put(idP, dist[0]); // probabilidad de la clase "si" (índice 0)
		}
		return res;
	}

	public J48 getModelo() {
		return modelo;
	}
}
