package LOGICA;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// SISTEMA ACTUAL de StreamFlix: ranking general por popularidad (igual para todos)
public class RecomendadorPopularidad implements Recomendador {
	private Map<Integer, double[]> stats = new HashMap<>(); // {vistas, suma de puntajes}

	public String nombre() {
		return "Actual (popularidad)";
	}

	public void entrenar(List<Modelo.Calificacion> train) {
		stats = new HashMap<>();
		for (Modelo.Calificacion c : train) {
			double[] s = stats.computeIfAbsent(c.idPelicula, k -> new double[2]);
			s[0]++;
			s[1] += c.puntaje;
		}
	}

	public Map<Integer, Double> puntuar(int idUsuario, List<Integer> candidatos) {
		Map<Integer, Double> res = new HashMap<>();
		for (int idP : candidatos) {
			double[] s = stats.get(idP);
			res.put(idP, s == null ? 0.0 : s[0] + (s[1] / s[0]) / 10.0);
		}
		return res;
	}
}
