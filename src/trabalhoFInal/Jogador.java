package trabalhoFInal;

import java.util.ArrayList;
import java.util.List;

public class Jogador extends Personagem implements Combate {
	// Composição: o jogador tem uma classe e delega a ela seus comportamentos de classe.
	private ClasseRPG classeEscolhida;
	private int xp;
	private Arma arma;
	private List<Golpe> golpes;
	private boolean defendendo;
	
	private static final int NIVEL_MAXIMO = 10;
	private static final int[] XP_TOTAL_POR_NIVEL = {
			0, 0, 30, 75, 140, 230, 340, 470, 650, 850, 1100
	};
	
	public Jogador() {
		super();
		this.xp = 0;
		this.golpes = new ArrayList<>();
	}
	
	public void selecionarClasse(ClasseRPG classe, String nome) {
		if (classe == null) {
			throw new IllegalArgumentException("A classe do jogador não pode ser nula.");
		}
		this.classeEscolhida = classe;
		this.nome = (nome == null || nome.isBlank()) ? "Aventureiro" : nome.trim();
		this.nivel = 1;
		this.vidaMaxima = (int) (100 * classe.getMultiplicadorVida());
		this.vida = this.vidaMaxima;
		this.xp = 0;
		this.defendendo = false;
		this.arma = null;
		this.golpes.clear();
		for (Golpe golpe : classe.getGolpes()) {
			// O jogador possui seus próprios objetos Golpe (composição).
			this.golpes.add(new Golpe(golpe.getNome(), golpe.getDanoBase(), golpe.getNivelNecessario()));
		}
	}
	
	@Override
	public int atacar() {
		Golpe basico = getGolpeBasico();
		if (basico == null) {
			return 0;
		}
		if (classeEscolhida instanceof Mago mago) {
			return mago.getDanoBase() + getBonusNivel() + getBonusArma();
		}
		return basico.getDanoBase() + getBonusNivel() + getBonusArma();
	}
	
	public int usarGolpe(Golpe golpe) {
		if (golpe == null || golpe.getNivelNecessario() > nivel) {
			return 0;
		}
		return golpe.getDanoBase() + getBonusNivel() + getBonusArma();
	}
	
	@Override
	public void defender() {
		this.defendendo = true;
	}
	
	public boolean getDefendendo() {
		return defendendo;
	}
	
	public void setDefendendo(boolean defendendo) {
		this.defendendo = defendendo;
	}
	
	public int getBonusNivel() {
		return (nivel - 1) * 3;
	}
	
	public int getBonusArma() {
		return arma == null ? 0 : arma.getBonusDano();
	}
	
	public Golpe getGolpeBasico() {
		if (classeEscolhida == null || classeEscolhida.getGolpes().isEmpty()) {
			return null;
		}
		return classeEscolhida.getGolpes().get(0);
	}
	
	public List<Golpe> getGolpesDesbloqueados() {
		List<Golpe> desbloqueados = new ArrayList<>();
		for (Golpe golpe : golpes) {
			if (golpe.getNivelNecessario() <= nivel) {
				desbloqueados.add(golpe);
			}
		}
		return desbloqueados;
	}
	
	public List<Golpe> getGolpes() {
		return golpes;
	}
	
	public ClasseRPG getClasseEscolhida() {
		return classeEscolhida;
	}
	
	public String getNomeClasse() {
		return classeEscolhida == null ? "Sem classe" : classeEscolhida.getNomeClasse();
	}
	
	public Arma getArma() {
		return arma;
	}
	
	public void equiparArma(Arma arma) {
		this.arma = arma;
	}
	
	public int getXp() {
		return xp;
	}
	
	public int getXpNoNivel() {
		return xp - xpTotalParaNivel(nivel);
	}
	
	public int getXpNecessarioProximoNivel() {
		if (nivel >= NIVEL_MAXIMO) {
			return 0;
		}
		return xpTotalParaNivel(nivel + 1) - xpTotalParaNivel(nivel);
	}
	
	public void ganharXp(int quantidade) {
		if (quantidade <= 0 || nivel >= NIVEL_MAXIMO) {
			return;
		}
		xp += quantidade;
		System.out.println("Você ganhou " + quantidade + " XP!");
		while (nivel < NIVEL_MAXIMO && xp >= xpTotalParaNivel(nivel + 1)) {
			subirNivel();
		}
	}
	
	private void subirNivel() {
		nivel++;
		int ganhoVida = (int) (12 * classeEscolhida.getMultiplicadorVida());
		vidaMaxima += ganhoVida;
		vida = vidaMaxima;
		
		System.out.println();
		System.out.println("*** LEVEL UP! Você alcançou o nível " + nivel + " ***");
		System.out.println("Vida máxima aumentada em " + ganhoVida + " e totalmente restaurada.");
		
		for (Golpe golpe : classeEscolhida.getGolpes()) {
			if (golpe.getNivelNecessario() == nivel) {
				System.out.println("Novo golpe desbloqueado: " + golpe.getNome() + "!");
			}
		}
	}
	
	private static int xpTotalParaNivel(int nivel) {
		int indice = Math.min(Math.max(nivel, 1), NIVEL_MAXIMO);
		return XP_TOTAL_POR_NIVEL[indice];
	}
}
