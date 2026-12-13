package DATOS;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.sql.rowset.CachedRowSet;
import javax.sql.rowset.RowSetProvider;

public class AccesoDB {
	// Configuración por variables de entorno (para desplegar en la nube).
	// Si no existen, usa tu MySQL local. Compatible con las variables de Railway (MYSQLHOST, ...).
	private static String env(String claro, String railway, String defecto) {
		String v = System.getenv(claro);
		if (v == null || v.isEmpty()) v = System.getenv(railway);
		return (v == null || v.isEmpty()) ? defecto : v;
	}

	private static final String SERVIDOR = env("DB_HOST", "MYSQLHOST", "localhost");
	private static final String PUERTO = env("DB_PORT", "MYSQLPORT", "3306");
	private static final String BASEDATOS = env("DB_NAME", "MYSQLDATABASE", "streamflix");
	private static final String USUARIO = env("DB_USER", "MYSQLUSER", "root");
	// Sin clave en el código: en tu PC define DB_PASSWORD; en Railway MYSQLPASSWORD ya viene dada.
	private static final String CLAVE = env("DB_PASSWORD", "MYSQLPASSWORD", "");

	static {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (ClassNotFoundException e) {
			throw new RuntimeException("Falta el jar mysql-connector-j", e);
		}
	}

	private static Connection conectar() throws SQLException {
		String cadena = "jdbc:mysql://" + SERVIDOR + ":" + PUERTO + "/" + BASEDATOS
				+ "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8";
		return DriverManager.getConnection(cadena, USUARIO, CLAVE);
	}

	// Igual que en clase: devuelve un ResultSet para recorrer con rs.next(),
	// pero desconectado (CachedRowSet) para poder cerrar la conexión.
	public static ResultSet cargarRs(String sql, Object... params) throws SQLException {
		try (Connection cn = conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
			for (int i = 0; i < params.length; i++) {
				ps.setObject(i + 1, params[i]);
			}
			try (ResultSet rs = ps.executeQuery()) {
				CachedRowSet crs = RowSetProvider.newFactory().createCachedRowSet();
				crs.populate(rs);
				return crs;
			}
		}
	}

	// INSERT / UPDATE con parámetros (usado por la encuesta de satisfacción)
	public static int ejecutar(String sql, Object... params) throws SQLException {
		try (Connection cn = conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
			for (int i = 0; i < params.length; i++) {
				ps.setObject(i + 1, params[i]);
			}
			return ps.executeUpdate();
		}
	}
}
