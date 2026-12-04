package trabalhoFInal;

public class Golpe {
	private String nome;
	private int danoBase;
	private int nivelNecessario;
	
	public Golpe(String nome, int danoBase, int nivelNecessario) {
		this.nome = nome;
		this.danoBase = danoBase;
		this.nivelNecessario = nivelNecessario;
	}
	
	public String getNome() {
		return nome;
	}
	
	public int getDanoBase() {
		return danoBase;
	}
	
	public int getNivelNecessario() {
		return nivelNecessario;
	}
	
	@Override
	public String toString() {
		return nome + " (dano " + danoBase + ", nível " + nivelNecessario + ")";
	}
}
