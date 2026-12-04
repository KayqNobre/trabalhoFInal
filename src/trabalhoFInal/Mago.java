package trabalhoFInal;

import java.util.List;

public class Mago extends Jogador implements ClasseRPG {
	private int mana;
	private int danoBase;
	private int nivelMagia;
	
	private static final List<Golpe> GOLPES = List.of(
			new Golpe("Raio Arcano", 12, 1),
			new Golpe("Bola de Fogo", 20, 2),
			new Golpe("Tempestade Arcana", 32, 3),
			new Golpe("Meteoro", 46, 5));
	
	public Mago() {
		super();
		this.mana = 100;
		this.danoBase = 12;
		this.nivelMagia = 1;
		this.nome = "Mago";
	}
	
	public int getMana() {
		return mana;
	}
	
	public int getDanoBase() {
		return danoBase;
	}
	
	public int getNivelMagia() {
		return nivelMagia;
	}
	
	@Override
	public String getNomeClasse() {
		return "Mago";
	}
	
	@Override
	public double getMultiplicadorVida() {
		return 0.85;
	}
	
	@Override
	public List<Golpe> getGolpes() {
		return GOLPES;
	}
}
