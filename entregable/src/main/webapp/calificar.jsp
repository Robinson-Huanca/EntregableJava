<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="LOGICA.*, DATOS.*" %>
<%@ include file="/WEB-INF/jspf/auth.jspf" %>
<%
	if (!"POST".equals(request.getMethod())) {
		response.sendRedirect("inicio.jsp");
		return;
	}
	try {
		int id = Integer.parseInt(request.getParameter("id"));
		int puntaje = Integer.parseInt(request.getParameter("puntaje"));
		int avance = Integer.parseInt(request.getParameter("avance"));
		Modelo.Pelicula pel = Motor.repo().peliculas.get(id);
		if (pel == null || puntaje < 1 || puntaje > 5 || avance < 1 || avance > 100) {
			response.sendRedirect("inicio.jsp");
			return;
		}
		int minutos = pel.duracion * avance / 100;
		AccesoDB.ejecutar("insert into calificaciones(id_usuario, id_pelicula, puntaje, minutos_vistos, fecha_vista) "
				+ "values (?,?,?,?,curdate()) on duplicate key update puntaje = values(puntaje), "
				+ "minutos_vistos = values(minutos_vistos), fecha_vista = curdate()",
				idUsuario, id, puntaje, minutos);
		Motor.invalidar(); // el modelo se reentrena con la nueva calificacion
		response.sendRedirect("pelicula.jsp?id=" + id + "&ok=1");
	} catch (NumberFormatException ex) {
		response.sendRedirect("inicio.jsp");
	}
%>
