package trabalhoFInal;

import java.util.List;

public class Arqueiro extends Jogador implements ClasseRPG {
	private int precisao;
	
	private static final List<Golpe> GOLPES = List.of(
			new Golpe("Flecha Certeira", 13, 1),
			new Golpe("Tiro Duplo", 21, 2),
			new Golpe("Chuva de Flechas", 33, 3),
			new Golpe("Flecha Fantasma", 47, 5));
	
	public Arqueiro() {
		super();
		this.precisao = 80;
		this.nome = "Arqueiro";
	}
	
	public int getPrecisao() {
		return precisao;
	}
	
	@Override
	public String getNomeClasse() {
		return "Arqueiro";
	}
	
	@Override
	public double getMultiplicadorVida() {
		return 1.0;
	}
	
	@Override
	public List<Golpe> getGolpes() {
		return GOLPES;
	}
}
