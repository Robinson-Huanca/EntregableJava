package LOGICA;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.ResultSet;
import java.sql.SQLException;

import DATOS.AccesoDB;

// Login y registro. La clave NUNCA se guarda: se guarda SHA-256(sal + clave).
// (Para un sistema real se usaria bcrypt/argon2; SHA-256 con sal es suficiente para el curso.)
public class Seguridad {

	public static String hash(String sal, String clave) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] b = md.digest((sal + clave).getBytes(StandardCharsets.UTF_8));
			StringBuilder sb = new StringBuilder();
			for (byte x : b) sb.append(String.format("%02x", x));
			return sb.toString();
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException(e);
		}
	}

	public static String nuevaSal() {
		byte[] b = new byte[8];
		new SecureRandom().nextBytes(b);
		StringBuilder sb = new StringBuilder();
		for (byte x : b) sb.append(String.format("%02x", x));
		return sb.toString(); // 16 caracteres hexadecimales
	}

	// Devuelve el id del usuario o -1 si el correo/clave no son validos
	public static int login(String correo, String clave) throws SQLException {
		ResultSet rs = AccesoDB.cargarRs("select id_usuario, salt, clave_hash from usuarios where correo = ?", correo);
		if (!rs.next()) return -1;
		String sal = rs.getString("salt");
		String esperado = rs.getString("clave_hash");
		if (sal == null || esperado == null) return -1;
		boolean ok = MessageDigest.isEqual(hash(sal, clave).getBytes(StandardCharsets.UTF_8),
				esperado.getBytes(StandardCharsets.UTF_8));
		return ok ? rs.getInt("id_usuario") : -1;
	}

	// Devuelve null si se registro bien, o un mensaje de error
	public static String registrar(String nombre, String correo, String clave, int edad, String sexo,
			String pais, String plan, int generoFavorito) throws SQLException {
		String sal = nuevaSal();
		try {
			AccesoDB.ejecutar("insert into usuarios(nombre, correo, salt, clave_hash, edad, sexo, pais, "
					+ "plan_suscripcion, genero_favorito) values (?,?,?,?,?,?,?,?,?)",
					nombre, correo, sal, hash(sal, clave), edad, sexo, pais, plan, generoFavorito);
			return null;
		} catch (SQLException e) {
			if (e.getErrorCode() == 1062) return "Ese correo ya esta registrado.";
			throw e;
		}
	}
}
