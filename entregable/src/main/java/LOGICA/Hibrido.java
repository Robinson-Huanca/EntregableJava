package LOGICA;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Combina colaborativo + contenido + árbol de decisión (todos normalizados a 0..1)
public class Hibrido implements Recomendador {
	private final Recomendador colaborativo, contenido, arbol;
	private final double wCol, wCon, wArb;

	public Hibrido(Recomendador colaborativo, Recomendador contenido, Recomendador arbol,
			double wCol, double wCon, double wArb) {
		this.colaborativo = colaborativo;
		this.contenido = contenido;
		this.arbol = arbol;
		this.wCol = wCol;
		this.wCon = wCon;
		this.wArb = wArb;
	}

	public String nombre() {
		return "Hibrido (propuesto)";
	}

	public void entrenar(List<Modelo.Calificacion> train) throws Exception {
		colaborativo.entrenar(train);
		contenido.entrenar(train);
		arbol.entrenar(train);
	}

	public Map<Integer, Double> puntuar(int idUsuario, List<Integer> candidatos) throws Exception {
		Map<Integer, Double> a = colaborativo.puntuar(idUsuario, candidatos);
		Map<Integer, Double> b = contenido.puntuar(idUsuario, candidatos);
		Map<Integer, Double> c = arbol.puntuar(idUsuario, candidatos);
		Map<Integer, Double> res = new HashMap<>();
		for (int idP : candidatos) {
			double s = wCol * ((a.get(idP) - 1.0) / 4.0) // puntaje 1..5 -> 0..1
					+ wCon * ((b.get(idP) + 1.0) / 2.0) // coseno -1..1 -> 0..1
					+ wArb * c.get(idP); // probabilidad 0..1
			res.put(idP, s);
		}
		return res;
	}
}
