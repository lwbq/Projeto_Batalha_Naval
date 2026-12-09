import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class Tester1 {

    private static int passed = 0;
    private static int failed = 0;
    private static int tested = 1;

    public static final char[][] DEFAULT_PLAYER_MATRIX = {
            {' ', ' ', ' ', ' ', 'X', ' ', ' ', ' ', ' ', ' '},
            {' ', ' ', ' ', ' ', ' ', ' ', 'X', 'X', 'X', ' '},
            {'X', ' ', ' ', ' ', ' ', ' ', ' ', ' ', ' ', ' '},
            {' ', ' ', ' ', 'X', ' ', ' ', ' ', ' ', ' ', ' '},
            {' ', 'X', 'X', 'X', ' ', 'X', 'X', 'X', 'X', ' '},
            {' ', ' ', ' ', 'X', ' ', ' ', ' ', ' ', ' ', ' '},
            {' ', ' ', ' ', ' ', ' ', 'X', 'X', ' ', ' ', ' '},
            {'X', 'X', ' ', ' ', ' ', ' ', ' ', ' ', 'X', ' '},
            {' ', ' ', ' ', 'X', ' ', ' ', ' ', ' ', ' ', ' '},
            {' ', ' ', ' ', ' ', ' ', ' ', ' ', ' ', ' ', ' '}
    };

    public static final char[][] DEFAULT_OPPONENT_MATRIX = {
            {' ', ' ', ' ', ' ', ' ', ' ', ' ', ' ', ' ', ' '},
            {' ', ' ', ' ', '2', '2', ' ', ' ', ' ', ' ', ' '},
            {' ', ' ', ' ', ' ', ' ', ' ', ' ', ' ', '4', ' '},
            {'3', '3', '3', ' ', ' ', ' ', ' ', ' ', '4', ' '},
            {' ', ' ', ' ', ' ', ' ', ' ', ' ', ' ', '4', ' '},
            {' ', ' ', ' ', ' ', '5', ' ', ' ', ' ', '4', ' '},
            {' ', ' ', ' ', ' ', '5', ' ', ' ', ' ', ' ', ' '},
            {' ', ' ', ' ', '5', '5', '5', ' ', ' ', ' ', ' '},
            {' ', ' ', ' ', ' ', ' ', ' ', ' ', '1', ' ', '1'},
            {'2', '2', ' ', ' ', ' ', ' ', ' ', ' ', ' ', ' '}
    };

        interface Corpo { void run() throws Throwable; }

        private static boolean equals(ColorImage img, ColorImage img2) {

            for(int x=0; x!=img.getWidth(); x++)
                for(int y=0; y!=img.getHeight(); y++)
                    if (img.getColor(x,y).getR()!=img2.getColor(x,y).getR() || img.getColor(x,y).getG()!=img2.getColor(x,y).getG() || img.getColor(x,y).getB()!=img2.getColor(x,y).getB())
                        return false;

            return true;
        }

        private static void check(boolean condition, String test) {
            if (condition) {
                System.out.printf("[Teste # %02d] : [PASS] %s\n", tested , test);
                passed++;
            } else {
                System.out.printf("[Teste # %02d] : [FAIL] %s\n", tested , test);
                failed++;
            }
            tested++;
        }

        private static ColorImage copy(ColorImage img) {

            ColorImage img2 = new ColorImage(img.getWidth(), img.getHeight());

            for (int x = 0; x != img.getWidth(); x++)
                for (int y = 0; y != img.getHeight(); y++)
                    img2.setColor(x, y, img.getColor(x, y));

            return img2;
        }

    private static char[][] copy(char [][] m) {

        char[][] copy = new char [m.length][m[0].length];

        for(int i=0; i!=m.length; i++)
            for(int j=0; j!=m[i].length; j++)
                copy[i][j]=m[i][j];

        return copy;
    }
        private static void checkMatrix(char[][] matrix, String name) {

            boolean valid = matrix != null;

            if (valid) {
                for (int i = 0; i < matrix.length; i++) {
                    if (matrix[i] == null || matrix[i].length == 0) {
                        valid = false;
                        break;
                    }

                    for (int j = 0; j < matrix[i].length; j++) {
                        char c = matrix[i][j];

                        if (c != ' ' && c != '1' && c != '2'
                                && c != '3' && c != '4' && c != '5'
                                && c != 'X' && c != '•') {
                            valid = false;
                            break;
                        }
                    }
                }
            }

            check(valid, name + " - matriz " + matrix.length + "x" + matrix[0].length + " e caracteres válidos");
        }

        private static boolean sameMatrix(char[][] a, char[][] b) {

            if (a == null || b == null || a.length != b.length)
                return false;

            for (int i = 0; i < a.length; i++) {
                if (a[i] == null || b[i] == null
                        || a[i].length != b[i].length)
                    return false;

                for (int j = 0; j < a[i].length; j++) {
                    if (a[i][j] != b[i][j])
                        return false;
                }
            }

            return true;
        }

        private static int[] findAvailablePosition(char[][] matrix) {

            if (matrix == null)
                return null;

            for (int i = 0; i < matrix.length; i++) {
                for (int j = 0; j < matrix[i].length; j++) {

                    if (matrix[i][j] != 'X' && matrix[i][j] != '•') {
                        return new int[]{i, j};
                    }
                }
            }

            return null;
        }

        static void getConsoleOutput(Tester1.Corpo corpo) throws Throwable {

            ByteArrayOutputStream buf = new ByteArrayOutputStream();

            PrintStream original = System.out;
            System.setOut(new PrintStream(buf, true, StandardCharsets.UTF_8));

            try {
                corpo.run();
            }
            finally {
                System.setOut(original);
            }

            String console = buf.toString(StandardCharsets.UTF_8);
        }

        public static void main(String[] args) {

            System.out.println("-------------------------------------");
            System.out.println("       Batalha Naval - Auto teste");
            System.out.println("-------------------------------------");

            Game game = null, game1 = null;
            GameController controller = null;

            // ---------------------------------
            // 1. Testar construtor de Game
            // ---------------------------------

            try {
                game = new Game();                                                      // alínea 1.a)

                check(game != null && game.getPlayerMatrix()!= null, "Construtor Game()");

            } catch (Exception e) {
                check(false, "Construtor Game(): " + e);
            }

            try {
               game1 = null;

               //game1 = new Game(DEFAULT_PLAYER_MATRIX, DEFAULT_OPPONENT_MATRIX);       // alínea 1.b)

                //check(game1 == null || (game1.getPlayerMatrix()!= null && sameMatrix(game1.getPlayerMatrix(),DEFAULT_PLAYER_MATRIX)), "Construtor Game(char[][] player, char[][] opponent)");

            } catch (NoSuchMethodError e) {
                check(false, "Construtor Game(char[][] player, char[][] opponent): " + e);
            }


            if (game == null) {
                System.out.println("Não é possível continuar os testes.");
                return;
            }

            // ---------------------------------
            // 2. Verificar interface GameRM
            // ---------------------------------

            GameRM<?> gameInterface = game;

            check(gameInterface != null && gameInterface.getPlayerMatrix()!=null,
                    "Game implementa GameRM");

            // ---------------------------------
            // 3. Testar matrizes
            // ---------------------------------

            try {
                char[][] player = gameInterface.getPlayerMatrix();
                char[][] opponent = gameInterface.getOpponentMatrix();

                checkMatrix(player, "Tabuleiro do jogador");
                checkMatrix(opponent, "Tabuleiro do oponente");

            } catch (Exception e) {
                check(false, "Leitura das matrizes: " + e);
            }

            // ---------------------------------
            // 4. Testar toString()
            // ---------------------------------

            try {
                String state = gameInterface.toString();

                check(state != null && !state.isEmpty(),
                        "toString() devolve representação do jogo");

                String s = game.toString();

            } catch (Exception e) {
                check(false, "toString(): " + e);
            }

            // ---------------------------------
            // 5. Testar estado do jogo
            // ---------------------------------

            try {

                boolean over = gameInterface.isOver();
                boolean playerWon = gameInterface.playerWon();
                boolean opponentWon = gameInterface.opponentWon();

                check((!playerWon || !opponentWon) && gameInterface.getPlayerMatrix()!=null && (game1==null || game1.opponentWon() && game1.isOver()),
                        "Verificação do vencedor");

                check((over == (playerWon || opponentWon)) && gameInterface.getPlayerMatrix()!=null,
                        "Consistência do estado do jogo");

            } catch (Exception e) {
                check(false, "Métodos de estado: " + e);
            }

            // ---------------------------------
            // 6. Testar jogada manual
            // ---------------------------------

            try {
                char[][] opponent = copy(gameInterface.getOpponentMatrix());

                int[] position = findAvailablePosition(opponent);

                if (position != null) {

                    getConsoleOutput(() -> gameInterface.manualPlayAt(position[0], position[1]));

                    char[][] after =
                            gameInterface.getOpponentMatrix();

                    boolean changed =
                            !sameMatrix(opponent, after);

                    check(changed, "manualPlayAt()");

                } else {
                    System.out.println("[FAIL] manualPlayAt(): sem posições disponíveis");
                }

            } catch (Exception e) {
                check(false, "manualPlayAt(): " + e);

            } catch (Throwable e) {
                throw new RuntimeException(e);
            }

            // ---------------------------------
            // 7. Testar jogada aleatoria
            // ---------------------------------

            try {
                if (!gameInterface.isOver()) {
                    char[][] before =
                            copy(gameInterface.getOpponentMatrix());

                    getConsoleOutput(() -> gameInterface.randomPlay());

                    char[][] after =
                            gameInterface.getOpponentMatrix();

                    check(!sameMatrix(before, after) && gameInterface.getOpponentMatrix() != null,
                            "randomPlay()");
                } else {
                    System.out.println("[SKIP] randomPlay(): jogo terminado");
                }

            } catch (Exception e) {
                check(false, "randomPlay(): " + e);

            } catch (Throwable e) {
                throw new RuntimeException(e);
            }

            // ---------------------------------
            // 8. Testar GameController
            // ---------------------------------

            try {
                controller = new GameController(game);

                check(controller != null && game.getPlayerMatrix() != null,
                        "Construtor GameController(Game)");

            } catch (Exception e) {
                check(false, "Construtor GameController: " + e);
            }

            if (controller != null) {

                GameControllerRM<?> controllerInterface = controller;

                check(controllerInterface != null && game.getPlayerMatrix() != null,
                        "GameController implementa GameControllerRM");

                // Testar imagem

                ColorImage img2 = new ColorImage(300, 300, new Color(0, 255, 0));
                img2.drawCenteredText(150, 75, "ISCTE-IUL", 18, new Color(0, 0, 0));
                img2.drawCenteredText(150, 125, "Introdução à Programação", 18, new Color(0, 0, 0));
                img2.drawCenteredText(150, 175, "2026/2027", 18, new Color(0, 0, 0));
                img2.drawCenteredText(150, 250, "getImage() por completar...", 18, new Color(255, 0, 0));

                ColorImage image=null, image2=null;

                try {
                    image = copy(controller.getImage());

                    check(image != null && !equals(image, img2),
                            "getImage() devolve uma imagem");

                } catch (Exception e) {
                    check(false, "getImage(): " + e);
                }

                // Testar interpretacao de comandos

                try {

                    char[][] before =
                            copy(gameInterface.getOpponentMatrix());

                    getConsoleOutput(() -> controllerInterface.commandHandler("random"));
                    ;

                    char[][] after =
                            copy(gameInterface.getOpponentMatrix());

                    check(!sameMatrix(before, after) && gameInterface.getOpponentMatrix() != null,
                            "commandHandler(random)");

                } catch (Throwable e) {
                    check(false, "commandHandler(random): " + e);
                }

                // Verificar se a imagem continua igual

                try {

                    image2 = controller.getImage();
                    Window window = new Window("Batalha Naval - três jogadas");
                    window.show(image2);
                    check(image != null && !equals(image, image2),
                            "Imagem após execução de comando difere da anterior");

                } catch (Exception e) {
                    check(false, "Imagem após comando: " + e);
                }
            }

            // ---------------------------------
            // 9. Testar save() e loadFrom()
            // ---------------------------------

            try {
                char[][] playerBefore = copy(gameInterface.getPlayerMatrix());
                char[][] opponentBefore = copy(gameInterface.getOpponentMatrix());

                String filename = "main_test_game.txt";
                getConsoleOutput(() -> gameInterface.save(filename));
                getConsoleOutput(() -> gameInterface.randomPlay());

                char[][] playerBefore1 = copy(gameInterface.getPlayerMatrix());
                char[][] opponentBefore1 = copy(gameInterface.getOpponentMatrix());

                getConsoleOutput(() -> gameInterface.loadFrom(filename));

                check(playerBefore!=null &&
                                !sameMatrix(playerBefore, playerBefore1)
                                && !sameMatrix(opponentBefore, opponentBefore1)
                                && sameMatrix(playerBefore, gameInterface.getPlayerMatrix())
                                && sameMatrix(opponentBefore, gameInterface.getOpponentMatrix())
                                , "save() - guarda os tabuleiros");

                getConsoleOutput(() -> gameInterface.loadFrom(filename));

                check(playerBefore!=null &&
                                sameMatrix(playerBefore, gameInterface.getPlayerMatrix())
                                && sameMatrix(opponentBefore, gameInterface.getOpponentMatrix()) &&
                                !sameMatrix(playerBefore, playerBefore1)
                                && !sameMatrix(opponentBefore, opponentBefore1)

                        , "loadFrom() - recupera os tabuleiros"
                );

            } catch (Exception e) {
                check(false, "Save/Load: " + e);
            } catch (Throwable e) {
                throw new RuntimeException(e);
            }

            // ---------------------------------
            // 10. Testar createNewGame()
            // ---------------------------------

            try {
                Object newGame = gameInterface.createNewGame();

                check(newGame != null,
                        "createNewGame() devolve um objeto");

                if (newGame instanceof GameRM<?>) {
                    GameRM<?> newGameInterface = (GameRM<?>) newGame;

                    checkMatrix(newGameInterface.getPlayerMatrix(),
                            "Novo jogo - jogador");

                    checkMatrix(newGameInterface.getOpponentMatrix(),
                            "Novo jogo - oponente");

                    ColorImage image2 = controller.getImage();
                    GameController newGameController = new GameController(game.createNewGame());

                    ColorImage image = newGameController.getImage();

                    Window window = new Window("Batalha Naval - Jogo novo");
                    window.show(image);

                    check(image != null && !equals(image, image2),
                            "Imagem do novo jogo difere do anterior");

                }

            } catch (Exception e) {
                check(false, "createNewGame(): " + e);
            }


            // ---------------------------------
            // RESULTADO FINAL
            // ---------------------------------

            System.out.println();
            System.out.println("-------------------------------------");
            System.out.println("                Testes");
            System.out.println("-------------------------------------");

            System.out.println("PASS: " + passed);
            System.out.println("FAIL: " + failed);
            System.out.println("TOTAL: " + (passed + failed));

            if (failed == 0)
                System.out.println("\nTodos os testes passaram!");
            else
                System.out.println("\nAlguns testes falharam.");


            System.out.println("----------------------------");
            System.out.println("            Jogo");
            System.out.println("----------------------------");

            IO.println(game.toString());
            
            //IO.readln("Fim\n");
        }
    }
    
