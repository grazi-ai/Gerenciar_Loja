package Polpa;

public abstract class Tipos {
	public String sabor;
	public int Quantidade;
	public double valor;

	public Tipos(String sabor, int quantidade, double valor) {
		this.sabor = sabor;
		Quantidade = quantidade;
		this.valor = valor;
	}

	public void vender(int quantVendida) {
		this.Quantidade += quantVendida;
	}

	public String getSabor() {
		return sabor;
	}

	public int getQuantidade() {
		return Quantidade;
	}

	public double getValor() {
		return Quantidade * valor;
	}

	public double getValorUnitario() {
		return valor;
	}

}
