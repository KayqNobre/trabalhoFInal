package trabalhoFInal;

public abstract class Personagem {
	protected String nome;
	protected int vida;
	protected int nivel;
	protected int vidaMaxima;
	
	protected Personagem() {
	}
	
	protected Personagem(String nome, int vida, int nivel) {
		this.nome = nome;
		this.vida = vida;
		this.vidaMaxima = vida;
		this.nivel = nivel;
	}
	
	public void receberDano(int dano) {
		if (dano <= 0) {
			return;
		}
		vida -= dano;
		if (vida < 0) {
			vida = 0;
		}
	}
	
	public int getVida() {
		return vida;
	}
	
	public int getVidaMaxima() {
		return vidaMaxima;
	}
	
	public String getNome() {
		return nome;
	}
	
	public int getNivel() {
		return nivel;
	}
	
	public boolean estaVivo() {
		return vida > 0;
	}
	
	public void curar(int quantidade) {
		if (quantidade <= 0) {
			return;
		}
		vida = Math.min(vidaMaxima, vida + quantidade);
	}
}
