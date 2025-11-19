package Polpa;

import java.util.ArrayList;

import java.util.Scanner;
import java.sql.Connection;
import java.sql.Statement;

import Banco.Conexao;
import Banco.ConsultasBD; 

public class aplicacao {

	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		int opcaoMenuPrincipal;

		do {
			System.out.println("\n--- MENU PRINCIPAL ---");
			System.out.println("1- Iniciar Nova Venda");
			System.out.println("2- Visualizar Relatórios");
			System.out.println("3- Sair da Aplicação");
			System.out.print("Qual opção? ");

			if (sc.hasNextInt()) {
				opcaoMenuPrincipal = sc.nextInt();
				sc.nextLine();
			} else {
				System.out.println("Opção inválida. Digite um número.");
				sc.next(); // Consome a entrada inválida
				opcaoMenuPrincipal = -1; // Garante que o loop continue
				continue;
			}

			switch (opcaoMenuPrincipal) {
			case 1:
				processarVenda(sc);
				break;
			case 2:
				mostrarRelatorio(sc);
				break;
			case 3:
				System.out.println("Encerrando a aplicação.");
				break;
			default:
				System.out.println("Opção inválida. Tente novamente.");
			}
		} while (opcaoMenuPrincipal != 0);

		sc.close();
	}

	// -------------------- LÓGICA DE VENDA --------------------
	public static void processarVenda(Scanner sc) {
		ArrayList<Tipos> compras = new ArrayList<>();

		morango Morango = new morango();
		acai Acai = new acai();
		caja Caja = new caja();
		manga Manga = new manga();

		int opcao;

		System.out.print("Nome do cliente: ");
		String nomeCliente = sc.nextLine();
		System.out.println();

		do {
			System.out.println("-- MENU --");
			System.out.println("1- Morango");
			System.out.println("2- Açaí");
			System.out.println("3- Caja");
			System.out.println("4- Manga");
			System.out.println("5- Finalizar compra");
			System.out.print("Qual opção? ");

			if (sc.hasNextInt()) {
				opcao = sc.nextInt();
			} else {
				System.out.println("Opção inválida.");
				sc.next();
				opcao = 0;
				continue;
			}

			if (opcao != 5) {
				System.out.println();
				System.out.print("Qual a quantidade desejada? ");
				int qtd = sc.nextInt();
				sc.nextLine();

				switch (opcao) {
				case 1:
					Morango.vender(qtd);
					break;
				case 2:
					Acai.vender(qtd);
					break;
				case 3:
					Caja.vender(qtd);
					break;
				case 4:
					Manga.vender(qtd);
					break;
				default:
					System.out.println("Opção inválida");
				}

				System.out.println("Adicionado ao pedido!\n");
			}

		} while (opcao != 5);

		sc.nextLine();

		if (Morango.getQuantidade() > 0)
			compras.add(Morango);
		if (Acai.getQuantidade() > 0)
			compras.add(Acai);
		if (Caja.getQuantidade() > 0)
			compras.add(Caja);
		if (Manga.getQuantidade() > 0)
			compras.add(Manga);

		double totalPedido = 0;

		System.out.println("\n----- COMPRA DE " + nomeCliente + " -----");

		for (int i = 0; i < compras.size(); i++) {
			Tipos t = compras.get(i);

			System.out.println(
					"\nSabor: " + t.getSabor() + "\nQuantidade: " + t.getQuantidade() + "\nValor: R$ " + t.getValor());

			totalPedido += t.getValor();
		}

		System.out.println("\nTotal a pagar: R$ " + totalPedido);

		// ---- SALVAR NO BANCO ----
		int idCliente = salvarCliente(nomeCliente);
		if (idCliente != -1) {
			salvarCompras(idCliente, compras);
			System.out.println("\nDados salvos no banco!");
		} else {
			System.out.println("\nERRO: Não foi possível salvar o cliente, compra não registrada.");
		}
	}

	// -------------------- NOVO: VISUALIZAR RELATÓRIO --------------------

	public static void mostrarRelatorio(Scanner sc) {
		int opcao;

		do {
			System.out.println("\n----- OPÇÕES DE RELATÓRIO -----");
			System.out.println("1- Relatório Geral de Vendas");
			System.out.println("2- Buscar Vendas por Cliente");
			System.out.println("3- Voltar ao Menu Principal");
			System.out.print("Qual opção? ");

			String linha = sc.nextLine();

			try {
				opcao = Integer.parseInt(linha.trim());
			} catch (NumberFormatException e) {
				System.out.println("Opção inválida. Digite um número.");
				opcao = 0;
				continue;
			}

			switch (opcao) {
			case 1:
				Banco.ConsultasBD.listarVendas();
				break;
			case 2:
				System.out.print("Digite o nome do cliente: ");
				String nomeBusca = sc.nextLine().trim();

				if (nomeBusca.isEmpty()) {
					System.out.println("Nome do cliente não pode ser vazio.");
					break;
				}
				Banco.ConsultasBD.buscarPorCliente(nomeBusca);
				break;

			}
		} while (opcao != 3);
	}

	// -------------------- SALVAR CLIENTE --------------------
	public static int salvarCliente(String nome) {
		int idGerado = -1;

		try (Connection conn = Conexao.conectar()) {
			var sql = "INSERT INTO clientes (nome) VALUES (?)";
			var ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

			ps.setString(1, nome);
			ps.executeUpdate();

			var rs = ps.getGeneratedKeys();
			if (rs.next()) {
				idGerado = rs.getInt(1);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return idGerado;
	}

	// -------------------- SALVAR COMPRAS --------------------
	public static void salvarCompras(int idCliente, ArrayList<Tipos> lista) {

		try (Connection conn = Conexao.conectar()) {
			var sql = "INSERT INTO compras (id_cliente, sabor, quantidade, valor) VALUES (?,?,?,?)";
			var ps = conn.prepareStatement(sql);

			for (Tipos t : lista) {
				ps.setInt(1, idCliente);
				ps.setString(2, t.getSabor());
				ps.setInt(3, t.getQuantidade());
				ps.setDouble(4, t.getValor());
				ps.executeUpdate();
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}