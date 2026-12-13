package LOGICA;

import java.util.List;
import java.util.Map;

// Contrato común de todos los sistemas de recomendación
public interface Recomendador {
	String nombre();

	// Aprende con las calificaciones de entrenamiento
	void entrenar(List<Modelo.Calificacion> train) throws Exception;

	// Devuelve un score por cada película candidata (mayor = más recomendable)
	Map<Integer, Double> puntuar(int idUsuario, List<Integer> candidatos) throws Exception;
}
