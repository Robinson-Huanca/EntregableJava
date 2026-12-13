package LOGICA;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Mantiene en memoria los datos y el modelo ya entrenado para que las paginas respondan rapido.
// Cuando alguien califica o se registra se llama a invalidar(): el modelo se reentrena en la siguiente visita.
public class Motor {
	private static Repositorio repo;
	private static Hibrido hibrido;

	private static void cargarSiHaceFalta() throws Exception {
		if (repo == null) {
			Repositorio r = Repositorio.cargar();
			Hibrido h = ServicioRecomendacion.crearHibrido(r);
			h.entrenar(r.calificaciones);
			repo = r;
			hibrido = h;
		}
	}

	public static synchronized void invalidar() {
		repo = null;
		hibrido = null;
	}

	public static synchronized Repositorio repo() throws Exception {
		cargarSiHaceFalta();
		return repo;
	}

	// Todas las peliculas que el usuario NO ha visto, de mayor a menor score
	public static synchronized List<Modelo.Recomendacion> ranking(int idUsuario) throws Exception {
		cargarSiHaceFalta();
		List<Integer> cand = repo.candidatos(idUsuario, repo.calificaciones);
		Map<Integer, Double> sc = hibrido.puntuar(idUsuario, cand);
		List<Modelo.Recomendacion> lista = new ArrayList<>();
		for (int id : cand) lista.add(new Modelo.Recomendacion(id, repo.peliculas.get(id).titulo, sc.get(id)));
		return Ordenamiento.mergeSort(lista);
	}

	// Lo mas visto/mejor calificado por todos (el "sistema actual")
	public static synchronized List<Modelo.Recomendacion> tendencias(int n) throws Exception {
		cargarSiHaceFalta();
		RecomendadorPopularidad pop = new RecomendadorPopularidad();
		pop.entrenar(repo.calificaciones);
		List<Integer> todas = new ArrayList<>(repo.peliculas.keySet());
		Map<Integer, Double> sc = pop.puntuar(0, todas);
		List<Modelo.Recomendacion> lista = new ArrayList<>();
		for (int id : todas) lista.add(new Modelo.Recomendacion(id, repo.peliculas.get(id).titulo, sc.get(id)));
		return primeros(Ordenamiento.mergeSort(lista), n);
	}

	public static List<Modelo.Recomendacion> primeros(List<Modelo.Recomendacion> l, int n) {
		return new ArrayList<>(l.subList(0, Math.min(n, l.size())));
	}

	// Filtra el ranking por un genero y TODOS sus subgeneros (usa la recursividad de ArbolGeneros)
	public static List<Modelo.Recomendacion> filtrarGenero(Repositorio repo, List<Modelo.Recomendacion> rank,
			int idGenero, int n) {
		Set<Integer> ids = new HashSet<>(repo.generos.descendientes(idGenero));
		List<Modelo.Recomendacion> r = new ArrayList<>();
		for (Modelo.Recomendacion x : rank) {
			if (ids.contains(repo.peliculas.get(x.idPelicula).idGenero)) {
				r.add(x);
				if (r.size() >= n) break;
			}
		}
		return r;
	}

	public static List<Modelo.Calificacion> vistas(Repositorio repo, int idUsuario) {
		List<Modelo.Calificacion> r = new ArrayList<>();
		for (Modelo.Calificacion c : repo.calificaciones) {
			if (c.idUsuario == idUsuario) r.add(c);
		}
		return r;
	}
}
