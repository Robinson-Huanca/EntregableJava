package LOGICA;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Punto de entrada del sistema propuesto (lo usan Principal y las páginas JSP)
public class ServicioRecomendacion {

	public static Hibrido crearHibrido(Repositorio repo) {
		return new Hibrido(new FiltradoColaborativo(15), new FiltradoContenido(repo),
				new RecomendadorArbol(repo), 0.4, 0.2, 0.4);
	}

	public static List<Modelo.Recomendacion> recomendar(Repositorio repo, int idUsuario, int n) throws Exception {
		Hibrido h = crearHibrido(repo);
		h.entrenar(repo.calificaciones);
		List<Integer> cand = repo.candidatos(idUsuario, repo.calificaciones);
		Map<Integer, Double> sc = h.puntuar(idUsuario, cand);
		List<Modelo.Recomendacion> lista = new ArrayList<>();
		for (int id : cand) lista.add(new Modelo.Recomendacion(id, repo.peliculas.get(id).titulo, sc.get(id)));
		lista = Ordenamiento.mergeSort(lista);
		return new ArrayList<>(lista.subList(0, Math.min(n, lista.size())));
	}

	// Muestra las recomendaciones dentro de la jerarquía de géneros (recursivo)
	public static String arbolPorGenero(Repositorio repo, List<Modelo.Recomendacion> recs) {
		Map<Integer, List<Modelo.Recomendacion>> porGenero = new HashMap<>();
		for (Modelo.Recomendacion r : recs) {
			int idGenero = repo.peliculas.get(r.idPelicula).idGenero;
			porGenero.computeIfAbsent(idGenero, k -> new ArrayList<Modelo.Recomendacion>()).add(r);
		}
		StringBuilder sb = new StringBuilder();
		for (int raiz : repo.generos.raices()) {
			repo.generos.imprimirRecomendaciones(raiz, 0, porGenero, sb);
		}
		return sb.toString();
	}
}
