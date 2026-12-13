package LOGICA;

// Utilidades para las paginas JSP
public class Util {

	// Evita que texto escrito por usuarios se interprete como HTML (XSS)
	public static String esc(String s) {
		if (s == null) return "";
		return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
				.replace("\"", "&quot;").replace("'", "&#39;");
	}

	public static String porcentaje(double score) {
		return Math.round(Math.max(0, Math.min(1, score)) * 100) + "% de coincidencia";
	}

	// Tarjeta tipo Netflix (el color depende del genero raiz)
	public static String tarjeta(Repositorio repo, int idPelicula, String etiqueta) {
		Modelo.Pelicula p = repo.peliculas.get(idPelicula);
		int raiz = repo.generos.raiz(p.idGenero);
		StringBuilder sb = new StringBuilder();
		sb.append("<a class=\"card g").append(raiz).append("\" href=\"pelicula.jsp?id=").append(p.id).append("\">");
		sb.append("<span class=\"t\">").append(esc(p.titulo)).append("</span>");
		sb.append("<span class=\"m\">").append(p.anio).append(" &middot; ").append(p.duracion).append(" min</span>");
		if (etiqueta != null) sb.append("<span class=\"b\">").append(esc(etiqueta)).append("</span>");
		sb.append("</a>");
		return sb.toString();
	}
}
