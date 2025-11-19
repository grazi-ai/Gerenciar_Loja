package Banco;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class BancoSetup {
	public static void main(String[] args) {

		try {
			Class.forName("org.sqlite.JDBC");
			Connection conn = DriverManager.getConnection("jdbc:sqlite:loja.db");
			Statement st = conn.createStatement();

			st.execute("""
					    CREATE TABLE IF NOT EXISTS clientes (
					        id INTEGER PRIMARY KEY AUTOINCREMENT,
					        nome TEXT NOT NULL
					    );
					""");

			st.execute("""
					    CREATE TABLE IF NOT EXISTS compras (
					        id_compra INTEGER PRIMARY KEY AUTOINCREMENT,
					        id_cliente INTEGER NOT NULL,
					        sabor TEXT,
					        quantidade INTEGER,
					        valor REAL,
					        FOREIGN KEY (id_cliente) REFERENCES clientes(id)
					    );
					""");

			System.out.println("Tabelas criadas com sucesso! (clientes e compras)");
			conn.close();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}