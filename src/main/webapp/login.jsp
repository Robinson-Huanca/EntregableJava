<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="LOGICA.*" %>
<%
	request.setCharacterEncoding("UTF-8");
	if (session.getAttribute("idUsuario") != null) {
		response.sendRedirect("inicio.jsp");
		return;
	}
	String error = "";
	String correo = "";
	if ("POST".equals(request.getMethod())) {
		correo = request.getParameter("correo") == null ? "" : request.getParameter("correo").trim().toLowerCase();
		String clave = request.getParameter("clave") == null ? "" : request.getParameter("clave");
		int id = Seguridad.login(correo, clave);
		if (id > 0) {
			Modelo.Usuario u = Motor.repo().usuarios.get(id);
			String nombre = (u != null && u.nombre != null) ? u.nombre : "Usuario";
			request.changeSessionId(); // evita fijacion de sesion
			session.setAttribute("idUsuario", id);
			session.setAttribute("nombre", nombre);
			response.sendRedirect("inicio.jsp");
			return;
		}
		error = "Correo o contraseña incorrectos.";
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>StreamFlix - Iniciar sesión</title>
<link rel="stylesheet" href="css/streamflix.css">
</head>
<body class="auth">
	<div class="logo big">STREAMFLIX</div>
	<form class="box" method="post" action="login.jsp">
		<h1>Iniciar sesión</h1>
		<% if (!error.isEmpty()) { %><p class="error"><%=Util.esc(error)%></p><% } %>
		<input type="email" name="correo" placeholder="Correo" value="<%=Util.esc(correo)%>" required>
		<input type="password" name="clave" placeholder="Contraseña" required>
		<button class="btn" type="submit">Entrar</button>
		<p class="peq">¿Primera vez en StreamFlix? <a href="registro.jsp">Regístrate ahora</a>.</p>
		<p class="peq">Demo: usuario1@streamflix.com / streamflix123</p>
	</form>
</body>
</html>
