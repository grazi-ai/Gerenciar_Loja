package Banco;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.PreparedStatement;

public class ConsultasBD {

	// RELATÓRIO GERAL
	public static void listarVendas() {
		try {
			Connection conn = Conexao.conectar();
			Statement st = conn.createStatement();

			ResultSet rs = st.executeQuery("""
					    SELECT
					        c.sabor,
					        c.quantidade,
					        c.valor,
					        cli.nome AS nome_cliente
					    FROM compras c
					    JOIN clientes cli ON c.id_cliente = cli.id
					""");

			System.out.println("\n===== RELATÓRIO GERAL DE VENDAS =====\n");

			boolean encontrouDados = false;

			while (rs.next()) {
				encontrouDados = true;

				String cliente = rs.getString("nome_cliente");
				String sabor = rs.getString("sabor");
				int quantidade = rs.getInt("quantidade");
				double valor = rs.getDouble("valor");

				System.out.println("Cliente: " + cliente);
				System.out.println("Sabor: " + sabor);
				System.out.println("Quantidade: " + quantidade);
				System.out.println("Total: R$" + String.format("%.2f", valor));
				System.out.println("----------------------------------");
			}

			if (!encontrouDados) {
				System.out.println("Nenhuma venda registrada até o momento.");
			}

			conn.close();

		} catch (Exception e) {
			System.err.println("Erro ao listar vendas:");
			e.printStackTrace();
		}
	}

	public static void buscarPorCliente(String nome) {

		try {
			Connection conn = Conexao.conectar();

			// 1. Busca o ID do cliente (usando o nome)
			PreparedStatement psCliente = conn.prepareStatement("SELECT id FROM clientes WHERE nome = ?");
			psCliente.setString(1, nome);
			ResultSet rsCliente = psCliente.executeQuery();

			if (!rsCliente.next()) {
				System.out.println("\n===== CLIENTE " + nome + " NÃO ENCONTRADO! =====\n");
				conn.close();
				return;
			}

			int idCliente = rsCliente.getInt("id");

			// 2. Busca as compras usando o ID do cliente
			PreparedStatement ps = conn
					.prepareStatement("SELECT sabor, quantidade, valor FROM compras WHERE id_cliente = ?");
			ps.setInt(1, idCliente);

			ResultSet rs = ps.executeQuery();

			System.out.println("\n===== RELATÓRIO DO CLIENTE: " + nome + " =====\n");

			boolean encontrouDados = false;

			while (rs.next()) {
				encontrouDados = true;
				System.out.println("Sabor: " + rs.getString("sabor"));
				System.out.println("Quantidade: " + rs.getInt("quantidade"));
				System.out.println("Total: R$" + String.format("%.2f", rs.getDouble("valor")));
				System.out.println("----------------------------------");
			}

			if (!encontrouDados) {
				System.out.println("Nenhuma compra encontrada para este cliente.");
			}

			conn.close();

		} catch (Exception e) {
			System.err.println("Erro ao buscar por cliente:");
			e.printStackTrace();
		}
	}
}
