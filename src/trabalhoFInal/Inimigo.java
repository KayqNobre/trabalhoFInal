package trabalhoFInal;

import java.util.Random;

public class Inimigo extends Personagem implements Combate {
	private int xpConcedido;
	private boolean defendendo;
	private int danoAtaque;
	
	private static final Random RANDOM = new Random();
	
	public Inimigo(String nome, int vida, int danoAtaque, int xpConcedido) {
		super(nome, vida, 1);
		this.danoAtaque = danoAtaque;
		this.xpConcedido = xpConcedido;
	}
	
	@Override
	public void receberDano(int dano) {
		super.receberDano(dano);
	}
	
	@Override
	public int getVida() {
		return super.getVida();
	}
	
	public boolean getDefendendo() {
		return defendendo;
	}
	
	public void setDefendendo(boolean defendendo) {
		this.defendendo = defendendo;
	}
	
	@Override
	public int atacar() {
		return danoAtaque + RANDOM.nextInt(3);
	}
	
	@Override
	public void defender() {
		this.defendendo = true;
	}
	
	public int getXpConcedido() {
		return xpConcedido;
	}
	
	public int getDanoAtaque() {
		return danoAtaque;
	}
}
