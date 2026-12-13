<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.ResultSet, java.util.Locale, LOGICA.Util, DATOS.AccesoDB" %>
<%@ include file="/WEB-INF/jspf/auth.jspf" %>
<%
	request.setCharacterEncoding("UTF-8");
	String mensaje = "";
	if ("POST".equals(request.getMethod()) && request.getParameter("satisfaccion") != null) {
		String sistema = "ACTUAL".equals(request.getParameter("sistema")) ? "ACTUAL" : "PROPUESTO";
		int sat = Integer.parseInt(request.getParameter("satisfaccion"));
		String comentario = request.getParameter("comentario");
		if (comentario != null && comentario.length() > 200) comentario = comentario.substring(0, 200);
		if (sat >= 1 && sat <= 5) {
			AccesoDB.ejecutar("insert into encuestas(id_usuario, sistema, satisfaccion, comentario) values (?,?,?,?)",
					idUsuario, sistema, sat, comentario);
			mensaje = "¡Gracias por responder la encuesta!";
		}
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>StreamFlix - Encuesta de satisfacción</title>
<link rel="stylesheet" href="css/streamflix.css">
</head>
<body>
	<%@ include file="/WEB-INF/jspf/nav.jspf" %>
	<main class="pagina">
		<h1>Encuesta de satisfacción</h1>
		<% if (!mensaje.isEmpty()) { %><p class="ok"><%=Util.esc(mensaje)%></p><% } %>
		<form class="rate" method="post" action="encuesta.jsp">
			<p>Sistema que evalúas:
				<select name="sistema">
					<option value="PROPUESTO">Recomendaciones nuevas (personalizadas)</option>
					<option value="ACTUAL">Recomendaciones anteriores (ranking general)</option>
				</select>
			</p>
			<p>¿Qué tan satisfecho estás? (1 = nada, 5 = muy satisfecho)</p>
			<div class="stars">
				<% for (int s = 1; s <= 5; s++) { %>
				<label><input type="radio" name="satisfaccion" value="<%=s%>" required><span><%=s%></span></label>
				<% } %>
			</div>
			<p><input type="text" name="comentario" maxlength="200" placeholder="Comentario (opcional)"></p>
			<button class="btn" type="submit">Enviar</button>
		</form>

		<h2>Resultados acumulados</h2>
		<table>
			<tr><th>Sistema</th><th>Promedio</th><th>Encuestas</th></tr>
			<%
				ResultSet rs = AccesoDB.cargarRs("select sistema, avg(satisfaccion) as promedio, count(*) as n "
						+ "from encuestas group by sistema");
				while (rs.next()) {
			%>
			<tr>
				<td><%=Util.esc(rs.getString("sistema"))%></td>
				<td><%=String.format(Locale.US, "%.2f", rs.getDouble("promedio"))%></td>
				<td><%=rs.getInt("n")%></td>
			</tr>
			<%}%>
		</table>
	</main>
</body>
</html>
