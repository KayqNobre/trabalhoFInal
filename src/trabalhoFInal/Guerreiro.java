package trabalhoFInal;

import java.util.List;

public class Guerreiro extends Jogador implements ClasseRPG {
	private int forca;
	
	private static final List<Golpe> GOLPES = List.of(
			new Golpe("Corte Básico", 13, 1),
			new Golpe("Investida Brutal", 21, 2),
			new Golpe("Golpe Demolidor", 33, 3),
			new Golpe("Fúria do Titã", 47, 5));
	
	public Guerreiro() {
		super();
		this.forca = 15;
		this.nome = "Guerreiro";
	}
	
	public int getForca() {
		return forca;
	}
	
	@Override
	public String getNomeClasse() {
		return "Guerreiro";
	}
	
	@Override
	public double getMultiplicadorVida() {
		return 1.3;
	}
	
	@Override
	public List<Golpe> getGolpes() {
		return GOLPES;
	}
}
