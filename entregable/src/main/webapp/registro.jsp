<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, LOGICA.*" %>
<%
	request.setCharacterEncoding("UTF-8");
	Repositorio repo = Motor.repo();
	String error = null;
	String nombre = "", correo = "";
	List<String> paises = Arrays.asList("Perú", "México", "Colombia", "Chile", "Argentina", "Otro");
	List<String> planes = Arrays.asList("basico", "estandar", "premium");
	if ("POST".equals(request.getMethod())) {
		nombre = request.getParameter("nombre") == null ? "" : request.getParameter("nombre").trim();
		correo = request.getParameter("correo") == null ? "" : request.getParameter("correo").trim().toLowerCase();
		String clave = request.getParameter("clave") == null ? "" : request.getParameter("clave");
		String sexo = request.getParameter("sexo");
		String pais = request.getParameter("pais");
		String plan = request.getParameter("plan");
		try {
			int edad = Integer.parseInt(request.getParameter("edad"));
			int genero = Integer.parseInt(request.getParameter("genero"));
			if (nombre.isEmpty() || nombre.length() > 60) error = "Escribe tu nombre (máximo 60 caracteres).";
			else if (!correo.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$") || correo.length() > 80) error = "El correo no es válido.";
			else if (clave.length() < 6) error = "La contraseña debe tener al menos 6 caracteres.";
			else if (edad < 13 || edad > 100) error = "La edad debe estar entre 13 y 100.";
			else if (!"M".equals(sexo) && !"F".equals(sexo)) error = "Elige el sexo.";
			else if (pais == null || !paises.contains(pais)) error = "Elige un país.";
			else if (plan == null || !planes.contains(plan)) error = "Elige un plan.";
			else if (!repo.generos.raices().contains(genero)) error = "Elige un género favorito.";
			if (error == null) {
				error = Seguridad.registrar(nombre, correo, clave, edad, sexo, pais, plan, genero);
				if (error == null) {
					Motor.invalidar();
					int nuevo = Seguridad.login(correo, clave);
					request.changeSessionId();
					session.setAttribute("idUsuario", nuevo);
					session.setAttribute("nombre", nombre);
					response.sendRedirect("inicio.jsp");
					return;
				}
			}
		} catch (NumberFormatException ex) {
			error = "Revisa la edad y el género favorito.";
		}
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>StreamFlix - Registro</title>
<link rel="stylesheet" href="css/streamflix.css">
</head>
<body class="auth">
	<div class="logo big">STREAMFLIX</div>
	<form class="box" method="post" action="registro.jsp">
		<h1>Crear cuenta</h1>
		<% if (error != null) { %><p class="error"><%=Util.esc(error)%></p><% } %>
		<input type="text" name="nombre" placeholder="Nombre" maxlength="60" value="<%=Util.esc(nombre)%>" required>
		<input type="email" name="correo" placeholder="Correo" maxlength="80" value="<%=Util.esc(correo)%>" required>
		<input type="password" name="clave" placeholder="Contraseña (mínimo 6 caracteres)" required>
		<input type="number" name="edad" placeholder="Edad" min="13" max="100" required>
		<select name="sexo" required>
			<option value="">Sexo</option>
			<option value="M">Masculino</option>
			<option value="F">Femenino</option>
		</select>
		<select name="pais" required>
			<option value="">País</option>
			<% for (String p : paises) { %><option><%=Util.esc(p)%></option><% } %>
		</select>
		<select name="plan" required>
			<option value="">Plan</option>
			<option value="basico">Básico</option>
			<option value="estandar">Estándar</option>
			<option value="premium">Premium</option>
		</select>
		<select name="genero" required>
			<option value="">Tu género favorito</option>
			<% for (int gid : repo.generos.raices()) { %><option value="<%=gid%>"><%=Util.esc(repo.generos.nombre(gid))%></option><% } %>
		</select>
		<button class="btn" type="submit">Registrarme</button>
		<p class="peq">¿Ya tienes cuenta? <a href="login.jsp">Inicia sesión</a>.</p>
	</form>
</body>
</html>
