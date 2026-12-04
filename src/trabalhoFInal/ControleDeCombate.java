package trabalhoFInal;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ControleDeCombate {
	private ControleDeCombate() {
	}
	
	private static Jogador jogadorAtual;
	private static boolean combateAbandonado;
	private static boolean avisoAlvoExibido;
	private static final Random RANDOM = new Random();
	
	public static void definirJogador(Jogador jogador) {
		jogadorAtual = jogador;
	}
	
	public static boolean isCombateAbandonado() {
		return combateAbandonado;
	}
	
	public static void avisarAlvoSelecionado() {
		if (!avisoAlvoExibido) {
			System.out.println("[Mago] Todos os alvos já estão selecionados para o ataque em área!");
			avisoAlvoExibido = true;
		}
	}
	
	public static void iniciarCombate(Inimigo inimigo) {
		if (inimigo == null) {
			return;
		}
		iniciarCombate(List.of(inimigo));
	}
	
	public static void iniciarCombate(List<Inimigo> inimigos) {
		if (jogadorAtual == null) {
			jogadorAtual = MaquinaDeEstados.getJogador();
		}
		if (jogadorAtual == null || inimigos == null || inimigos.isEmpty()) {
			System.out.println("Não há combatentes para iniciar o combate.");
			return;
		}
		
		combateAbandonado = false;
		avisoAlvoExibido = false;
		System.out.println();
		System.out.println("================ COMBATE ================");
		mostrarSituacao(inimigos);
		
		while (jogadorAtual.estaVivo() && existeVivo(inimigos) && !combateAbandonado) {
			turnoJogador(inimigos);
			if (!jogadorAtual.estaVivo() || !existeVivo(inimigos) || combateAbandonado) {
				break;
			}
			turnoInimigos(inimigos);
			jogadorAtual.setDefendendo(false);
			if (existeVivo(inimigos) && jogadorAtual.estaVivo()) {
				mostrarSituacao(inimigos);
			}
		}
		
		if (combateAbandonado) {
			System.out.println();
			System.out.println("Você abandonou o combate.");
			return;
		}
		
		if (jogadorAtual.estaVivo()) {
			int xpGanho = 0;
			for (Inimigo inimigo : inimigos) {
				if (!inimigo.estaVivo()) {
					xpGanho += inimigo.getXpConcedido();
				}
			}
			if (xpGanho > 0) {
				jogadorAtual.ganharXp(xpGanho);
			}
			System.out.println();
			System.out.println("*** VITÓRIA! Todos os inimigos foram derrotados. ***");
		} else {
			System.out.println();
			System.out.println("*** DERROTA... " + jogadorAtual.getNome() + " não resistiu. ***");
		}
	}
	
	private static void turnoJogador(List<Inimigo> inimigos) {
		boolean acaoRealizada = false;
		while (!acaoRealizada && jogadorAtual.estaVivo() && existeVivo(inimigos) && !combateAbandonado) {
			System.out.print("\nAção (atacar / golpe / defender / status / ajuda): ");
			String comando = lerLinha().trim().toLowerCase();
			
			switch (comando) {
				case "atacar", "a" -> {
					executarAtaque(null, inimigos);
					acaoRealizada = true;
				}
				case "golpe", "g" -> {
					Golpe golpe = escolherGolpe();
					if (golpe != null) {
						executarAtaque(golpe, inimigos);
						acaoRealizada = true;
					}
				}
				case "defender", "d" -> {
					jogadorAtual.defender();
					System.out.println(jogadorAtual.getNome() + " assume uma postura defensiva.");
					acaoRealizada = true;
				}
				case "status", "s" -> mostrarStatusJogador();
				case "ajuda", "?", "help" -> mostrarAjuda();
				case "sair" -> {
					System.out.println(jogadorAtual.getNome() + " abandona o combate.");
					combateAbandonado = true;
					acaoRealizada = true;
				}
				case "" -> System.out.println("Digite um comando.");
				default -> System.out.println("Comando desconhecido. Digite 'ajuda' para ver as opções.");
			}
		}
	}
	
	private static void executarAtaque(Golpe golpe, List<Inimigo> inimigos) {
		Golpe usado = (golpe == null) ? jogadorAtual.getGolpeBasico() : golpe;
		if (usado == null) {
			System.out.println("Nenhum golpe disponível.");
			return;
		}
		
		int danoTotal = (golpe == null) ? jogadorAtual.atacar() : jogadorAtual.usarGolpe(golpe);
		int danoBase = usado.getDanoBase();
		
		if (jogadorAtual.getClasseEscolhida() instanceof Mago) {
			avisarAlvoSelecionado();
			for (Inimigo alvo : inimigos) {
				if (alvo.estaVivo()) {
					aplicarDano(alvo, usado, danoTotal, danoBase);
				}
			}
		} else {
			Inimigo alvo = escolherAlvo(inimigos);
			if (alvo != null) {
				aplicarDano(alvo, usado, danoTotal, danoBase);
			}
		}
	}
	
	private static void aplicarDano(Inimigo alvo, Golpe golpe, int danoTotal, int danoBase) {
		int dano = danoTotal;
		if (alvo.getDefendendo()) {
			dano = danoBase;
			alvo.setDefendendo(false);
			System.out.println(alvo.getNome() + " estava defendendo: recebe apenas o dano base.");
		}
		
		alvo.receberDano(dano);
		System.out.println(jogadorAtual.getNome() + " usa " + golpe.getNome()
				+ " em " + alvo.getNome() + " e causa " + dano + " de dano!");
		
		if (!alvo.estaVivo()) {
			System.out.println(alvo.getNome() + " foi derrotado!");
		}
	}
	
	private static Inimigo escolherAlvo(List<Inimigo> inimigos) {
		List<Inimigo> vivos = listarVivos(inimigos);
		if (vivos.isEmpty()) {
			return null;
		}
		if (vivos.size() == 1) {
			return vivos.get(0);
		}
		
		System.out.println("Escolha o alvo:");
		for (int i = 0; i < vivos.size(); i++) {
			Inimigo inimigo = vivos.get(i);
			System.out.println("  " + (i + 1) + " - " + inimigo.getNome()
					+ " (" + inimigo.getVida() + "/" + inimigo.getVidaMaxima() + ")");
		}
		
		while (true) {
			System.out.print("Alvo> ");
			String entrada = lerLinha().trim();
			if (entrada.equalsIgnoreCase("sair")) {
				System.out.println(jogadorAtual.getNome() + " abandona o combate.");
				combateAbandonado = true;
				return null;
			}
			if (entrada.isEmpty()) {
				return vivos.get(0);
			}
			try {
				int indice = Integer.parseInt(entrada) - 1;
				if (indice >= 0 && indice < vivos.size()) {
					return vivos.get(indice);
				}
			} catch (NumberFormatException e) {
				// Entrada inválida: pede novamente.
			}
			System.out.println("Alvo inválido. Escolha um número entre 1 e " + vivos.size() + ".");
		}
	}
	
	private static Golpe escolherGolpe() {
		List<Golpe> desbloqueados = jogadorAtual.getGolpesDesbloqueados();
		if (desbloqueados.isEmpty()) {
			System.out.println("Você ainda não tem golpes desbloqueados.");
			return null;
		}
		
		System.out.println("Golpes disponíveis:");
		for (int i = 0; i < desbloqueados.size(); i++) {
			Golpe golpe = desbloqueados.get(i);
			System.out.println("  " + (i + 1) + " - " + golpe.getNome()
					+ " (dano base " + golpe.getDanoBase() + ")");
		}
		if (jogadorAtual.getClasseEscolhida() instanceof Mago) {
			System.out.println("  (Golpes do Mago atingem todos os inimigos.)");
		}
		
		while (true) {
			System.out.print("Golpe> ");
			String entrada = lerLinha().trim();
			if (entrada.equalsIgnoreCase("sair")) {
				System.out.println(jogadorAtual.getNome() + " abandona o combate.");
				combateAbandonado = true;
				return null;
			}
			if (entrada.isEmpty()) {
				return null;
			}
			try {
				int indice = Integer.parseInt(entrada) - 1;
				if (indice >= 0 && indice < desbloqueados.size()) {
					return desbloqueados.get(indice);
				}
			} catch (NumberFormatException e) {
				// Entrada inválida: pede novamente.
			}
			System.out.println("Golpe inválido. Escolha um número entre 1 e " + desbloqueados.size() + ".");
		}
	}
	
	private static void turnoInimigos(List<Inimigo> inimigos) {
		System.out.println("\n--- Turno dos inimigos ---");
		for (Inimigo inimigo : inimigos) {
			if (!inimigo.estaVivo() || !jogadorAtual.estaVivo()) {
				continue;
			}
			
			if (inimigo.getDefendendo()) {
				inimigo.setDefendendo(false);
			}
			
			if (RANDOM.nextInt(100) < 25) {
				inimigo.defender();
				System.out.println(inimigo.getNome() + " assume postura defensiva.");
			} else {
				int dano = inimigo.atacar();
				boolean defendeu = jogadorAtual.getDefendendo();
				if (defendeu) {
					dano = (int) Math.ceil(dano / 2.0);
				}
				jogadorAtual.receberDano(dano);
				System.out.println(inimigo.getNome() + " ataca e causa " + dano + " de dano"
						+ (defendeu ? " (reduzido pela sua defesa)" : "") + ".");
				if (!jogadorAtual.estaVivo()) {
					System.out.println(jogadorAtual.getNome() + " caiu em combate...");
					break;
				}
			}
		}
	}
	
	private static void mostrarSituacao(List<Inimigo> inimigos) {
		System.out.println();
		System.out.println("--- Inimigos ---");
		for (Inimigo inimigo : inimigos) {
			if (inimigo.estaVivo()) {
				System.out.println("  " + inimigo.getNome() + ": " + inimigo.getVida()
						+ "/" + inimigo.getVidaMaxima()
						+ (inimigo.getDefendendo() ? " [DEFENDENDO]" : ""));
			} else {
				System.out.println("  " + inimigo.getNome() + ": derrotado");
			}
		}
		System.out.println();
		System.out.println(jogadorAtual.getNome() + " (" + jogadorAtual.getNomeClasse() + ")"
				+ " - Vida: " + jogadorAtual.getVida() + "/" + jogadorAtual.getVidaMaxima()
				+ " | Nível: " + jogadorAtual.getNivel()
				+ (jogadorAtual.getDefendendo() ? " [DEFENDENDO]" : ""));
	}
	
	private static void mostrarStatusJogador() {
		System.out.println();
		System.out.println("========== STATUS ==========");
		System.out.println("Nome: " + jogadorAtual.getNome());
		System.out.println("Classe: " + jogadorAtual.getNomeClasse());
		System.out.println("Nível: " + jogadorAtual.getNivel());
		if (jogadorAtual.getNivel() >= 10) {
			System.out.println("XP: " + jogadorAtual.getXp() + " (nível máximo)");
		} else {
			System.out.println("XP: " + jogadorAtual.getXpNoNivel() + "/"
					+ jogadorAtual.getXpNecessarioProximoNivel());
		}
		System.out.println("Vida: " + jogadorAtual.getVida() + "/" + jogadorAtual.getVidaMaxima());
		if (jogadorAtual.getClasseEscolhida() instanceof Guerreiro guerreiro) {
			System.out.println("Força: " + guerreiro.getForca());
		} else if (jogadorAtual.getClasseEscolhida() instanceof Mago mago) {
			System.out.println("Mana: " + mago.getMana() + " | Nível de magia: " + mago.getNivelMagia());
		} else if (jogadorAtual.getClasseEscolhida() instanceof Arqueiro arqueiro) {
			System.out.println("Precisão: " + arqueiro.getPrecisao());
		}
		System.out.println("Arma: " + (jogadorAtual.getArma() == null ? "nenhuma" : jogadorAtual.getArma()));
		System.out.println("Bônus de nível no dano: +" + jogadorAtual.getBonusNivel());
		System.out.println("Golpes desbloqueados:");
		for (Golpe golpe : jogadorAtual.getGolpesDesbloqueados()) {
			System.out.println("  - " + golpe);
		}
	}
	
	private static void mostrarAjuda() {
		System.out.println();
		System.out.println("========== AJUDA ==========");
		System.out.println("atacar   - usa o golpe básico da sua classe.");
		System.out.println("golpe    - escolhe um golpe desbloqueado.");
		System.out.println("defender - reduz pela metade o dano recebido neste turno.");
		System.out.println("status   - mostra seus atributos e golpes.");
		System.out.println("ajuda    - mostra esta lista de comandos.");
		System.out.println("sair     - abandona o combate (encerra a aventura).");
	}
	
	private static boolean existeVivo(List<Inimigo> inimigos) {
		for (Inimigo inimigo : inimigos) {
			if (inimigo.estaVivo()) {
				return true;
			}
		}
		return false;
	}
	
	private static List<Inimigo> listarVivos(List<Inimigo> inimigos) {
		List<Inimigo> vivos = new ArrayList<>();
		for (Inimigo inimigo : inimigos) {
			if (inimigo.estaVivo()) {
				vivos.add(inimigo);
			}
		}
		return vivos;
	}
	
	private static String lerLinha() {
		if (!MaquinaDeEstados.getScanner().hasNextLine()) {
			return "sair";
		}
		return MaquinaDeEstados.getScanner().nextLine();
	}
}
