package LOGICA;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instance;
import weka.core.Instances;
import weka.core.converters.ArffSaver;

// Construcción del DataSet para Weka (igual que en clase, pero con los datos de StreamFlix)
public class DataSetUtil {

	// Estructura (atributos) del dataset: una fila = (usuario, película) y si "gusta" o no
	public static Instances crearEstructura(Repositorio repo) {
		ArrayList<Attribute> atributos = new ArrayList<Attribute>();
		atributos.add(new Attribute("edad"));
		atributos.add(new Attribute("sexo", new ArrayList<String>(Arrays.asList("M", "F"))));
		atributos.add(new Attribute("plan", new ArrayList<String>(Arrays.asList("basico", "estandar", "premium"))));

		ArrayList<String> generos = new ArrayList<String>();
		for (int idRaiz : repo.generos.raices()) generos.add(repo.generos.nombre(idRaiz));
		atributos.add(new Attribute("genero_favorito", generos));
		atributos.add(new Attribute("genero_pelicula", generos));

		atributos.add(new Attribute("anio"));
		atributos.add(new Attribute("duracion"));
		atributos.add(new Attribute("gusta", new ArrayList<String>(Arrays.asList("si", "no"))));

		Instances data = new Instances("recomendacion", atributos, 0);
		data.setClassIndex(data.numAttributes() - 1);
		return data;
	}

	// puntaje == null -> fila sin clase (para predecir)
	public static Instance crearFila(Instances data, Repositorio repo, Modelo.Usuario u,
			Modelo.Pelicula p, Double puntaje) {
		Instance fila = new DenseInstance(data.numAttributes());
		fila.setDataset(data);
		fila.setValue(0, u.edad);
		fila.setValue(1, u.sexo);
		fila.setValue(2, u.plan);
		fila.setValue(3, repo.generos.nombre(repo.generos.raiz(u.generoFavorito)));
		fila.setValue(4, repo.generos.nombre(repo.generos.raiz(p.idGenero))); // usa la recursividad
		fila.setValue(5, p.anio);
		fila.setValue(6, p.duracion);
		if (puntaje != null) {
			fila.setValue(7, puntaje >= 4 ? "si" : "no");
		}
		return fila;
	}

	public static Instances desdeCalificaciones(Repositorio repo, List<Modelo.Calificacion> lista) {
		Instances data = crearEstructura(repo);
		for (Modelo.Calificacion c : lista) {
			data.add(crearFila(data, repo, repo.usuarios.get(c.idUsuario),
					repo.peliculas.get(c.idPelicula), c.puntaje));
		}
		return data;
	}

	// CREACION DEL ARCHIVO .arff
	public static void generarArff(Repositorio repo, String ruta) throws IOException {
		Instances data = desdeCalificaciones(repo, repo.calificaciones);
		ArffSaver saver = new ArffSaver();
		saver.setInstances(data);
		saver.setFile(new File(ruta));
		saver.writeBatch();
	}
}
