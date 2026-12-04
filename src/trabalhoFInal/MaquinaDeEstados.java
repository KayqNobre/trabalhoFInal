package trabalhoFInal;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MaquinaDeEstados {
	private MaquinaDeEstados() {
	}
	
	public static boolean jogadorVivo;
	public static boolean fimDeJogo;
	
	private static Jogador jogador;
	private static boolean vitoria;
	private static final Scanner SCANNER = new Scanner(System.in);
	
	public static void iniciarJogo(String nome) {
		fimDeJogo = false;
		jogadorVivo = true;
		vitoria = false;
		jogador = new Jogador();
		
		System.out.println("==========================================");
		System.out.println("       SOMBRAS DO REINO PERDIDO");
		System.out.println("==========================================");
		System.out.println("Um RPG de texto jogado no terminal.");
		System.out.println();
		
		if (nome == null || nome.isBlank()) {
			System.out.print("Digite o nome do seu personagem: ");
			nome = lerLinha().trim();
		}
		if (nome.isBlank()) {
			nome = "Aventureiro";
		}
		
		ClasseRPG classe = escolherClasse();
		if (classe == null) {
			System.out.println("Nenhuma classe foi escolhida. Encerrando a aventura.");
			finalizarJogo();
			return;
		}
		
		jogador.selecionarClasse(classe, nome);
		equiparArmaInicial(classe);
		
		System.out.println();
		System.out.println("Bem-vindo, " + jogador.getNome() + ", o " + jogador.getNomeClasse() + "!");
		System.out.println("Vida: " + jogador.getVida() + "/" + jogador.getVidaMaxima());
		System.out.println("Arma inicial: " + jogador.getArma());
		System.out.println();
		System.out.println("Sua jornada começa agora. Derrote todos os inimigos e salve o reino!");
		mostrarAjuda();
		
		List<Encontro> encontros = criarEncontros();
		
		for (int i = 0; i < encontros.size(); i++) {
			if (!jogador.estaVivo() || fimDeJogo) {
				break;
			}
			
			Encontro encontro = encontros.get(i);
			System.out.println();
			System.out.println("### " + encontro.titulo() + " (" + (i + 1) + "/" + encontros.size() + ") ###");
			System.out.print("Inimigos: ");
			for (int j = 0; j < encontro.inimigos().size(); j++) {
				if (j > 0) {
					System.out.print(", ");
				}
				System.out.print(encontro.inimigos().get(j).getNome());
			}
			System.out.println();
			
			if (!menuEntreEncontros()) {
				System.out.println("Você encerrou a aventura antes do próximo combate.");
				finalizarJogo();
				return;
			}
			
			ControleDeCombate.definirJogador(jogador);
			if (encontro.inimigos().size() == 1) {
				ControleDeCombate.iniciarCombate(encontro.inimigos().get(0));
			} else {
				ControleDeCombate.iniciarCombate(encontro.inimigos());
			}
			jogadorVivo = jogador.estaVivo();
			
			if (ControleDeCombate.isCombateAbandonado()) {
				System.out.println("Você encerrou a aventura.");
				finalizarJogo();
				return;
			}
			
			if (!jogadorVivo) {
				finalizarJogo();
				return;
			}
			
			if (i < encontros.size() - 1) {
				int vidaAntes = jogador.getVida();
				int cura = Math.max(1, jogador.getVidaMaxima() / 5);
				jogador.curar(cura);
				int vidaRecuperada = jogador.getVida() - vidaAntes;
				if (vidaRecuperada > 0) {
					System.out.println("Você recupera " + vidaRecuperada + " de vida antes de seguir viagem.");
				} else {
					System.out.println("Sua vida já está cheia.");
				}
			}
		}
		
		vitoria = jogador.estaVivo();
		jogadorVivo = jogador.estaVivo();
		finalizarJogo();
	}
	
	public static void finalizarJogo() {
		fimDeJogo = true;
		jogadorVivo = jogador != null && jogador.estaVivo();
		
		System.out.println();
		System.out.println("==========================================");
		System.out.println("               FIM DE JOGO");
		System.out.println("==========================================");
		
		if (jogador == null || jogador.getClasseEscolhida() == null) {
			System.out.println("A aventura terminou antes de começar.");
			return;
		}
		
		if (!jogadorVivo) {
			System.out.println("Você foi derrotado. O reino continuará nas sombras...");
		} else if (vitoria) {
			System.out.println("Parabéns! Você derrotou o Dragão Ancião e salvou o reino!");
		} else {
			System.out.println("Você encerrou a jornada.");
		}
		
		System.out.println();
		System.out.println("Nome: " + jogador.getNome());
		System.out.println("Classe: " + jogador.getNomeClasse());
		System.out.println("Nível: " + jogador.getNivel());
		System.out.println("XP total: " + jogador.getXp());
		System.out.println("Vida final: " + jogador.getVida() + "/" + jogador.getVidaMaxima());
	}
	
	public static Scanner getScanner() {
		return SCANNER;
	}
	
	public static Jogador getJogador() {
		return jogador;
	}
	
	private static ClasseRPG escolherClasse() {
		System.out.println("Escolha sua classe inicial:");
		System.out.println("  1 - Guerreiro (vida alta, dano equilibrado)");
		System.out.println("  2 - Mago (ataques em área, vida menor)");
		System.out.println("  3 - Arqueiro (vida e dano equilibrados)");
		
		while (true) {
			System.out.print("Classe> ");
			String entrada = lerLinha().trim().toLowerCase();
			switch (entrada) {
				case "1", "guerreiro" -> {
					return new Guerreiro();
				}
				case "2", "mago" -> {
					return new Mago();
				}
				case "3", "arqueiro" -> {
					return new Arqueiro();
				}
				case "sair" -> {
					return null;
				}
				default -> System.out.println("Opção inválida. Digite 1, 2 ou 3.");
			}
		}
	}
	
	private static void equiparArmaInicial(ClasseRPG classe) {
		if (classe instanceof Guerreiro) {
			jogador.equiparArma(new Arma("Espada de Ferro", 3));
		} else if (classe instanceof Mago) {
			jogador.equiparArma(new Arma("Cajado de Carvalho", 2));
		} else {
			jogador.equiparArma(new Arma("Arco Longo", 2));
		}
	}
	
	private static boolean menuEntreEncontros() {
		while (true) {
			System.out.print("[Enter] continuar | status | ajuda | sair\n> ");
			String comando = lerLinha().trim().toLowerCase();
			switch (comando) {
				case "", "continuar", "c" -> {
					return true;
				}
				case "status", "s" -> mostrarStatus();
				case "ajuda", "?", "help" -> mostrarAjuda();
				case "sair" -> {
					return false;
				}
				default -> System.out.println("Comando inválido.");
			}
		}
	}
	
	private static void mostrarStatus() {
		System.out.println();
		System.out.println("========== STATUS ==========");
		System.out.println("Nome: " + jogador.getNome());
		System.out.println("Classe: " + jogador.getNomeClasse());
		System.out.println("Nível: " + jogador.getNivel());
		if (jogador.getNivel() >= 10) {
			System.out.println("XP: " + jogador.getXp() + " (nível máximo)");
		} else {
			System.out.println("XP: " + jogador.getXpNoNivel() + "/" + jogador.getXpNecessarioProximoNivel());
		}
		System.out.println("Vida: " + jogador.getVida() + "/" + jogador.getVidaMaxima());
		if (jogador.getClasseEscolhida() instanceof Guerreiro guerreiro) {
			System.out.println("Força: " + guerreiro.getForca());
		} else if (jogador.getClasseEscolhida() instanceof Mago mago) {
			System.out.println("Mana: " + mago.getMana() + " | Nível de magia: " + mago.getNivelMagia());
		} else if (jogador.getClasseEscolhida() instanceof Arqueiro arqueiro) {
			System.out.println("Precisão: " + arqueiro.getPrecisao());
		}
		System.out.println("Arma: " + (jogador.getArma() == null ? "nenhuma" : jogador.getArma()));
		System.out.println("Bônus de nível no dano: +" + jogador.getBonusNivel());
		System.out.println("Golpes desbloqueados:");
		for (Golpe golpe : jogador.getGolpesDesbloqueados()) {
			System.out.println("  - " + golpe);
		}
	}
	
	private static void mostrarAjuda() {
		System.out.println();
		System.out.println("========== COMANDOS ==========");
		System.out.println("Durante a exploração:");
		System.out.println("  [Enter]  - seguir para o próximo encontro");
		System.out.println("  status   - ver seus atributos");
		System.out.println("  ajuda    - mostrar esta lista");
		System.out.println("  sair     - encerrar a aventura");
		System.out.println("Durante o combate:");
		System.out.println("  atacar   - usar o golpe básico da classe");
		System.out.println("  golpe    - escolher um golpe desbloqueado");
		System.out.println("  defender - reduzir pela metade o dano recebido no turno");
		System.out.println("  status / ajuda / sair");
	}
	
	private static List<Encontro> criarEncontros() {
		List<Encontro> encontros = new ArrayList<>();
		
		encontros.add(new Encontro("Floresta dos Goblins", List.of(
				new Inimigo("Goblin Batedor", 28, 5, 18),
				new Inimigo("Goblin Guerreiro", 30, 6, 18))));
		
		encontros.add(new Encontro("Trilha Sombria", List.of(
				new Inimigo("Lobo Sombrio", 42, 7, 28),
				new Inimigo("Morcego Gigante", 24, 4, 14))));
		
		encontros.add(new Encontro("Ruínas Amaldiçoadas", List.of(
				new Inimigo("Esqueleto", 55, 9, 35),
				new Inimigo("Zumbi", 50, 8, 30))));
		
		encontros.add(new Encontro("Fortaleza dos Orcs", List.of(
				new Inimigo("Orc", 80, 12, 50),
				new Inimigo("Ogro", 100, 14, 60))));
		
		encontros.add(new Encontro("Covil do Dragão", List.of(
				new Inimigo("Dragão Ancião", 180, 20, 150))));
		
		return encontros;
	}
	
	private static String lerLinha() {
		if (!SCANNER.hasNextLine()) {
			return "sair";
		}
		return SCANNER.nextLine();
	}
	
	private record Encontro(String titulo, List<Inimigo> inimigos) {
	}
	
	public static void main(String[] args) {
		String nome = args.length == 0 ? null : String.join(" ", args);
		iniciarJogo(nome);
		SCANNER.close();
	}
}
