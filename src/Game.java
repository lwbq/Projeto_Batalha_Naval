import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;

public class Game implements GameRM<Game> {

	public final static char WATER_CHAR = ' ';
	public final static char HIT_CHAR = 'X';
	public final static char MISS_CHAR = '•';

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
		String JogoJogador = "Jogador: \n";
		JogoJogador += "    ";
		for (int j = 0; j < playerMatrix[0].length; j++) {
			JogoJogador += (char) ('A' + j) + "   ";
		}
		JogoJogador += "\n";
		for (int i = 0; i < playerMatrix.length; i++) {
			for (int j = 0; j < playerMatrix[i].length; j++) {
				if (j == 0) {
					JogoJogador += (i+1) + (" | ");
				}
				JogoJogador += playerMatrix[i][j] + " | ";
			}
			JogoJogador += "\n";
		}

		String JogoOponente = "\n\nOponente: \n";
		JogoOponente += "    ";
		for (int j = 0; j < opponentMatrix[0].length; j++) {
			JogoOponente += (char) ('A' + j) + "   ";
		}
		JogoOponente += "\n";
		for (int i = 0; i < opponentMatrix.length; i++) {
			for (int j = 0; j < opponentMatrix[i].length; j++) {
				if (j == 0) {
					JogoOponente += (i+1) + (" | ");
				}
				JogoOponente += opponentMatrix[i][j] + " | ";
			}
			JogoOponente += "\n";
		}
		return JogoJogador + JogoOponente;
	}

	public void manualPlayAt(int row, int col) {
		for (int i = 0; i < opponentMatrix.length; i++) {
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
						IO.println("Jogador acertou no barco do oponente de número " + opponentMatrix[row][col] + " em " + (char) ('A' + col) + (row+1));
						opponentMatrix[row][col] = HIT_CHAR;
						computerPlay();
						return;
					}
				}
			}
		}
	}

	public void randomPlay() {
		int randomRow = (int) (Math.random() * 10);
		int randomCol = (int) (Math.random() * 10);
		if (opponentMatrix[randomRow][randomCol] == HIT_CHAR || opponentMatrix[randomRow][randomCol] == MISS_CHAR) {
			randomPlay();
		}
		else if (opponentMatrix[randomRow][randomCol] == WATER_CHAR) {
			IO.println("Jogador disparou no número " + (char) ('A' + randomCol) + (randomRow+1));
			opponentMatrix[randomRow][randomCol] = MISS_CHAR;
		}
		else if (opponentMatrix[randomRow][randomCol] >= '1' && opponentMatrix[randomRow][randomCol] <= '5') {
			IO.println("Jogador acertou no barco do oponente de número " + opponentMatrix[randomRow][randomCol] + " em " + (char) ('A' + randomCol) + (randomRow+1));
			opponentMatrix[randomRow][randomCol] = HIT_CHAR;
		}
		computerPlay();
	}

	private void computerPlay(){
		int randomRow = (int) (Math.random() * 10);
		int randomCol = (int) (Math.random() * 10);
		if (playerMatrix[randomRow][randomCol] == HIT_CHAR || playerMatrix[randomRow][randomCol] == MISS_CHAR) {
			computerPlay();
		}
		else if (playerMatrix[randomRow][randomCol] == WATER_CHAR) {
			IO.println("Oponente disparou no número " + (char) ('A' + randomCol) + (randomRow+1));
			playerMatrix[randomRow][randomCol] = MISS_CHAR;
		}
		else if (playerMatrix[randomRow][randomCol] >= '1' && playerMatrix[randomRow][randomCol] <= '5') {
			IO.println("Oponente acertou no seu barco de número " + playerMatrix[randomRow][randomCol]  + " em " + (char) ('A' + randomCol) + (randomRow+1));
			playerMatrix[randomRow][randomCol] = HIT_CHAR;
		}
	}


	public boolean isOver() {
		if (playerWon() || opponentWon()) {
			return true;
		}
		return false;
	}

	public boolean playerWon() {
		for ( int i = 0; i < opponentMatrix.length; i++) {
			for ( int j = 0; j < opponentMatrix[i].length; j++) {
				if(opponentMatrix[i][j] >= '1' && opponentMatrix[i][j] <= '5') {
					return false;
				}
			}
		}
		return true;
	}

	public boolean opponentWon() {
		for ( int i = 0; i < playerMatrix.length; i++) {
			for ( int j = 0; j < playerMatrix[i].length; j++) {
				if(playerMatrix[i][j] >= '1' && playerMatrix[i][j] <= '5') {
					return false;
				}
			}
		}
		return true;
	}

	Game (String filename) {
		playerMatrix = new char[10][10];
		opponentMatrix = new char[10][10];
		loadFrom(filename);
	}

	public void loadFrom(String filename) {
		if (filename == null || filename.isEmpty()) {
			filename = "lastGame.txt";
		}
		try{
			Scanner scanner = new Scanner(new File(filename));
			for(int i = 0; i < 21; i++) {
				String linha = scanner.nextLine();
				if(i < 10) {
					for(int j = 0; j < playerMatrix[i].length; j++) {
						if(j < linha.length()) {
							playerMatrix[i][j] = linha.charAt(j);
						} else {
							playerMatrix[i][j] = WATER_CHAR;
						}
					}
				} else if (i == 10) {
					//ignora linha
				} else {
					for(int j = 0; j < opponentMatrix[i-11].length; j++) {
							if(j < linha.length()) {
								opponentMatrix[i-11][j] = linha.charAt(j);
							} else {
								opponentMatrix[i-11][j] = WATER_CHAR;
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
		if  (filename == null || filename.isEmpty()) {
			filename = "lastGame.txt";
		}
		try {
			PrintWriter writer = new PrintWriter(new File(filename));
			for(int i = 0; i < 21; i++) {
				if(i < 10) {
					for(int j = 0; j < playerMatrix[i].length; j++) {
						writer.print(playerMatrix[i][j]);
					}
					writer.println();
				} else if (i == 10) {
					writer.println("----------");
				} else  {
					for(int j = 0; j < opponentMatrix[i-11].length; j++) {
						writer.print(opponentMatrix[i-11][j]);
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
		char[][] tabuleiro = new char[10][10];
		for (int i = 0; i < tabuleiro.length; i++) {
			for (int j = 0; j < tabuleiro[i].length; j++) {
				tabuleiro[i][j] = WATER_CHAR;
			}
		}
		return tabuleiro;
	}

	private void colocarReto(char[][] tab, int tamanho, char simbolo){

	}

	private void colocarNavios(char[][] tabuleiro){
		char[][] navio5 = new char[3][3];
		int rotacao = (int) (Math.random() * 4);
		for (int i = 0; i < navio5.length; i++) {
			for (int j = 0; j < navio5[i].length; j++) {
				navio5[i][j] = WATER_CHAR;
			}
		}
		int[] colunas = {0, 1, 2, 1};
		int[] linhas  = {1, 0, 1, 2};
		for (int i = 0; i < navio5.length; i++) {
			navio5[i][colunas[rotacao]] = '5';
		}
		for (int j = 0; j < navio5[0].length; j++) {
			navio5[linhas[rotacao]][j] = '5';
		}
		int randomRow5 = (int) (Math.random() * 7);
		int randomCol5 = (int) (Math.random() * 7);
		for (int i = 0; i < navio5.length; i++) {
			for (int j = 0; j < navio5[i].length; j++) {
				if (navio5[i][j] != WATER_CHAR) {
					tabuleiro[randomRow5 + i][randomCol5 + j] = navio5[i][j];
				}
			}
		}
		char [][] navio4 = new char[4][4];
		for (int i = 0; i < navio4.length; i++) {
			for (int j = 0; j < navio4[i].length; j++) {
				navio4[i][j] = WATER_CHAR;
			}
		}
		int escolha = (int) (Math.random() * 2);
		if (escolha == 0) {
			for (int i = 0; i < navio4.length; i++) {
				navio4[i][rotacao] = '4';
			}
		} else {
			for (int j = 0; j < navio4[0].length; j++) {
				navio4[rotacao][j] = '4';
			}
		}
		int randomRow4 = (int) (Math.random() * 6);
		int randomCol4 = (int) (Math.random() * 6);
		for (int i = 0; i < navio4.length; i++) {
			for (int j = 0; j < navio4[i].length; j++) {
				if (tabuleiro[randomRow4 + i][randomCol4 + j] == 5){
					randomRow4 = (int) (Math.random() * 6);
					randomCol4 = (int) (Math.random() * 6);
				}
			}
		}
		for (int i = 0; i < navio4.length; i++) {
			for (int j = 0; j < navio4[i].length; j++) {
				if (navio4[i][j] != WATER_CHAR) {
					tabuleiro[randomRow4 + i][randomCol4 + j] = navio4[i][j];
				}
			}
		}
	}

	public Game createNewGame() {
		char[][] tabJog = novoTabuleiro();
		colocarNavios(tabJog);
		return new Game(tabJog, playerMatrix);
	}


	 void main(String[] args) {
		Game jogo = createNewGame();
		IO.println(jogo);
	}


}
