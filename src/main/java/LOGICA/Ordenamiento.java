package LOGICA;

import java.util.ArrayList;
import java.util.List;

// Ordena recomendaciones de mayor a menor score con MERGE SORT RECURSIVO
public class Ordenamiento {

	public static List<Modelo.Recomendacion> mergeSort(List<Modelo.Recomendacion> lista) {
		if (lista.size() <= 1) return lista; // caso base
		int mitad = lista.size() / 2;
		List<Modelo.Recomendacion> izq = mergeSort(new ArrayList<>(lista.subList(0, mitad)));
		List<Modelo.Recomendacion> der = mergeSort(new ArrayList<>(lista.subList(mitad, lista.size())));
		return mezclar(izq, der);
	}

	private static List<Modelo.Recomendacion> mezclar(List<Modelo.Recomendacion> a, List<Modelo.Recomendacion> b) {
		List<Modelo.Recomendacion> r = new ArrayList<>();
		int i = 0, j = 0;
		while (i < a.size() && j < b.size()) {
			if (a.get(i).score >= b.get(j).score) r.add(a.get(i++));
			else r.add(b.get(j++));
		}
		while (i < a.size()) r.add(a.get(i++));
		while (j < b.size()) r.add(b.get(j++));
		return r;
	}
}
