import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;

public class Game implements GameRM<Game> {

	public final static char WATER_CHAR = ' ';
	public final static char HIT_CHAR = 'X';
	public final static char MISS_CHAR = '•';
	private static final int TAMANHO = 10;

	private char[][] playerMatrix;
	private char[][] opponentMatrix;

	Game ( ) {
		char[][] player = new char[Params.DEFAULT_PLAYER_MATRIX.length][Params.DEFAULT_PLAYER_MATRIX[0].length];
		for (int i = 0; i < player.length; i++) {
			for (int j = 0; j < player[i].length; j++) {
				player[i][j] = Params.DEFAULT_PLAYER_MATRIX[i][j];
			}
		}
		char[][] opponent = new char[Params.DEFAULT_OPPONENT_MATRIX.length][Params.DEFAULT_OPPONENT_MATRIX[0].length];
		for (int i = 0; i < opponent.length; i++) {
			for (int j = 0; j < opponent[i].length; j++) {
				opponent[i][j] = Params.DEFAULT_OPPONENT_MATRIX[i][j];
			}
		}
		playerMatrix = player;
		opponentMatrix = opponent;
	}

	Game (char[][] player, char[][] opponent) {
		char[][] jogador = new char[player.length][player[0].length];
		for (int i = 0; i < jogador.length; i++) {
			for (int j = 0; j < jogador[i].length; j++) {
				jogador[i][j] = player[i][j];
			}
		}
		char[][] oponente = new char[opponent.length][opponent[0].length];
		for (int i = 0; i < oponente.length; i++) {
			for (int j = 0; j < oponente[i].length; j++) {
				oponente[i][j] = opponent[i][j];
			}
		}
		playerMatrix = jogador;
		opponentMatrix = oponente;
	}

	public char[][] getPlayerMatrix() {
		return playerMatrix;
	}

	public char[][] getOpponentMatrix() {
		return opponentMatrix;
	}

	@Override
	public String toString() {
		String jogoJogador = "Jogador: \n"; //demonstra as matrizes em string
		jogoJogador += "    ";
		for (int j = 0; j < playerMatrix[0].length; j++) {
			jogoJogador += (char) ('A' + j) + "   ";
		}
		jogoJogador += "\n";
		for (int i = 0; i < playerMatrix.length; i++) {
			for (int j = 0; j < playerMatrix[i].length; j++) {
				if (j == 0) {
					jogoJogador += (i+1) + (" | ");
				}
				jogoJogador += playerMatrix[i][j] + " | ";
			}
			jogoJogador += "\n";
		}

		String jogoOponente = "\n\nOponente: \n";
		jogoOponente += "    ";
		for (int j = 0; j < opponentMatrix[0].length; j++) {
			jogoOponente += (char) ('A' + j) + "   ";
		}
		jogoOponente += "\n";
		for (int i = 0; i < opponentMatrix.length; i++) {
			for (int j = 0; j < opponentMatrix[i].length; j++) {
				if (j == 0) {
					jogoOponente += (i+1) + (" | ");
				}
				jogoOponente += opponentMatrix[i][j] + " | ";
			}
			jogoOponente += "\n";
		}
		return jogoJogador + jogoOponente;
	}

	public void manualPlayAt(int row, int col) {
		for (int i = 0; i < opponentMatrix.length; i++) { //joga pelo que o jogador manda e depois a cpu joga auto.
			for (int j = 0; j < opponentMatrix[i].length; j++) {
				if (i == row && j == col) {
					if (opponentMatrix[row][col] == MISS_CHAR || opponentMatrix[row][col] == HIT_CHAR) {
						IO.println("Jogada já feita.");
						return;
					}
					else if (opponentMatrix[row][col] == WATER_CHAR) {
						IO.println("Jogador disparou no número " + (char) ('A' + col) + (row+1));
						opponentMatrix[row][col] = MISS_CHAR;
						computerPlay();
						return;
					}
					else if (opponentMatrix[row][col] >= '1' && opponentMatrix[row][col] <= '5') {
						IO.println("Jogador acertou no barco do oponente de número " + opponentMatrix[row][col] +
								" em " + (char) ('A' + col) + (row+1));
						opponentMatrix[row][col] = HIT_CHAR;
						computerPlay();
						return;
					}
				}
			}
		}
	}

	public void randomPlay() {
		int randomRow = (int) (Math.random() * TAMANHO); //faz uma jogada random de ambos os jogadores
		int randomCol = (int) (Math.random() * TAMANHO);
		if (opponentMatrix[randomRow][randomCol] == HIT_CHAR || opponentMatrix[randomRow][randomCol] == MISS_CHAR) {
			randomPlay();
		}
		else if (opponentMatrix[randomRow][randomCol] == WATER_CHAR) {
			IO.println("Jogador disparou no número " + (char) ('A' + randomCol) + (randomRow+1));
			opponentMatrix[randomRow][randomCol] = MISS_CHAR;
		}
		else if (opponentMatrix[randomRow][randomCol] >= '1' && opponentMatrix[randomRow][randomCol] <= '5') {
			IO.println("Jogador acertou no barco do oponente de número " + opponentMatrix[randomRow][randomCol]
					+ " em " + (char) ('A' + randomCol) + (randomRow+1));
			opponentMatrix[randomRow][randomCol] = HIT_CHAR;
		}
		computerPlay();
	}

	private void computerPlay(){
		int randomRow = (int) (Math.random() * TAMANHO); // faz a jogada da cpu
		int randomCol = (int) (Math.random() * TAMANHO);
		if (playerMatrix[randomRow][randomCol] == HIT_CHAR || playerMatrix[randomRow][randomCol] == MISS_CHAR) {
			computerPlay();
		}
		else if (playerMatrix[randomRow][randomCol] == WATER_CHAR) {
			IO.println("Oponente disparou no número " + (char) ('A' + randomCol) + (randomRow+1));
			playerMatrix[randomRow][randomCol] = MISS_CHAR;
		}
		else if (playerMatrix[randomRow][randomCol] >= '1' && playerMatrix[randomRow][randomCol] <= '5') {
			IO.println("Oponente acertou no seu barco de número " + playerMatrix[randomRow][randomCol]
					+ " em " + (char) ('A' + randomCol) + (randomRow+1));
			playerMatrix[randomRow][randomCol] = HIT_CHAR;
		}
	}


	public boolean isOver() {
		if (playerWon() || opponentWon()) { // diz se o jogo acabou
			return true;
		}
		return false;
	}

	public boolean playerWon() {
		for ( int i = 0; i < opponentMatrix.length; i++) { //diz se o jogador ganhou
			for ( int j = 0; j < opponentMatrix[i].length; j++) {
				if(opponentMatrix[i][j] >= '1' && opponentMatrix[i][j] <= '5') {
					return false;
				}
			}
		}
		return true;
	}

	public boolean opponentWon() {
		for ( int i = 0; i < playerMatrix.length; i++) { //diz se o jogador perdeu
			for ( int j = 0; j < playerMatrix[i].length; j++) {
				if(playerMatrix[i][j] >= '1' && playerMatrix[i][j] <= '5') {
					return false;
				}
			}
		}
		return true;
	}

	Game (String filename) {
		playerMatrix = new char[TAMANHO][TAMANHO];
		opponentMatrix = new char[TAMANHO][TAMANHO];
		loadFrom(filename);
	}

	private void preencherLinha(char[] destino, String linha){

	}

	public void loadFrom(String filename) {
		if (filename == null || filename.isEmpty()) {
			filename = "lastGame.txt";
		}
		try{
			Scanner scanner = new Scanner(new File(filename));
			for(int i = 0; i < 2 * TAMANHO + 1; i++) {
				String linha = scanner.nextLine();
				if(i < TAMANHO) {
					for(int j = 0; j < playerMatrix[i].length; j++) {
						if(j < linha.length()) {
							playerMatrix[i][j] = linha.charAt(j);
						} else {
							playerMatrix[i][j] = WATER_CHAR;
						}
					}
				} else if (i == TAMANHO) {
					//ignora linha
				} else {
					for(int j = 0; j < opponentMatrix[i-TAMANHO+1].length; j++) {
							if(j < linha.length()) {
								opponentMatrix[i-TAMANHO+1][j] = linha.charAt(j);
							} else {
								opponentMatrix[i-TAMANHO+1][j] = WATER_CHAR;
							}
						}
				}
			}
			scanner.close();
		}
		catch (FileNotFoundException e){
			System.err.println("Erro na leitura do ficheiro");
		}
	}

	public void save(String filename) {
		if  (filename == null || filename.isEmpty()) { // da save no lastGame.txt se nao tiver nada
			filename = "lastGame.txt";
		}
		try {
			PrintWriter writer = new PrintWriter(new File(filename)); // e no nome do ficheiro caso haja
			for(int i = 0; i < 2 * TAMANHO + 1; i++) {
				if(i < TAMANHO) {
					for(int j = 0; j < playerMatrix[i].length; j++) {
						writer.print(playerMatrix[i][j]);
					}
					writer.println();
				} else if (i == TAMANHO) {
					writer.println("----------");
				} else  {
					for(int j = 0; j < opponentMatrix[i-TAMANHO+1].length; j++) {
						writer.print(opponentMatrix[i-TAMANHO+1][j]);
					}
					writer.println();
				}
			}
			writer.close();
        }
		catch (FileNotFoundException e){
			System.err.println("Erro na escrita do ficheiro");
		}
	}

	private char[][] novoTabuleiro(){
		char[][] tabuleiro = new char[TAMANHO][TAMANHO]; //novo tabuleiro
		for (int i = 0; i < tabuleiro.length; i++) {
			for (int j = 0; j < tabuleiro[i].length; j++) {
				tabuleiro[i][j] = WATER_CHAR;
			}
		}
		return tabuleiro;
	}

	private char[][] criarPortaAvioes() {
		char[][] forma = new char[3][3]; //cria navio de 5 peças
		for (int i = 0; i < forma.length; i++) {
			for (int j = 0; j < forma[i].length; j++) {
				forma[i][j] = WATER_CHAR;
			}
		}
		int rotacao = (int) (Math.random() * 4);
		int[] colunas = { 0, 1, 2, 1 }; // colunas
		int[] linhas = { 1, 0, 1, 2 }; // linhas
		for (int i = 0; i < forma.length; i++) {
			forma[i][colunas[rotacao]] = '5'; // pintar colunas de acordo com a rotacao
		}
		for (int j = 0; j < forma[0].length; j++) {
			forma[linhas[rotacao]][j] = '5'; //pintar linhas de acordo com a mesma rotacao
		}
		return forma;
	}

	private char[][] criarReto(int tamanho, char simbolo) {
		boolean horizontal = Math.random() < 0.5; // esolhe a posicao que vao estar, se virado para cima, ou para os lados
		char[][] forma = horizontal ? new char[1][tamanho] : new char[tamanho][1];
		for (int i = 0; i < forma.length; i++) { // se for maior que 5 é false e escolhe um, e vice-versa
			for (int j = 0; j < forma[i].length; j++) {
				forma[i][j] = simbolo;
			}
		}
		return forma;
	}

	private boolean zonaLivre(char[][] tab, int linha, int coluna){
		for (int comprimento = -1; comprimento <= 1; comprimento++) { // ve se tem uma zona livre
			for (int altura = -1; altura <= 1; altura++) { // procurando por cima e por baixo
				int linha_livre = linha + comprimento; // e por um lado e outro
				int coluna_livre = coluna + altura;
				if (linha_livre >= 0 && linha_livre < tab.length && coluna_livre >= 0 && coluna_livre < tab.length
						&& tab[linha_livre][coluna_livre] != WATER_CHAR) {
					return false;
				}
			}
		}
		return true;
	}

	private boolean cabe(char[][] tab, char[][] forma, int linha, int coluna) {
		for (int i = 0; i < forma.length; i++) { //tenta ver se o navio cabe em certa linha e coluna
			for (int j = 0; j < forma[i].length; j++) {
				if (forma[i][j] != WATER_CHAR && !zonaLivre(tab, linha + i, coluna + j)) {
					return false; //se forma for diferente de WATER e não tiver zona livre dá falso
				}
			}
		}
		return true;
	}

	private void escreverForma(char[][] tab, char[][] forma, int linha, int coluna){
		for (int i = 0; i < forma.length; i++) { // poe o navio no tabuleiro em certo sitio
			for (int j = 0; j < forma[i].length; j++) {
				if (forma[i][j] != WATER_CHAR) {
					tab[linha + i][coluna + j] = forma[i][j];
				}
			}
		}
	}

	private boolean colocarForma(char[][] tab, char[][] forma) {
		for (int tentativa = 0; tentativa < 500; tentativa++) { //tenta 500 vezes colocar os navios
			int linha = (int) (Math.random() * (tab.length - forma.length + 1)); // para evitar o ciclo infinito
			int coluna = (int) (Math.random() * (tab[0].length - forma[0].length + 1));
			if (cabe(tab, forma, linha, coluna)) {
				escreverForma(tab, forma, linha, coluna);
				return true;
			}
		}
		return false;
	}

	private boolean colocarReto(char[][] tab, int tamanho, char simbolo) {
		return colocarForma(tab, criarReto(tamanho, simbolo)); //mete o navio de acordo com a sua forma
	}

	private boolean colocarNavios(char[][] tab) {
		if (!colocarForma(tab, criarPortaAvioes())) { // ve se da ou nao para colocar os navios
			return false;
		}
		int[] tamanhos = { 4, 3, 2, 2, 1, 1, 1, 1 };
		for (int i = 0; i < tamanhos.length; i++) {
			if (!colocarReto(tab, tamanhos[i], (char) ('0' + tamanhos[i]))) {
				return false;
			}
		}
		return true;
	}

	private char[][] tabuleiroAleatorio() {
		while (true) { // tenta ate todos os navios tarem colocados
			char[][] tab = novoTabuleiro();
			if (colocarNavios(tab)) {
				return tab;
			}
		}
	}

	public Game createNewGame() {
		return new Game(tabuleiroAleatorio(), tabuleiroAleatorio());
	}


	 void main(String[] args) {
		Game jogo = createNewGame();
		IO.println(jogo);
	}


}
