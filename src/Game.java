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
		// TODO Por implementar
	}

	public void randomPlay() {
		// TODO Por implementar
	}


	public boolean isOver() {
		// TODO Por implementar
		return false;
	}

	public boolean playerWon() {
		// TODO Por implementar
		return false;
	}

	public boolean opponentWon() {
		// TODO Por implementar
		return false;
	}

	public void loadFrom(String filename) {
		// TODO Por implementar
	}

	public void save(String filename) {
		// TODO Por implementar
	}

	public Game createNewGame() {
		// TODO Por implementar
		return null;
	}


	static void main(String[] args) {
		Game jogo = new Game();
		System.out.println(jogo);
	}


}
