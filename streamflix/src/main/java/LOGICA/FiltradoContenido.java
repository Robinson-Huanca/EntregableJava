package LOGICA;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Recomienda usando las CARACTERÍSTICAS de las películas (género, década, duración)
public class FiltradoContenido implements Recomendador {
	private final Repositorio repo;
	private final List<Integer> raices;
	private final Map<Integer, double[]> vectores = new HashMap<>();
	private Map<Integer, Map<Integer, Double>> matriz = new HashMap<>();

	public FiltradoContenido(Repositorio repo) {
		this.repo = repo;
		this.raices = repo.generos.raices();
		for (Modelo.Pelicula p : repo.peliculas.values()) {
			vectores.put(p.id, vector(p));
		}
	}

	public String nombre() {
		return "Contenido (caracteristicas)";
	}

	// Vector de características: [géneros raíz | década (4) | duración (3)]
	private double[] vector(Modelo.Pelicula p) {
		double[] v = new double[raices.size() + 4 + 3];
		v[raices.indexOf(repo.generos.raiz(p.idGenero))] = 2.0; // el género pesa el doble
		int dec = p.anio < 1990 ? 0 : p.anio < 2000 ? 1 : p.anio < 2010 ? 2 : 3;
		int dur = p.duracion < 100 ? 0 : p.duracion < 140 ? 1 : 2;
		v[raices.size() + dec] = 1.0;
		v[raices.size() + 4 + dur] = 1.0;
		return v;
	}

	public void entrenar(List<Modelo.Calificacion> train) {
		matriz = Repositorio.aMatriz(train);
	}

	public Map<Integer, Double> puntuar(int idUsuario, List<Integer> candidatos) {
		Map<Integer, Double> res = new HashMap<>();
		Map<Integer, Double> rs = matriz.get(idUsuario);
		if (rs == null) rs = new HashMap<Integer, Double>();

		double media = 0;
		for (double r : rs.values()) media += r;
		media = rs.isEmpty() ? 3.0 : media / rs.size();

		// Perfil del usuario = suma de los vectores de lo que vio, ponderado por (puntaje - media)
		double[] perfil = new double[raices.size() + 7];
		for (Map.Entry<Integer, Double> e : rs.entrySet()) {
			double[] v = vectores.get(e.getKey());
			double peso = e.getValue() - media;
			for (int i = 0; i < perfil.length; i++) perfil[i] += peso * v[i];
		}
		for (int idP : candidatos) {
			res.put(idP, coseno(perfil, vectores.get(idP)));
		}
		return res;
	}

	private double coseno(double[] a, double[] b) {
		double dot = 0, na = 0, nb = 0;
		for (int i = 0; i < a.length; i++) {
			dot += a[i] * b[i];
			na += a[i] * a[i];
			nb += b[i] * b[i];
		}
		return (na == 0 || nb == 0) ? 0 : dot / (Math.sqrt(na) * Math.sqrt(nb));
	}
}
