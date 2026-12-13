package DATOS;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.sql.rowset.CachedRowSet;
import javax.sql.rowset.RowSetProvider;

public class AccesoDB {
	// Datos de tu MySQL local (los mismos que usas en MySQL Workbench)
	private static final String SERVIDOR = "localhost";
	private static final String PUERTO = "3306";
	private static final String BASEDATOS = "streamflix";
	private static final String USUARIO = "root";
	private static final String CLAVE = "Senati2025";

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
