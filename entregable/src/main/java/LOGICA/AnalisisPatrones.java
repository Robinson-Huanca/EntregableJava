package LOGICA;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

// Patrones, correlaciones y análisis de preferencias de los usuarios
public class AnalisisPatrones {

	public static double pearson(double[] x, double[] y) {
		int n = x.length;
		if (n == 0) return 0;
		double mx = 0, my = 0;
		for (int i = 0; i < n; i++) {
			mx += x[i];
			my += y[i];
		}
		mx /= n;
		my /= n;
		double num = 0, dx = 0, dy = 0;
		for (int i = 0; i < n; i++) {
			num += (x[i] - mx) * (y[i] - my);
			dx += (x[i] - mx) * (x[i] - mx);
			dy += (y[i] - my) * (y[i] - my);
		}
		return (dx == 0 || dy == 0) ? 0 : num / Math.sqrt(dx * dy);
	}

	// Promedio de calificación por género raíz para UN usuario (sus preferencias)
	private static Map<Integer, double[]> perfil(Repositorio repo, int idUsuario) {
		Map<Integer, double[]> acum = new TreeMap<>();
		for (Modelo.Calificacion c : repo.calificaciones) {
			if (c.idUsuario != idUsuario) continue;
			int raiz = repo.generos.raiz(repo.peliculas.get(c.idPelicula).idGenero);
			double[] a = acum.computeIfAbsent(raiz, k -> new double[2]);
			a[0] += c.puntaje;
			a[1]++;
		}
		return acum;
	}

	// Los n géneros que más le gustan a un usuario (texto listo para mostrar)
	public static List<String> topGeneros(Repositorio repo, int idUsuario, int n) {
		Map<Integer, double[]> acum = perfil(repo, idUsuario);
		List<Map.Entry<Integer, double[]>> lista = new ArrayList<>(acum.entrySet());
		lista.sort((a, b) -> Double.compare(b.getValue()[0] / b.getValue()[1], a.getValue()[0] / a.getValue()[1]));
		List<String> r = new ArrayList<>();
		for (int i = 0; i < Math.min(n, lista.size()); i++) {
			double[] v = lista.get(i).getValue();
			r.add(String.format(Locale.US, "%s (promedio %.2f)", repo.generos.nombre(lista.get(i).getKey()), v[0] / v[1]));
		}
		return r;
	}

	// Ids de los n generos (raiz) que mas le gustan; si no ha calificado nada, usa su genero favorito
	public static List<Integer> topGenerosIds(Repositorio repo, int idUsuario, int n) {
		Map<Integer, double[]> acum = perfil(repo, idUsuario);
		List<Map.Entry<Integer, double[]>> lista = new ArrayList<>(acum.entrySet());
		lista.sort((a, b) -> Double.compare(b.getValue()[0] / b.getValue()[1], a.getValue()[0] / a.getValue()[1]));
		List<Integer> r = new ArrayList<>();
		for (int i = 0; i < Math.min(n, lista.size()); i++) r.add(lista.get(i).getKey());
		if (r.isEmpty()) {
			Modelo.Usuario u = repo.usuarios.get(idUsuario);
			if (u != null) r.add(repo.generos.raiz(u.generoFavorito));
		}
		return r;
	}

	public static String reporte(Repositorio repo) {
		StringBuilder sb = new StringBuilder();

		// 1) Promedio por género
		Map<Integer, double[]> porGenero = new TreeMap<>();
		int n = repo.calificaciones.size();
		double[] puntaje = new double[n], pctVisto = new double[n], duracion = new double[n];
		int i = 0;
		for (Modelo.Calificacion c : repo.calificaciones) {
			Modelo.Pelicula p = repo.peliculas.get(c.idPelicula);
			double[] a = porGenero.computeIfAbsent(repo.generos.raiz(p.idGenero), k -> new double[2]);
			a[0] += c.puntaje;
			a[1]++;
			puntaje[i] = c.puntaje;
			pctVisto[i] = (double) c.minutos / p.duracion;
			duracion[i] = p.duracion;
			i++;
		}
		sb.append("Promedio de calificacion por genero:\n");
		for (Map.Entry<Integer, double[]> e : porGenero.entrySet()) {
			sb.append(String.format(Locale.US, "  %-18s %.2f  (%d calificaciones)%n",
					repo.generos.nombre(e.getKey()), e.getValue()[0] / e.getValue()[1], (int) e.getValue()[1]));
		}

		// 2) Correlaciones
		sb.append(String.format(Locale.US, "%nCorrelacion Pearson puntaje vs %% de pelicula vista : %.3f%n",
				pearson(puntaje, pctVisto)));
		sb.append(String.format(Locale.US, "Correlacion Pearson puntaje vs duracion de la pelicula: %.3f%n",
				pearson(puntaje, duracion)));

		// 3) Patrón: ¿el género que más califican coincide con su género favorito declarado?
		int coinciden = 0, total = 0;
		for (Modelo.Usuario u : repo.usuarios.values()) {
			Map<Integer, double[]> perfil = perfil(repo, u.id);
			int mejor = -1;
			double mejorProm = -1;
			for (Map.Entry<Integer, double[]> e : perfil.entrySet()) {
				double prom = e.getValue()[0] / e.getValue()[1];
				if (prom > mejorProm) {
					mejorProm = prom;
					mejor = e.getKey();
				}
			}
			if (mejor == -1) continue;
			total++;
			if (mejor == repo.generos.raiz(u.generoFavorito)) coinciden++;
		}
		sb.append(String.format(Locale.US,
				"Patron: en el %.1f%% de usuarios (%d de %d) el genero mejor calificado coincide con su genero favorito%n",
				100.0 * coinciden / Math.max(1, total), coinciden, total));
		return sb.toString();
	}
}
