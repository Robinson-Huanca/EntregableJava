<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, LOGICA.*" %>
<%@ include file="/WEB-INF/jspf/auth.jspf" %>
<%
	Repositorio repo = Motor.repo();
	List<Modelo.Recomendacion> rank = Motor.ranking(idUsuario);
	List<Modelo.Recomendacion> paraTi = Motor.primeros(rank, 12);
	List<Integer> gustos = AnalisisPatrones.topGenerosIds(repo, idUsuario, 2);
	List<Modelo.Recomendacion> tend = Motor.tendencias(12);
	List<Modelo.Calificacion> vistas = Motor.vistas(repo, idUsuario);
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>StreamFlix</title>
<link rel="stylesheet" href="css/streamflix.css">
</head>
<body>
	<%@ include file="/WEB-INF/jspf/nav.jspf" %>

	<% if (!paraTi.isEmpty()) {
		Modelo.Recomendacion destacada = paraTi.get(0);
		Modelo.Pelicula hp = repo.peliculas.get(destacada.idPelicula); %>
	<header class="hero g<%=repo.generos.raiz(hp.idGenero)%>">
		<div class="hero-in">
			<span class="match"><%=Util.porcentaje(destacada.score)%></span>
			<h1><%=Util.esc(hp.titulo)%></h1>
			<p><%=Util.esc(repo.generos.ruta(hp.idGenero))%> &middot; <%=hp.anio%> &middot; <%=hp.duracion%> min &middot; Dir. <%=Util.esc(hp.director)%></p>
			<a class="btn" href="pelicula.jsp?id=<%=hp.id%>">Ver detalle</a>
		</div>
	</header>
	<% } else { %>
	<header class="hero"><div class="hero-in"><h1>¡Ya viste todo el catálogo!</h1></div></header>
	<% } %>

	<% if (!paraTi.isEmpty()) { %>
	<section class="fila">
		<h2>Recomendado para ti</h2>
		<div class="scroll">
			<% for (Modelo.Recomendacion r : paraTi) { %><%=Util.tarjeta(repo, r.idPelicula, Util.porcentaje(r.score))%><% } %>
		</div>
	</section>
	<% } %>

	<% for (int gid : gustos) {
		List<Modelo.Recomendacion> lista = Motor.filtrarGenero(repo, rank, gid, 12);
		if (lista.isEmpty()) continue; %>
	<section class="fila">
		<h2>Porque te gusta <%=Util.esc(repo.generos.nombre(gid))%></h2>
		<div class="scroll">
			<% for (Modelo.Recomendacion r : lista) { %><%=Util.tarjeta(repo, r.idPelicula, Util.porcentaje(r.score))%><% } %>
		</div>
	</section>
	<% } %>

	<section class="fila">
		<h2>Tendencias en StreamFlix</h2>
		<div class="scroll">
			<% for (Modelo.Recomendacion r : tend) { %><%=Util.tarjeta(repo, r.idPelicula, "Tendencia")%><% } %>
		</div>
	</section>

	<% if (!vistas.isEmpty()) { %>
	<section class="fila">
		<h2>Tus calificaciones</h2>
		<div class="scroll">
			<% int k = 0;
			for (Modelo.Calificacion c : vistas) {
				if (k++ >= 20) break; %><%=Util.tarjeta(repo, c.idPelicula, "Tu nota: " + (int) c.puntaje + "/5")%><% } %>
		</div>
	</section>
	<% } %>
</body>
</html>
