package LOGICA;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Recomienda según USUARIOS SIMILARES (correlación de Pearson + k vecinos más cercanos)
public class FiltradoColaborativo implements Recomendador {
	private final int k;
	private Map<Integer, Map<Integer, Double>> matriz = new HashMap<>();
	private Map<Integer, Double> medias = new HashMap<>();

	public FiltradoColaborativo(int k) {
		this.k = k;
	}

	public String nombre() {
		return "Colaborativo (usuarios similares)";
	}

	public void entrenar(List<Modelo.Calificacion> train) {
		matriz = Repositorio.aMatriz(train);
		medias = new HashMap<>();
		for (Map.Entry<Integer, Map<Integer, Double>> e : matriz.entrySet()) {
			double s = 0;
			for (double r : e.getValue().values()) s += r;
			medias.put(e.getKey(), s / e.getValue().size());
		}
	}

	// Similitud entre dos usuarios usando las películas que ambos calificaron
	public double similitud(int a, int b) {
		Map<Integer, Double> ra = matriz.get(a), rb = matriz.get(b);
		if (ra == null || rb == null) return 0;
		double ma = medias.get(a), mb = medias.get(b);
		double num = 0, da = 0, db = 0;
		int n = 0;
		for (Map.Entry<Integer, Double> e : ra.entrySet()) {
			Double y = rb.get(e.getKey());
			if (y == null) continue;
			double dx = e.getValue() - ma, dy = y - mb;
			num += dx * dy;
			da += dx * dx;
			db += dy * dy;
			n++;
		}
		if (n < 3 || da == 0 || db == 0) return 0;
		return num / Math.sqrt(da * db);
	}

	public Map<Integer, Double> puntuar(int idUsuario, List<Integer> candidatos) {
		Map<Integer, Double> res = new HashMap<>();
		double mediaU = medias.getOrDefault(idUsuario, 3.0);

		// 1) buscar los k usuarios más parecidos
		List<double[]> vecinos = new ArrayList<>(); // {idUsuario, similitud}
		for (int v : matriz.keySet()) {
			if (v == idUsuario) continue;
			double s = similitud(idUsuario, v);
			if (s > 0) vecinos.add(new double[] { v, s });
		}
		vecinos.sort((x, y) -> Double.compare(y[1], x[1]));
		if (vecinos.size() > k) vecinos = new ArrayList<>(vecinos.subList(0, k));

		// 2) predecir el puntaje de cada película candidata
		for (int idP : candidatos) {
			double num = 0, den = 0;
			for (double[] v : vecinos) {
				int idV = (int) v[0];
				Double r = matriz.get(idV).get(idP);
				if (r == null) continue;
				num += v[1] * (r - medias.get(idV));
				den += Math.abs(v[1]);
			}
			double pred = den == 0 ? mediaU : mediaU + num / den;
			res.put(idP, Math.max(1.0, Math.min(5.0, pred)));
		}
		return res;
	}
}
