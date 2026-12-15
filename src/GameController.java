import java.util.Scanner;

public class GameController implements GameControllerRM<ColorImage> {

	private Game game;

	public GameController(Game game) {
		this.game = game;
	}

	public static final int SQUARE_SIZE = 40;
	private ColorImage criaQuadrado(Color corDeFundo, char simbolo, Color corTexto){
		ColorImage quadrado = new ColorImage(SQUARE_SIZE, SQUARE_SIZE, corDeFundo);
		String texto = String.valueOf(simbolo);
		quadrado.drawCenteredText(SQUARE_SIZE/2,SQUARE_SIZE/2,texto,SQUARE_SIZE/2,corTexto);
		return quadrado;
	}

	private final Color preto = new Color(0,0,0);
	private final Color azul = new Color(0,0,255);
	private final Color vermelho = new Color(255,0,0);
	private final ColorImage grelha = new ColorImage(10 * SQUARE_SIZE, 10 *SQUARE_SIZE);

	private ColorImage jogo(char[][] jogo){
		for(int i = 0; i < jogo.length; i++){
			for(int j = 0; j < jogo[i].length; j++) {
				ColorImage partes;
				if (jogo[i][j] == ' ') {
					partes = criaQuadrado(azul, ' ', preto);
				} else if (jogo[i][j] == '•') {
					partes = criaQuadrado(azul, '•', preto);
				} else if (jogo[i][j] == 'X') {
					partes = criaQuadrado(vermelho, 'X', preto);
				} else {
					partes = criaQuadrado(vermelho, jogo[i][j], preto);
				}
				for(int x = 0; x < SQUARE_SIZE; x++){
					for(int y = 0; y < SQUARE_SIZE; y++){
						grelha.setColor(j * SQUARE_SIZE + x, i * SQUARE_SIZE + y, partes.getColor(x,y));
					}
				}
			}
		}
		return grelha;
	}

	private ColorImage jogo(char[][] jogo, boolean esconderBarcos){
		for(int i = 0; i < jogo.length; i++){
			for(int j = 0; j < jogo[i].length; j++) {
				ColorImage partes;
				if (jogo[i][j] == ' ') {
					partes = criaQuadrado(azul, ' ', preto);
				} else if (jogo[i][j] == '•') {
					partes = criaQuadrado(azul, '•', preto);
				} else if (jogo[i][j] == 'X') {
					partes = criaQuadrado(vermelho, 'X', preto);
				} else {
					if (esconderBarcos) {
							partes = criaQuadrado(azul, ' ', preto);
					} else {
						partes = criaQuadrado(vermelho, jogo[i][j], preto);
					}
				}
				for(int x = 0; x < SQUARE_SIZE; x++){
					for(int y = 0; y < SQUARE_SIZE; y++){
						grelha.setColor(j * SQUARE_SIZE + x, i * SQUARE_SIZE + y, partes.getColor(x,y));
					}
				}
			}
		}
		return grelha;
	}

	private final Color branco = new Color(255,255,255);
	private ColorImage tabuleiroComCoordenadas(char[][] jogo, boolean esconderBarcos){
		ColorImage tabuleiro = new ColorImage(11 * SQUARE_SIZE, 11 *SQUARE_SIZE, preto);
		ColorImage grelha = jogo(jogo, esconderBarcos);
		for(int i = 0; i < 10; i++){
			String texto = String.valueOf(1 + i);
			tabuleiro.drawCenteredText(SQUARE_SIZE / 2,(i + 1) * SQUARE_SIZE + SQUARE_SIZE / 2,texto,SQUARE_SIZE/2, branco);
		}
		for(int j = 0; j < 10; j++){
			String texto = String.valueOf((char) ('A' + j));
			tabuleiro.drawCenteredText((j + 1) * SQUARE_SIZE + SQUARE_SIZE / 2,SQUARE_SIZE / 2,texto,SQUARE_SIZE/2, branco);
		}

		for(int i = 0; i < grelha.getWidth(); i++){
			for(int j = 0; j < grelha.getHeight(); j++){
				tabuleiro.setColor(i + SQUARE_SIZE, j + SQUARE_SIZE, grelha.getColor(i, j));
			}
		}
		return tabuleiro;
	}

	public ColorImage getImage() {
		ColorImage janela = new ColorImage(26 *  SQUARE_SIZE, 13 * SQUARE_SIZE, branco);
		ColorImage tabuleiroJogador = tabuleiroComCoordenadas(game.getPlayerMatrix(), false);
		ColorImage tabuleiroOponente = tabuleiroComCoordenadas(game.getOpponentMatrix(), true);
		for (int x = 0; x < tabuleiroJogador.getWidth(); x++) {
			for (int y = 0; y < tabuleiroJogador.getHeight(); y++) {
				janela.setColor(x + SQUARE_SIZE, y + SQUARE_SIZE, tabuleiroJogador.getColor(x, y));
				janela.setColor(x + tabuleiroJogador.getWidth() + 3 * SQUARE_SIZE, y + SQUARE_SIZE, tabuleiroOponente.getColor(x, y));
			}
		}
		return janela;
	}

	private void jogarCoordenada(String texto) {
		texto = texto.toUpperCase();
		if (texto.length() < 2 || texto.length() > 3) {
			throw new RuntimeException("Invalid command or coordinate ...");
		}
		int coluna = texto.charAt(0) - 'A';
		int linha;
		if (texto.length() == 2) {
			linha = texto.charAt(1) - '1';
		} else if (texto.charAt(1) == '1' && texto.charAt(2) == '0') {
			linha = 9;
		} else {
			throw new RuntimeException("Invalid command or coordinate ...");
		}
		if (coluna < 0 || coluna > 9 || linha < 0 || linha > 9) {
			throw new RuntimeException("Invalid command or coordinate ...");
		}
		game.manualPlayAt(linha, coluna);
	}

	public void commandHandler(String cmd) {
		try{
			if (cmd.trim().isEmpty()){
				game.randomPlay();
				return;
			}
			Scanner leitor = new Scanner(cmd);
			String texto = leitor.next();
			texto = texto.trim();
			if(texto.equals("random")){
				game.randomPlay();
			}else if(texto.equals("exit")){
				game.save("");
				System.exit(0);
			}else if (texto.equals("save")){
				if(leitor.hasNext()){
					texto = leitor.next();
					game.save(texto);
					IO.println("jogo salvo em " + texto);
				}else {
					game.save("");
					IO.println("jogo salvo em lastGame.txt");
				}
			}else if (texto.equals("load")){
				if (leitor.hasNext()){
					texto = leitor.next();
					game.loadFrom(texto);
					IO.println("jogo carregado de " + texto);
				}else {
				game.loadFrom("");
				IO.println("jogo carregado de lastGame.txt");
					}
			}else if (texto.equals("new")){
				game = game.createNewGame();
			}else if (texto.charAt(0) >= 'A' && texto.charAt(0) <= 'J' || texto.charAt(0) >= 'a' && texto.charAt(0) <= 'j'){
				jogarCoordenada(texto);
			}else {
				throw new Exception("Invalid command or coordinate ...");
			}
			leitor.close();
		}
		catch(Exception e) {
			System.out.println(e.getMessage());
		}
	}
}
