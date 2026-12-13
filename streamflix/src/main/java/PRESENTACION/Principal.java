package PRESENTACION;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import DATOS.AccesoDB;
import LOGICA.AnalisisPatrones;
import LOGICA.DataSetUtil;
import LOGICA.EvaluacionRecomendador;
import LOGICA.FiltradoColaborativo;
import LOGICA.FiltradoContenido;
import LOGICA.Modelo;
import LOGICA.RecomendadorArbol;
import LOGICA.RecomendadorPopularidad;
import LOGICA.Recomendador;
import LOGICA.Repositorio;
import LOGICA.ServicioRecomendacion;
import LOGICA.ValidacionModelos;
import weka.classifiers.trees.J48;
import weka.core.Instances;
import weka.core.converters.ConverterUtils.DataSource;

public class Principal {
	public static void main(String[] args) throws Exception {
		Repositorio repo = Repositorio.cargar();

		// ---------- 1. DESCRIPCION DE LOS DATOS ----------
		System.out.println("===== 1. DATOS DISPONIBLES (Somee / SQL Server) =====");
		System.out.println("Usuarios       : " + repo.usuarios.size() + " (edad, sexo, pais, plan, genero favorito)");
		System.out.println("Peliculas      : " + repo.peliculas.size() + " (titulo, anio, duracion, genero, director, pais)");
		System.out.println("Calificaciones : " + repo.calificaciones.size() + " (puntaje 1-5, minutos vistos, fecha)");
		System.out.println("Generos        : " + repo.generos.cantidad() + " (jerarquia padre-hijo)");

		// ---------- 2. FUNCIONES RECURSIVAS SOBRE LOS GENEROS ----------
		System.out.println("\n===== 2. ARBOL DE GENEROS (recursividad) =====");
		StringBuilder sb = new StringBuilder();
		for (int raiz : repo.generos.raices()) repo.generos.imprimirArbol(raiz, 0, sb);
		System.out.print(sb);
		Map<Integer, Integer> pelisPorGenero = new HashMap<>();
		for (Modelo.Pelicula p : repo.peliculas.values()) pelisPorGenero.merge(p.idGenero, 1, Integer::sum);
		for (int raiz : repo.generos.raices()) {
			System.out.println(repo.generos.nombre(raiz) + " (con subgeneros): "
					+ repo.generos.contar(raiz, pelisPorGenero) + " peliculas, generos incluidos = "
					+ repo.generos.descendientes(raiz).size());
		}

		// ---------- 3. PATRONES Y PREFERENCIAS ----------
		System.out.println("\n===== 3. PATRONES, CORRELACIONES Y PREFERENCIAS =====");
		System.out.print(AnalisisPatrones.reporte(repo));
		int idEjemplo = repo.usuarios.keySet().iterator().next();
		System.out.println("Preferencias del usuario " + idEjemplo + ": " + AnalisisPatrones.topGeneros(repo, idEjemplo, 3));

		// ---------- 4. DATASET .ARFF + ARBOL DE DECISION + CROSS-VALIDATION ----------
		System.out.println("\n===== 4. ARBOL DE DECISION (J48) Y VALIDACION CRUZADA =====");
		DataSetUtil.generarArff(repo, "data.arff");
		System.out.println("DATASET GENERADO CORRECTAMENTE!!!");
		Instances data = DataSource.read("data.arff");
		data.setClassIndex(data.numAttributes() - 1);
		J48 j48 = new J48();
		j48.setMinNumObj(5);
		j48.buildClassifier(data);
		System.out.println(j48);
		System.out.println(ValidacionModelos.comparar(data));
		System.out.println(ValidacionModelos.matrizConfusionJ48(data));

		// ---------- 5. SISTEMA ACTUAL vs SISTEMAS PROPUESTOS (5-fold) ----------
		System.out.println("\n===== 5. COMPARACION CON EL SISTEMA ACTUAL (5-fold, top 5) =====");
		List<Recomendador> sistemas = new ArrayList<>();
		sistemas.add(new RecomendadorPopularidad());
		sistemas.add(new FiltradoColaborativo(15));
		sistemas.add(new FiltradoContenido(repo));
		sistemas.add(new RecomendadorArbol(repo));
		sistemas.add(ServicioRecomendacion.crearHibrido(repo));
		System.out.print(EvaluacionRecomendador.formatear(EvaluacionRecomendador.validar(repo, sistemas, 5, 5, 42)));

		// ---------- 6. EJEMPLO DE RECOMENDACION PARA UN USUARIO ----------
		System.out.println("\n===== 6. RECOMENDACIONES PARA EL USUARIO " + idEjemplo + " =====");
		List<Modelo.Recomendacion> recs = ServicioRecomendacion.recomendar(repo, idEjemplo, 8);
		for (Modelo.Recomendacion r : recs)
			System.out.println(String.format(Locale.US, "  %-50s %.3f", r.titulo, r.score));
		System.out.println("\nOrganizadas por la jerarquia de generos (recursivo):");
		System.out.print(ServicioRecomendacion.arbolPorGenero(repo, recs));

		// ---------- 7. ENCUESTAS DE SATISFACCION ----------
		System.out.println("\n===== 7. ENCUESTAS DE SATISFACCION (BD) =====");
		ResultSet rs = AccesoDB.cargarRs("select sistema, avg(satisfaccion) as promedio, count(*) as n "
				+ "from encuestas group by sistema");
		while (rs.next()) {
			System.out.println(String.format(Locale.US, "  %-10s promedio %.2f/5  (%d encuestas)",
					rs.getString("sistema"), rs.getDouble("promedio"), rs.getInt("n")));
		}
	}
}
