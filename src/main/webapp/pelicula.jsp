<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, LOGICA.*" %>
<%@ include file="/WEB-INF/jspf/auth.jspf" %>
<%
	int id = 0;
	try {
		id = Integer.parseInt(request.getParameter("id"));
	} catch (Exception ex) {
		response.sendRedirect("inicio.jsp");
		return;
	}
	Repositorio repo = Motor.repo();
	Modelo.Pelicula pel = repo.peliculas.get(id);
	if (pel == null) {
		response.sendRedirect("inicio.jsp");
		return;
	}
	Modelo.Calificacion mia = null;
	for (Modelo.Calificacion c : repo.calificaciones) {
		if (c.idUsuario == idUsuario && c.idPelicula == id) { mia = c; break; }
	}
	List<Modelo.Recomendacion> rank = Motor.ranking(idUsuario);
	Double coincidencia = null;
	for (Modelo.Recomendacion r : rank) {
		if (r.idPelicula == id) { coincidencia = r.score; break; }
	}
	int raiz = repo.generos.raiz(pel.idGenero);
	List<Modelo.Recomendacion> similares = Motor.filtrarGenero(repo, rank, raiz, 9);
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title><%=Util.esc(pel.titulo)%> - StreamFlix</title>
<link rel="stylesheet" href="css/streamflix.css">
</head>
<body>
	<%@ include file="/WEB-INF/jspf/nav.jspf" %>
	<main class="detalle g<%=raiz%>">
		<div class="det-in">
			<h1><%=Util.esc(pel.titulo)%></h1>
			<% if (coincidencia != null) { %><p class="match"><%=Util.porcentaje(coincidencia)%></p><% } %>
			<p><%=Util.esc(repo.generos.ruta(pel.idGenero))%> &middot; <%=pel.anio%> &middot; <%=pel.duracion%> min &middot; <%=Util.esc(pel.pais)%></p>
			<p>Director: <%=Util.esc(pel.director)%></p>
			<% if ("1".equals(request.getParameter("ok"))) { %><p class="ok">¡Gracias! Guardamos tu calificación y ajustamos tus recomendaciones.</p><% } %>
			<% if (mia != null) { %><p>Tu calificación actual: <b><%=(int) mia.puntaje%>/5</b> (viste el <%=Math.round(100.0 * mia.minutos / pel.duracion)%>%)</p><% } %>

			<form class="rate" method="post" action="calificar.jsp">
				<input type="hidden" name="id" value="<%=id%>">
				<p><%=mia == null ? "Califica esta película" : "Cambiar mi calificación"%></p>
				<div class="stars">
					<% for (int s = 1; s <= 5; s++) { %>
					<label><input type="radio" name="puntaje" value="<%=s%>" <%=(mia != null && (int) mia.puntaje == s) ? "checked" : ""%> required><span><%=s%></span></label>
					<% } %>
				</div>
				<p>¿Cuánto viste?
					<select name="avance">
						<option value="25">25%</option>
						<option value="50">50%</option>
						<option value="75">75%</option>
						<option value="100" selected>100%</option>
					</select>
				</p>
				<button class="btn" type="submit">Guardar</button>
			</form>
		</div>
	</main>

	<section class="fila">
		<h2>Más de <%=Util.esc(repo.generos.nombre(raiz))%> para ti</h2>
		<div class="scroll">
			<% for (Modelo.Recomendacion r : similares) {
				if (r.idPelicula == id) continue; %><%=Util.tarjeta(repo, r.idPelicula, Util.porcentaje(r.score))%><% } %>
		</div>
	</section>
</body>
</html>
