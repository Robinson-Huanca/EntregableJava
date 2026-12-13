package LOGICA;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

// Validación cruzada (k-fold) de los sistemas de recomendación.
// En cada fold se ocultan ~1/k de las calificaciones (test), se entrena con el resto,
// se recomiendan las top-N películas no vistas y se mide qué tan bien le fue al usuario
// en las recomendadas que SÍ aparecen en el test.
public class EvaluacionRecomendador {

	public static class Resultado {
		public String nombre;
		public int hits, relevantes;
		public double sumNota, sumPct;
		public long ms;

		public double precision() { return hits == 0 ? 0 : 100.0 * relevantes / hits; }
		public double nota() { return hits == 0 ? 0 : sumNota / hits; }
		public double pctVisto() { return hits == 0 ? 0 : 100.0 * sumPct / hits; }
	}

	public static List<Resultado> validar(Repositorio repo, List<Recomendador> sistemas,
			int k, int topN, long semilla) throws Exception {
		List<Modelo.Calificacion> todas = new ArrayList<>(repo.calificaciones);
		Collections.shuffle(todas, new Random(semilla));

		List<Resultado> res = new ArrayList<>();
		for (Recomendador s : sistemas) {
			Resultado r = new Resultado();
			r.nombre = s.nombre();
			res.add(r);
		}

		for (int f = 0; f < k; f++) {
			List<Modelo.Calificacion> train = new ArrayList<>(), test = new ArrayList<>();
			for (int i = 0; i < todas.size(); i++) {
				if (i % k == f) test.add(todas.get(i));
				else train.add(todas.get(i));
			}
			Map<Integer, Set<Integer>> vistos = new HashMap<>();
			for (Modelo.Calificacion c : train)
				vistos.computeIfAbsent(c.idUsuario, x -> new HashSet<Integer>()).add(c.idPelicula);
			Map<Integer, Map<Integer, Modelo.Calificacion>> testMap = new HashMap<>();
			for (Modelo.Calificacion c : test)
				testMap.computeIfAbsent(c.idUsuario, x -> new HashMap<Integer, Modelo.Calificacion>()).put(c.idPelicula, c);

			for (int i = 0; i < sistemas.size(); i++) {
				Recomendador s = sistemas.get(i);
				Resultado r = res.get(i);
				long t0 = System.currentTimeMillis();
				s.entrenar(train);
				for (int idU : testMap.keySet()) {
					Set<Integer> v = vistos.containsKey(idU) ? vistos.get(idU) : new HashSet<Integer>();
					List<Integer> cand = new ArrayList<>();
					for (int idP : repo.peliculas.keySet()) {
						if (!v.contains(idP)) cand.add(idP);
					}
					Map<Integer, Double> sc = s.puntuar(idU, cand);
					List<Modelo.Recomendacion> lista = new ArrayList<>();
					for (int idP : cand)
						lista.add(new Modelo.Recomendacion(idP, repo.peliculas.get(idP).titulo, sc.get(idP)));
					List<Modelo.Recomendacion> top = Ordenamiento.mergeSort(lista); // recursivo

					for (int j = 0; j < Math.min(topN, top.size()); j++) {
						Modelo.Calificacion c = testMap.get(idU).get(top.get(j).idPelicula);
						if (c == null) continue; // el usuario no calificó esa película: no se puede evaluar
						r.hits++;
						if (c.puntaje >= 4) r.relevantes++;
						r.sumNota += c.puntaje;
						r.sumPct += (double) c.minutos / repo.peliculas.get(c.idPelicula).duracion;
					}
				}
				r.ms += System.currentTimeMillis() - t0;
			}
		}
		return res;
	}

	public static String formatear(List<Resultado> rs) {
		StringBuilder sb = new StringBuilder();
		sb.append(String.format("%-34s %7s %11s %12s %14s %8s%n",
				"Sistema", "Evalu.", "Precision", "Satisfaccion", "% visto (tiempo)", "ms"));
		for (Resultado r : rs) {
			sb.append(String.format(Locale.US, "%-34s %7d %10.1f%% %9.2f/5 %13.1f%% %8d%n",
					r.nombre, r.hits, r.precision(), r.nota(), r.pctVisto(), r.ms));
		}
		return sb.toString();
	}
}
