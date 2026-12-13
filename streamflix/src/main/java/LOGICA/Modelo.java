package LOGICA;

// Clases de datos (entidades) usadas por todo el sistema
public class Modelo {

	public static class Pelicula {
		public int id;
		public String titulo;
		public int anio;
		public int duracion;
		public int idGenero;
		public String director;
		public String pais;
	}

	public static class Usuario {
		public int id;
		public String nombre;
		public String correo;
		public int edad;
		public String sexo;
		public String pais;
		public String plan;
		public int generoFavorito;
	}

	public static class Calificacion {
		public int idUsuario;
		public int idPelicula;
		public double puntaje;
		public int minutos;
	}

	public static class Recomendacion {
		public int idPelicula;
		public String titulo;
		public double score;

		public Recomendacion(int idPelicula, String titulo, double score) {
			this.idPelicula = idPelicula;
			this.titulo = titulo;
			this.score = score;
		}
	}
}
