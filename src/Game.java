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
		playerMatrix = Params.DEFAULT_PLAYER_MATRIX;
		opponentMatrix = Params.DEFAULT_OPPONENT_MATRIX;
	}

	Game (char[][] player, char[][] opponent) {
		playerMatrix = player;
		opponentMatrix = opponent;
	}

	public char[][] getPlayerMatrix() {
		char[][] JogoJogador = playerMatrix;
		return JogoJogador;
	}

	public char[][] getOpponentMatrix() {
		char[][] JogoOponente = opponentMatrix;
		return JogoOponente;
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
						return;
					}
					else if (opponentMatrix[row][col] == WATER_CHAR) {
						opponentMatrix[row][col] = MISS_CHAR;
						return;
					}
					else if (opponentMatrix[row][col] >= '1' && opponentMatrix[row][col] <= '5') {
						IO.println("Jogador acertou no barco do oponente de número " + opponentMatrix[row][col]);
						opponentMatrix[row][col] = HIT_CHAR;
						return;
					}
				}
			}
		}
	}

	public void randomPlay() {
		int randomRow = (int) (Math.random() * 10);
		int randomCol = (int) (Math.random() * 10);
		if (playerMatrix[randomRow][randomCol] == HIT_CHAR || playerMatrix[randomRow][randomCol] == MISS_CHAR) {
			randomPlay();
		}
		else if (playerMatrix[randomRow][randomCol] == WATER_CHAR) {
			playerMatrix[randomRow][randomCol] = MISS_CHAR;
			return;
		}
		else if (playerMatrix[randomRow][randomCol] >= '1' && playerMatrix[randomRow][randomCol] <= '5') {
			IO.println("Oponente acertou no seu barco de número " + playerMatrix[randomRow][randomCol]);
			playerMatrix[randomRow][randomCol] = HIT_CHAR;
			return;
		}
	}


	public boolean isOver() {
		for ( int i = 0; i < playerMatrix.length; i++) {
			for ( int j = 0; j < playerMatrix[i].length; j++) {
				if(playerMatrix[i][j] >= '1' && playerMatrix[i][j] <= '5') {
					return false;
				}
			}
		}
		for ( int i = 0; i < opponentMatrix.length; i++) {
			for ( int j = 0; j < opponentMatrix[i].length; j++) {
				if(opponentMatrix[i][j] >= '1' && opponentMatrix[i][j] <= '5') {
					return false;
				}
			}
		}
		return true;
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

	}

	public void loadFrom(String filename) {
		try{
			Scanner scanner = new Scanner(new File(filename));
			for(int i = 0; i < 20; i++) {
				String batata = scanner.nextLine();
				if(i < 10) {
					for(int j = 0; j < playerMatrix[i].length; j++) {
						if(j < batata.length()) {
							playerMatrix[i][j] = batata.charAt(j);
						} else {
							playerMatrix[i][j] = WATER_CHAR;
						}
					}
				} else {
					for(int j = 0; j < opponentMatrix[i-10].length; j++) {
							if(j < batata.length()) {
								opponentMatrix[i-10][j] = batata.charAt(j);
							} else {
								opponentMatrix[i-10][j] = WATER_CHAR;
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
		try {
			PrintWriter writer = new PrintWriter(new File(filename));
			for(int i = 0; i < 20; i++) {
				if(i < 10) {
					for(int j = 0; j < playerMatrix[i].length; j++) {
						writer.print(playerMatrix[i][j]);
					}
					writer.println();
				} else  {
					for(int j = 0; j < opponentMatrix[i-10].length; j++) {
						writer.print(opponentMatrix[i-10][j]);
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

	public Game createNewGame() {
		// TODO Por implementar
		return null;
	}


	 void main(String[] args) {
		Game jogo = new Game();
		manualPlayAt(5,3);
		randomPlay();
		save("lastGame.txt");
		IO.println(jogo);
	}


}
