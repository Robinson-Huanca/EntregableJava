package LOGICA;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import DATOS.AccesoDB;

// Carga en memoria los datos de la BD de Somee
public class Repositorio {
	public Map<Integer, Modelo.Pelicula> peliculas = new LinkedHashMap<>();
	public Map<Integer, Modelo.Usuario> usuarios = new LinkedHashMap<>();
	public List<Modelo.Calificacion> calificaciones = new ArrayList<>();
	public ArbolGeneros generos = new ArbolGeneros();

	public static Repositorio cargar() throws SQLException {
		Repositorio r = new Repositorio();

		ResultSet rs = AccesoDB.cargarRs("select id_genero, nombre, id_padre from generos order by id_genero");
		while (rs.next()) {
			r.generos.agregar(rs.getInt("id_genero"), rs.getString("nombre"), rs.getInt("id_padre"));
		}

		rs = AccesoDB.cargarRs("select id_pelicula, titulo, anio, duracion, id_genero, director, pais "
				+ "from peliculas order by id_pelicula");
		while (rs.next()) {
			Modelo.Pelicula p = new Modelo.Pelicula();
			p.id = rs.getInt("id_pelicula");
			p.titulo = rs.getString("titulo");
			p.anio = rs.getInt("anio");
			p.duracion = rs.getInt("duracion");
			p.idGenero = rs.getInt("id_genero");
			p.director = rs.getString("director");
			p.pais = rs.getString("pais");
			r.peliculas.put(p.id, p);
		}

		rs = AccesoDB.cargarRs("select id_usuario, nombre, correo, edad, sexo, pais, plan_suscripcion, genero_favorito "
				+ "from usuarios order by id_usuario");
		while (rs.next()) {
			Modelo.Usuario u = new Modelo.Usuario();
			u.id = rs.getInt("id_usuario");
			u.nombre = rs.getString("nombre");
			u.correo = rs.getString("correo");
			u.edad = rs.getInt("edad");
			u.sexo = rs.getString("sexo").trim();
			u.pais = rs.getString("pais");
			u.plan = rs.getString("plan_suscripcion").trim();
			u.generoFavorito = rs.getInt("genero_favorito");
			r.usuarios.put(u.id, u);
		}

		rs = AccesoDB.cargarRs("select id_usuario, id_pelicula, puntaje, minutos_vistos from calificaciones");
		while (rs.next()) {
			Modelo.Calificacion c = new Modelo.Calificacion();
			c.idUsuario = rs.getInt("id_usuario");
			c.idPelicula = rs.getInt("id_pelicula");
			c.puntaje = rs.getDouble("puntaje");
			c.minutos = rs.getInt("minutos_vistos");
			r.calificaciones.add(c);
		}
		return r;
	}

	// usuario -> (película -> puntaje)
	public static Map<Integer, Map<Integer, Double>> aMatriz(List<Modelo.Calificacion> lista) {
		Map<Integer, Map<Integer, Double>> m = new HashMap<>();
		for (Modelo.Calificacion c : lista) {
			m.computeIfAbsent(c.idUsuario, k -> new HashMap<Integer, Double>()).put(c.idPelicula, c.puntaje);
		}
		return m;
	}

	// Películas que el usuario todavía no ha visto
	public List<Integer> candidatos(int idUsuario, List<Modelo.Calificacion> train) {
		Set<Integer> vistos = new HashSet<>();
		for (Modelo.Calificacion c : train) {
			if (c.idUsuario == idUsuario) vistos.add(c.idPelicula);
		}
		List<Integer> r = new ArrayList<>();
		for (int id : peliculas.keySet()) {
			if (!vistos.contains(id)) r.add(id);
		}
		return r;
	}
}
