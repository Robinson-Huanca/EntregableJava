package LOGICA;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Jerarquía de géneros (Acción -> Superhéroes, etc.) manejada con FUNCIONES RECURSIVAS
public class ArbolGeneros {
	private final Map<Integer, String> nombres = new LinkedHashMap<>();
	private final Map<Integer, Integer> padres = new HashMap<>();
	private final Map<Integer, List<Integer>> hijos = new HashMap<>();

	public void agregar(int id, String nombre, int idPadre) {
		nombres.put(id, nombre);
		padres.put(id, idPadre); // 0 = sin padre (NULL en la BD)
		hijos.putIfAbsent(id, new ArrayList<Integer>());
		if (idPadre != 0) {
			hijos.computeIfAbsent(idPadre, k -> new ArrayList<Integer>()).add(id);
		}
	}

	public String nombre(int id) {
		return nombres.get(id);
	}

	public List<Integer> raices() {
		List<Integer> r = new ArrayList<>();
		for (int id : nombres.keySet()) {
			if (padres.get(id) == 0) r.add(id);
		}
		return r;
	}

	public int cantidad() {
		return nombres.size();
	}

	// RECURSIVA 1: sube por los padres hasta llegar al género raíz
	public int raiz(int id) {
		int padre = padres.getOrDefault(id, 0);
		return padre == 0 ? id : raiz(padre);
	}

	// RECURSIVA: ruta completa del genero, por ejemplo "Accion > Superheroes"
	public String ruta(int id) {
		int padre = padres.getOrDefault(id, 0);
		return padre == 0 ? nombres.get(id) : ruta(padre) + " > " + nombres.get(id);
	}

	// RECURSIVA 2: devuelve el género y todos sus descendientes
	public List<Integer> descendientes(int id) {
		List<Integer> r = new ArrayList<>();
		r.add(id);
		for (int h : hijos.getOrDefault(id, Collections.<Integer>emptyList())) {
			r.addAll(descendientes(h));
		}
		return r;
	}

	// RECURSIVA 3: suma las películas del género y de todos sus subgéneros
	public int contar(int id, Map<Integer, Integer> peliculasPorGenero) {
		int total = peliculasPorGenero.getOrDefault(id, 0);
		for (int h : hijos.getOrDefault(id, Collections.<Integer>emptyList())) {
			total += contar(h, peliculasPorGenero);
		}
		return total;
	}

	// RECURSIVA 4: imprime el árbol de géneros con sangría
	public void imprimirArbol(int id, int nivel, StringBuilder sb) {
		sb.append(sangria(nivel)).append("- ").append(nombres.get(id)).append("\n");
		for (int h : hijos.getOrDefault(id, Collections.<Integer>emptyList())) {
			imprimirArbol(h, nivel + 1, sb);
		}
	}

	// RECURSIVA 5: total de recomendaciones dentro de un género y sus subgéneros
	private int totalRecs(int id, Map<Integer, List<Modelo.Recomendacion>> porGenero) {
		int t = porGenero.containsKey(id) ? porGenero.get(id).size() : 0;
		for (int h : hijos.getOrDefault(id, Collections.<Integer>emptyList())) {
			t += totalRecs(h, porGenero);
		}
		return t;
	}

	// RECURSIVA 6: imprime las recomendaciones organizadas por la estructura de géneros
	public void imprimirRecomendaciones(int id, int nivel,
			Map<Integer, List<Modelo.Recomendacion>> porGenero, StringBuilder sb) {
		if (totalRecs(id, porGenero) == 0) return; // no mostrar ramas vacías
		sb.append(sangria(nivel)).append("[").append(nombres.get(id)).append("]\n");
		List<Modelo.Recomendacion> propias = porGenero.get(id);
		if (propias != null) {
			for (Modelo.Recomendacion r : propias) {
				sb.append(sangria(nivel + 1))
						.append(String.format(Locale.US, "%s  (score %.3f)%n", r.titulo, r.score));
			}
		}
		for (int h : hijos.getOrDefault(id, Collections.<Integer>emptyList())) {
			imprimirRecomendaciones(h, nivel + 1, porGenero, sb);
		}
	}

	private String sangria(int nivel) {
		StringBuilder s = new StringBuilder();
		for (int i = 0; i < nivel; i++) s.append("    ");
		return s.toString();
	}
}
