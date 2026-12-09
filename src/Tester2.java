import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class Tester2 {

    private static int passed = 0;
    private static int failed = 0;
    private static int tested = 1;

    static final double[] PESOS = {30, 25, 20, 25};
    static final double[] obtido = new double[4];
    static final double[] maximo = new double[4];

    static final String[] CATEGORIAS = {
            "Jogo funcional - Game",
            "Interface e comandos - GameController",
            "Leitura e escrita de ficheiros",
            "Posicionamento automático"
    };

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

    private static boolean equals(ColorImage img, ColorImage img2) {

        for (int x = 0; x != img.getWidth(); x++)
            for (int y = 0; y != img.getHeight(); y++)
                if (img.getColor(x, y).getR() != img2.getColor(x, y).getR() || img.getColor(x, y).getG() != img2.getColor(x, y).getG() || img.getColor(x, y).getB() != img2.getColor(x, y).getB())
                    return false;
        return true;
    }

    private static ColorImage copy(ColorImage img) {

        ColorImage img2 = new ColorImage(img.getWidth(), img.getHeight());

        for (int x = 0; x != img.getWidth(); x++)
            for (int y = 0; y != img.getHeight(); y++)
                img2.setColor(x, y, img.getColor(x, y));

        return img2;
    }

    private static char[][] copy(char[][] m) {

        char[][] copy = new char[m.length][m[0].length];

        for (int i = 0; i != m.length; i++)
            for (int j = 0; j != m[i].length; j++)
                copy[i][j] = m[i][j];

        return copy;
    }

    private static void check(boolean condition, String test) {
        if (condition) {
            System.out.printf("[Teste # %02d] : [PASS] %s\n", tested, test);
            passed++;
        } else {
            System.out.printf("[Teste # %02d] : [FAIL] %s\n", tested, test);
            failed++;
        }
        tested++;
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

    private static final String NOME = "contaTodosOsCanos" + "SFF";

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

    static void getConsoleOutput(Corpo corpo) throws Throwable {

        ByteArrayOutputStream buf = new ByteArrayOutputStream();

        PrintStream original = System.out;
        System.setOut(new PrintStream(buf, true, StandardCharsets.UTF_8));

        try {
            corpo.run();
        } finally {
            System.setOut(original);
        }

        String console = buf.toString(StandardCharsets.UTF_8);
    }

    static Game construirComFicheiro(String nome) throws Throwable {
        Constructor<Game> c;
        try { c = Game.class.getDeclaredConstructor(String.class); }
        catch (NoSuchMethodException e) { throw new Falha("não existe o construtor Game(String filename)"); }
        c.setAccessible(true);
        try { return c.newInstance(nome); }
        catch (InvocationTargetException e) { throw e.getCause(); }
    }

    static Game construirComMatriz(char[][] p, char[][] o) throws Throwable {
        Constructor<Game> c;
        try { c = Game.class.getDeclaredConstructor(char[][].class, char[][].class); }
        catch (NoSuchMethodException e) { throw new Falha("não existe o construtor Game(char[][], char[][])"); }
        c.setAccessible(true);
        try { return c.newInstance(p,o); }
        catch (InvocationTargetException e) { throw e.getCause(); }
    }

    interface Corpo { void run() throws Throwable; }

    static class Falha extends RuntimeException { Falha(String m) { super(m); } }


    // ------------------------------------------------------------------
    // Qualidade do código (análise estática heurística)
    // ------------------------------------------------------------------

    /** Ficheiros fornecidos pelos professores: não entram na análise de qualidade. */
    static final Set<String> FICHEIROS_DADOS = Set.of(
            "Window.java", "ColorImage.java", "BinaryImage.java", "ImageUtil.java", "Color.java", "Params.java", "Main.java");

    /** Classes permitidas pelo enunciado (e as básicas inevitáveis). */
    static final Set<String> CLASSES_PERMITIDAS = Set.of(
            "Window", "ColorImage", "BinaryImage", "ImageUtil", "Color", "String", "Main", "Game",
            "GameController", "Params", "GameRM", "GameControllerRM", "IO", "Math", "System",
            "Integer", "Character", "Boolean", "Double", "Override", "Object","AudioInputStream","AudioSystem","Clip");

    /** Classes de leitura/escrita de ficheiros: necessárias, mas fora da lista do enunciado. */
    static final Set<String> CLASSES_FICHEIROS = Set.of(
            "Scanner", "File", "PrintWriter", "FileWriter", "FileReader", "BufferedReader",
            "BufferedWriter", "PrintStream", "InputStream", "FileInputStream", "FileOutputStream",
            "OutputStream", "InputStreamReader", "Files", "Path", "Paths");

    static final String MAIN_ENUNCIADO =
            "public class Main { public static void main() { Game jogo = new Game();"
                    + " GameController gameController = new GameController(jogo);"
                    + " Window window = new Window(\"Battleship game\");"
                    + " IO.println(\"\\nCommands: (A1-J10, random, new, save, load, exit): \\n\");"
                    + " String command; do { window.show(gameController.getImage());"
                    + " command = IO.readln(\"input command or coordinate: \");"
                    + " gameController.commandHandler(command);"
                    + " } while(!jogo.isOver() && !\"exit\".equalsIgnoreCase(command)); System.exit(0); } }";

    static final Set<String> PALAVRAS_CONTROLO = Set.of(
            "if", "for", "while", "switch", "catch", "synchronized", "return", "new", "else", "do", "try");

    static class FonteJava {
        Path caminho; String nome; String original; String codigo, semComent;
        String[] linhasOrig, linhasCod, linhasSemComent;
    }

    static class Metodo {
        String ficheiro, nome; int linha, linhas, complexidade, profundidade;
    }

    /** Resultado da análise de qualidade, impresso no fim. */
    static class Qualidade {
        final List<String> linhas = new ArrayList<>();
        final List<String> classesProibidas = new ArrayList<>();
        double pontos = 100;
        int ficheiros, linhasCodigo;
        void penalizar(double p, double teto, String texto) {
            double v = Math.min(p, teto);
            if (v <= 0) return;
            pontos -= v;
            linhas.add(String.format("-%4.1f  %s", v, texto));
        }
        void info(String texto) { linhas.add("       " + texto); }
    }

    /** Substitui comentários e literais de texto por espaços, mantendo as linhas. */
    static String semComentariosNemTexto(String s) { return limpar(s, false); }

    /** Substitui só os comentários por espaços, mantendo os literais de texto. */
    static String semComentarios(String s) { return limpar(s, true); }

    static String limpar(String s, boolean manterTexto) {
        StringBuilder r = new StringBuilder(s.length());
        int i = 0, n = s.length();
        while (i < n) {
            char c = s.charAt(i);
            char d = i + 1 < n ? s.charAt(i + 1) : '\0';
            if (c == '/' && d == '/') {
                while (i < n && s.charAt(i) != '\n') { r.append(' '); i++; }
            } else if (c == '/' && d == '*') {
                while (i < n && !(s.charAt(i) == '*' && i + 1 < n && s.charAt(i + 1) == '/')) {
                    r.append(s.charAt(i) == '\n' ? '\n' : ' '); i++;
                }
                if (i < n) { r.append("  "); i += 2; }
            } else if (c == '"' || c == '\'') {
                char q = c; r.append(q); i++;
                while (i < n && s.charAt(i) != q && s.charAt(i) != '\n') {
                    if (s.charAt(i) == '\\' && i + 1 < n) {
                        r.append(manterTexto ? s.substring(i, i + 2) : "  "); i += 2;
                    } else { r.append(manterTexto ? s.charAt(i) : ' '); i++; }
                }
                if (i < n && s.charAt(i) == q) { r.append(q); i++; }
            } else { r.append(c); i++; }
        }
        return r.toString();
    }

    static List<FonteJava> fontesDoProjeto(List<String> todasClasses) throws IOException {
        List<FonteJava> lista = new ArrayList<>();
        String proprio = Tester2.class.getSimpleName() + ".java";
        List<Path> caminhos;
        try (java.util.stream.Stream<Path> st = Files.walk(Paths.get("."), 8)) {
            caminhos = st.filter(f -> f.toString().endsWith(".java")).sorted().toList();
        }
        for (Path p : caminhos) {
            String nome = p.getFileName().toString();
            if (nome.equals(proprio) || p.toString().contains("__MACOSX")) continue;
            String txt;
            try { txt = Files.readString(p, StandardCharsets.UTF_8); }
            catch (IOException | UncheckedIOException e) { txt = new String(Files.readAllBytes(p), StandardCharsets.ISO_8859_1); }
            txt = txt.replace("\r\n", "\n").replace('\r', '\n');   // ficheiros com fim de linha Windows
            String cod = semComentariosNemTexto(txt);
            java.util.regex.Matcher m = java.util.regex.Pattern
                    .compile("\\b(?:class|interface|enum|record)\\s+([A-Za-z_]\\w*)").matcher(cod);
            while (m.find()) todasClasses.add(m.group(1));
            if (FICHEIROS_DADOS.contains(nome) || nome.startsWith("Tester") || nome.startsWith("TestFull")) continue;
            FonteJava f = new FonteJava();
            f.caminho = p.normalize(); f.nome = nome; f.original = txt; f.codigo = cod;
            f.semComent = semComentarios(txt);
            f.linhasOrig = txt.split("\n", -1); f.linhasCod = cod.split("\n", -1);
            f.linhasSemComent = f.semComent.split("\n", -1);
            lista.add(f);
        }
        return lista;
    }

    static int linhaDe(String s, int pos) {
        int l = 1;
        for (int i = 0; i < pos && i < s.length(); i++) if (s.charAt(i) == '\n') l++;
        return l;
    }

    static List<Metodo> metodos(FonteJava f) {
        List<Metodo> r = new ArrayList<>();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(
                "(?m)^[ \\t]*(?:(?:public|private|protected|static|final|synchronized|abstract)\\s+)*"
                        + "(?:([\\w<>\\[\\],.?]+)\\s+)?(\\w+)\\s*\\([^;{}]*\\)\\s*(?:throws\\s+[\\w.,\\s]+)?\\{").matcher(f.codigo);
        while (m.find()) {
            String tipo = m.group(1), nome = m.group(2);
            if (PALAVRAS_CONTROLO.contains(nome) || (tipo != null && PALAVRAS_CONTROLO.contains(tipo))) continue;
            int ini = m.end() - 1, prof = 0, max = 0, fim = -1;
            for (int i = ini; i < f.codigo.length(); i++) {
                char c = f.codigo.charAt(i);
                if (c == '{') { prof++; max = Math.max(max, prof); }
                else if (c == '}') { prof--; if (prof == 0) { fim = i; break; } }
            }
            if (fim < 0) continue;
            String corpo = f.codigo.substring(ini, fim + 1);
            Metodo me = new Metodo();
            me.ficheiro = f.nome; me.nome = nome; me.linha = linhaDe(f.codigo, m.start());
            int naoVazias = 0;
            for (String l : corpo.split("\n")) if (!l.trim().isEmpty() && !l.trim().matches("[{}]+")) naoVazias++;
            me.linhas = naoVazias;
            java.util.regex.Matcher c = java.util.regex.Pattern
                    .compile("\\b(if|for|while|case|catch)\\b|&&|\\|\\||\\?").matcher(corpo);
            int cx = 1; while (c.find()) cx++;
            me.complexidade = cx;
            me.profundidade = max - 1;
            r.add(me);
        }
        return r;
    }

    static Qualidade analisarQualidade() {
        Qualidade q = new Qualidade();
        List<String> declaradas = new ArrayList<>();
        List<FonteJava> fontes;
        try { fontes = fontesDoProjeto(declaradas); }
        catch (IOException | UncheckedIOException e) { q.info("Não foi possível ler o código: " + e); return q; }
        Set<String> classesDeclaradas = new HashSet<>(declaradas);
        q.ficheiros = fontes.size();

        // --- 1. Classes usadas ---
        Map<String, String> proibidas = new TreeMap<>(), deFicheiros = new TreeMap<>();
        java.util.regex.Pattern ident = java.util.regex.Pattern.compile("(@?)\\b([A-Z][A-Za-z0-9_]*)\\b");
        for (FonteJava f : fontes) {
            for (int i = 0; i < f.linhasCod.length; i++) {
                String l = f.linhasCod[i];
                if (l.trim().startsWith("package") || l.trim().startsWith("import")) continue;
                java.util.regex.Matcher m = ident.matcher(l);
                while (m.find()) {
                    String id = m.group(2);
                    if (!m.group(1).isEmpty() || id.length() == 1 || id.matches("[A-Z0-9_]+")) continue;
                    String antes = l.substring(0, m.start(2)), depois = l.substring(m.end(2));
                    boolean chamada = depois.matches("^\\s*\\(.*") && !antes.matches(".*\\bnew\\s+$");
                    if (chamada) continue;   // chamada de metodo com nome em maiúscula (tratado em "Nomes")
                    if (CLASSES_PERMITIDAS.contains(id) || classesDeclaradas.contains(id)) continue;
                    String onde = f.nome + ":" + (i + 1);
                    if (CLASSES_FICHEIROS.contains(id) || id.endsWith("Exception") || id.endsWith("Error"))
                        deFicheiros.putIfAbsent(id, onde);
                    else proibidas.putIfAbsent(id, onde);
                }
            }
        }
        for (Map.Entry<String, String> e : proibidas.entrySet())
            q.classesProibidas.add(e.getKey() + " (" + e.getValue() + ")");
        q.penalizar(10.0 * proibidas.size(), 25, proibidas.size() + " classe(s) fora das permitidas: " + q.classesProibidas);
        if (!deFicheiros.isEmpty())
            q.info("Classes de ficheiros/exceções (necessárias para ler/gravar, confirmar com o docente): " + deFicheiros.keySet());

        // --- 2. Métodos: tamanho, complexidade, profundidade ---
        List<Metodo> todos = new ArrayList<>();
        for (FonteJava f : fontes) todos.addAll(metodos(f));
        int linhasCod = 0;
        for (FonteJava f : fontes) for (String l : f.linhasCod) if (!l.trim().isEmpty()) linhasCod++;
        q.linhasCodigo = linhasCod;
        List<String> longos = new ArrayList<>(), complexos = new ArrayList<>(), fundos = new ArrayList<>();
        for (Metodo m : todos) {
            if (m.linhas > 40) longos.add(m.nome + " (" + m.ficheiro + ":" + m.linha + ", " + m.linhas + " linhas)");
            if (m.complexidade > 15) complexos.add(m.nome + " (" + m.ficheiro + ":" + m.linha + ", " + m.complexidade + ")");
            if (m.profundidade > 4) fundos.add(m.nome + " (" + m.ficheiro + ":" + m.linha + ", nivel " + m.profundidade + ")");
        }
        q.penalizar(3.0 * longos.size(), 15, longos.size() + " método(s) com mais de 40 linhas: " + longos);
        q.penalizar(3.0 * complexos.size(), 6, complexos.size() + " método(s) demasiado complexos (complexidade > 15): " + complexos);
        q.penalizar(2.0 * fundos.size(), 8, fundos.size() + " método(s) com blocos encaixados a mais de 4 níveis: " + fundos);
        if (!todos.isEmpty()) {
            double media = todos.stream().mapToInt(m -> m.linhas).average().orElse(0);
            q.info(String.format("%d métodos, media de %.1f linhas por método", todos.size(), media));
        }

        // --- 3. Codigo repetido (blocos de 4 linhas iguais) ---
        Map<String, String> vistos = new HashMap<>();
        Set<String> duplicadas = new HashSet<>();
        int significativas = 0; String exemplo = null;
        for (FonteJava f : fontes) {
            List<Integer> idx = new ArrayList<>(); List<String> norm = new ArrayList<>();
            for (int i = 0; i < f.linhasCod.length; i++) {
                String t = f.linhasCod[i].trim().replaceAll("\\s+", " ");
                if (t.length() >= 12 && !t.matches("[{}();\\s]*")) { idx.add(i); norm.add(t); }
            }
            significativas += norm.size();
            for (int k = 0; k + 4 <= norm.size(); k++) {
                String chave = String.join("\n", norm.subList(k, k + 4));
                String onde = f.nome + ":" + (idx.get(k) + 1);
                String anterior = vistos.putIfAbsent(chave, onde);
                if (anterior != null) {
                    for (int j = k; j < k + 4; j++) duplicadas.add(f.nome + ":" + idx.get(j));
                    if (exemplo == null) exemplo = onde + " repete " + anterior;
                }
            }
        }
        double pctDup = significativas == 0 ? 0 : 100.0 * duplicadas.size() / significativas;
        q.penalizar(pctDup - 5, 15, String.format("%.0f%% das linhas estão em blocos repetidos (p. ex. %s)", pctDup, exemplo));
        if (pctDup <= 5) q.info(String.format("Código repetido: %.0f%% das linhas", pctDup));

        // --- 4. Numeros magicos ---
        int magicos = 0; String exMagico = null;
        java.util.regex.Pattern num = java.util.regex.Pattern.compile("(?<![\\w.])\\d+(\\.\\d+)?(?![\\w.])");
        for (FonteJava f : fontes)
            for (int i = 0; i < f.linhasCod.length; i++) {
                String l = f.linhasCod[i];
                if (l.contains("final ")) continue;
                java.util.regex.Matcher m = num.matcher(l);
                while (m.find()) {
                    String v = m.group();
                    if (v.equals("0") || v.equals("1") || v.equals("2")) continue;
                    magicos++;
                    if (exMagico == null) exMagico = f.nome + ":" + (i + 1) + " '" + l.trim() + "'";
                }
            }
        double taxa = linhasCod == 0 ? 0 : 100.0 * magicos / linhasCod;
        q.penalizar(taxa - 5, 10, String.format("%d números mágicos (%.1f por 100 linhas), p. ex. %s", magicos, taxa, exMagico));
        if (taxa <= 5) q.info(String.format("Números mágicos: %d (%.1f por 100 linhas)", magicos, taxa));

        // --- 5. Nomes ---
        List<String> nomes = new ArrayList<>();
        for (FonteJava f : fontes) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\b(?:class|interface|enum)\\s+([a-z]\\w*)").matcher(f.codigo);
            while (m.find()) nomes.add("classe '" + m.group(1) + "' (" + f.nome + ":" + linhaDe(f.codigo, m.start()) + ")");
            m = java.util.regex.Pattern.compile("\\b(?:static\\s+final|final\\s+static)\\s+[\\w<>\\[\\]]+\\s+([a-z]\\w*)\\s*=").matcher(f.codigo);
            while (m.find()) nomes.add("constante '" + m.group(1) + "' (" + f.nome + ":" + linhaDe(f.codigo, m.start()) + ")");
            m = java.util.regex.Pattern.compile("\\b(?:int|char|boolean|double|long|String|char\\[\\]|int\\[\\])\\s+([A-Z][a-z]\\w*)\\s*[=;,)]").matcher(f.codigo);
            while (m.find()) nomes.add("variável '" + m.group(1) + "' (" + f.nome + ":" + linhaDe(f.codigo, m.start()) + ")");
        }
        for (Metodo me : todos)
            if (Character.isUpperCase(me.nome.charAt(0)) && !classesDeclaradas.contains(me.nome))
                nomes.add("método '" + me.nome + "' (" + me.ficheiro + ":" + me.linha + ")");
        q.penalizar(2.0 * nomes.size(), 10, nomes.size() + " nome(s) fora das convenções Java: " + nomes);

        // --- 6. Atributos não privados ---
        List<String> atributos = new ArrayList<>();
        for (FonteJava f : fontes) {
            int prof = 0;
            for (int i = 0; i < f.linhasCod.length; i++) {
                String l = f.linhasCod[i], t = l.trim();
                if (prof == 1 && t.endsWith(";") && !t.startsWith("return") && !t.startsWith("import")) {
                    String antesIgual = t.contains("=") ? t.substring(0, t.indexOf('=')) : t;
                    boolean constante = t.contains("static") && t.contains("final");
                    if (!antesIgual.contains("(") && !antesIgual.matches(".*\\bprivate\\b.*") && !constante)
                        atributos.add(f.nome + ":" + (i + 1) + " '" + t + "'");
                }
                for (char c : l.toCharArray()) { if (c == '{') prof++; else if (c == '}') prof--; }
            }
        }
        q.penalizar(1.0 * atributos.size(), 5, atributos.size() + " atributo(s) sem 'private': " + atributos);

        // --- 7. Codigo comentado, TODO, linhas longas, comentarios ---
        int comentado = 0, todo = 0, longas = 0, comLinhas = 0;
        for (FonteJava f : fontes) {
            for (int i = 0; i < f.linhasOrig.length; i++) {
                String o = f.linhasOrig[i], c = i < f.linhasSemComent.length ? f.linhasSemComent[i] : "";
                if (o.length() > 120) longas++;
                if (o.contains("TODO") || o.contains("FIXME") || o.contains("Auto-generated")) todo++;
                if (!o.trim().equals(c.trim())) {
                    comLinhas++;
                    String com = o.trim().replaceFirst("^(//+|/\\*+|\\*+)", "").trim();
                    if (com.matches(".*;\\s*(\\*/)?$") || com.matches("^(if|for|while|return|int|char|String|public|private)\\b.*")
                            || com.matches(".*[{}]\\s*(\\*/)?$"))
                        comentado++;
                }
            }
        }
        q.penalizar(comentado / 10.0, 5, comentado + " linha(s) de código comentado");
        q.penalizar(todo, 3, todo + " marca(s) TODO/FIXME/Auto-generated esquecidas");
        q.penalizar(longas / 5.0, 3, longas + " linha(s) com mais de 120 caracteres");
        double pctCom = linhasCod == 0 ? 0 : 100.0 * comLinhas / (linhasCod + comLinhas);
        if (pctCom < 5) q.penalizar(3, 3, String.format("Quase sem comentários (%.0f%% das linhas)", pctCom));
        else q.info(String.format("Comentários: %.0f%% das linhas", pctCom));

        // --- 8. Tratamento de erros ---
        int vazios = 0, stack = 0, exits = 0;
        for (FonteJava f : fontes) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("catch\\s*\\([^)]*\\)\\s*\\{\\s*\\}").matcher(f.codigo);
            while (m.find()) vazios++;
            m = java.util.regex.Pattern.compile("printStackTrace\\s*\\(").matcher(f.codigo);
            while (m.find()) stack++;
            if (!f.nome.equals("Main.java")) {
                m = java.util.regex.Pattern.compile("System\\.exit\\s*\\(").matcher(f.codigo);
                while (m.find()) exits++;
            }
        }
        q.penalizar(3.0 * vazios + stack + exits, 6,
                vazios + " catch vazio(s), " + stack + " printStackTrace(), " + exits + " System.exit() fora do Main");

        // --- 9. Imports e metodos privados não usados, cadeias de ?: ---
        List<String> naoUsados = new ArrayList<>();
        int ternarios = 0;
        for (FonteJava f : fontes) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?m)^\\s*import\\s+[\\w.]*\\.(\\w+)\\s*;").matcher(f.codigo);
            while (m.find()) {
                String nome = m.group(1);
                java.util.regex.Matcher u = java.util.regex.Pattern.compile("\\b" + nome + "\\b").matcher(f.codigo);
                int vezes = 0; while (u.find()) vezes++;
                if (vezes <= 1) naoUsados.add("import " + nome + " (" + f.nome + ")");
            }
            m = java.util.regex.Pattern.compile("\\bprivate\\s+(?:static\\s+)?[\\w<>\\[\\]]+\\s+(\\w+)\\s*\\(").matcher(f.codigo);
            while (m.find()) {
                String nome = m.group(1);
                int vezes = 0;
                for (FonteJava g : fontes) {
                    java.util.regex.Matcher u = java.util.regex.Pattern.compile("\\b" + nome + "\\b").matcher(g.codigo);
                    while (u.find()) vezes++;
                }
                if (vezes <= 1) naoUsados.add("método " + nome + " (" + f.nome + ")");
            }
            for (String l : f.linhasCod) if (l.chars().filter(ch -> ch == '?').count() >= 3) ternarios++;
        }
        q.penalizar(1.0 * naoUsados.size(), 5, naoUsados.size() + " import(s)/método(s) privado(s) não usados: " + naoUsados);
        q.penalizar(2.0 * ternarios, 6, ternarios + " linha(s) com cadeias de 3 ou mais operadores ?:");

        // --- 10. Main, main() de teste em Game, entrega ---
        for (FonteJava f : fontes) {
            if (f.nome.equals("Main.java")) {
                String a = f.semComent.replaceAll("\\s+", "").replace("main(String[]args)", "main()");
                String b = MAIN_ENUNCIADO.replaceAll("\\s+", "");
                if (!a.equals(b)) q.penalizar(3, 3, "A classe Main foi alterada (o enunciado pede a classe fornecida)");
                else q.info("Classe Main igual a fornecida");
            }
        }
        List<String> lixo = new ArrayList<>();
        int exemplosTxt = 0;
        try (java.util.stream.Stream<Path> st = Files.walk(Paths.get("."), 6)) {
            for (Path p : st.toList()) {
                String n = p.getFileName() == null ? "" : p.getFileName().toString();
                if (n.equals("__MACOSX")) lixo.add(p.normalize().toString());
                if (n.endsWith(".txt") && !n.startsWith("aval_")) exemplosTxt++;
                if (Files.isRegularFile(p) && p.getParent() != null && p.getParent().normalize().toString().isEmpty()
                        && !n.contains(".")) lixo.add(n);
            }
        } catch (IOException | UncheckedIOException ignored) { }
        q.penalizar(lixo.size(), 3, lixo.size() + " ficheiro(s) a mais na entrega: " + lixo);
        if (exemplosTxt == 0) q.penalizar(2, 2, "Nenhum ficheiro .txt de exemplo na entrega");
        else q.info(exemplosTxt + " ficheiro(s) .txt de exemplo");

        q.pontos = Math.max(0, q.pontos);
        return q;
    }

    static void imprimirQualidade(Qualidade q, double total) {
        IO.println();
        System.out.println("-----------------------------------------------------");
        System.out.println("                 Qualidade do código");
        System.out.println("-----------------------------------------------------\n");

        System.out.printf("%d ficheiro(s), %d linhas de código%n", q.ficheiros, q.linhasCodigo);

        for (String l : q.linhas) IO.println(l);

    }

    public static void main(String[] args) {

            System.out.println("-------------------------------------");
            System.out.println("       Batalha Naval - Auto teste 2");
            System.out.println("-------------------------------------");

            Game game = null, game1 = null;
            GameController controller = null;


            // ---------------------------------
            // 1. Testar construtores de Game
            // ---------------------------------

            try {
                game = new Game();                                                      // alínea 1.a)

                check(game != null && game.getPlayerMatrix()!= null, "Construtor Game()");

            } catch (Exception e) {
                check(false, "Construtor Game(): " + e);
            }

            try {
                Thread t = new Thread(() -> {
                    try {
                        construirComMatriz(DEFAULT_PLAYER_MATRIX, DEFAULT_OPPONENT_MATRIX);
                    } catch (Throwable e) {
                        IO.println("Erro");
                    }
                });

                game1 = construirComMatriz(DEFAULT_PLAYER_MATRIX, DEFAULT_OPPONENT_MATRIX);

                check(game1 != null && game1.getPlayerMatrix()!= null && sameMatrix(game1.getPlayerMatrix(),DEFAULT_PLAYER_MATRIX), "Construtor Game(char[][] player, char[][] opponent)");

            } catch (NoSuchMethodError e) {
                check(false, "Construtor Game(char[][] player, char[][] opponent): " + e);

            } catch (Throwable e) {
                check(false, "Construtor Game(char[][] player, char[][] opponent): " + e);

            }

            try {
                Thread t = new Thread(() -> {
                    try {
                        construirComFicheiro("main_test_game.txt");
                    } catch (Throwable e) {
                        IO.println("Erro");
                    }
                });

                game1 = construirComFicheiro("main_test_game.txt");

                check(game1 != null || game1.getPlayerMatrix()!= null && sameMatrix(game1.getPlayerMatrix(),DEFAULT_PLAYER_MATRIX), "Construtor Game(fileName)");

            } catch (NoSuchMethodError e) {
                check(false, "Construtor Game(fileName): " + e);

            } catch (Throwable e) {
                check(false, "Construtor Game(fileName): " + e);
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

                check(state != null && !state.isEmpty() && state.replace(" ", "").contains("ABCDEFGHIJ"),
                        "faltam letras das colunas - ABCDEFGHIJ");

            } catch (Exception e) {
                check(false, "toString(): " + e);
            }

            // ---------------------------------
            // 5. Testar estado do jogo
            // ---------------------------------

            try {
                GameRM<Game> gameInterface2 = null;

                try {
                    Thread t = new Thread(() -> {
                        try {
                            construirComMatriz(DEFAULT_PLAYER_MATRIX, DEFAULT_OPPONENT_MATRIX);
                        } catch (Throwable e) {
                            IO.println("Erro");
                        }
                    });

                    gameInterface2 = construirComMatriz(DEFAULT_PLAYER_MATRIX, DEFAULT_OPPONENT_MATRIX);

                } catch (NoSuchMethodError e) {
                    check(false, "Construtor Game(char[][] player, char[][] opponent): " + e);

                } catch (Throwable e) {
                    check(false, "Construtor Game(char[][] player, char[][] opponent): " + e);
                }

                boolean over = gameInterface2.isOver();
                boolean playerWon = gameInterface2.playerWon();
                boolean opponentWon = gameInterface2.opponentWon();


                check((!playerWon || !opponentWon) && gameInterface.getPlayerMatrix()!=null,
                        "Verificação do vencedor");

                check((over == (playerWon || opponentWon)) && gameInterface.getPlayerMatrix()!=null,
                        "Consistência do estado do jogo");

            } catch (Exception e) {
                check(false, "Métodos de estado: " + e);

            } catch (NoSuchMethodError e) {
                check(false, "Construtor Game(char[][] player, char[][] opponent): " + e);

            } catch (Throwable e) {
                check(false, "Construtor Game(char[][] player, char[][] opponent): " + e);
            }

            // ---------------------------------
            // 6. Testar jogada manual
            // ---------------------------------

            try {
                char[][] opponent = copy(gameInterface.getOpponentMatrix());

                int[] position = findAvailablePosition(opponent);

                if (position != null) {

                    getConsoleOutput(() ->gameInterface.manualPlayAt(position[0], position[1]));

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
            // 7. Testar jogada aleatória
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

                // Testar interpretação de comandos

                try {

                    char[][] before =
                            copy(gameInterface.getOpponentMatrix());

                    getConsoleOutput(() ->controllerInterface.commandHandler("random"));

                    char[][] after =
                            gameInterface.getOpponentMatrix();

                    check(!sameMatrix(before, after) && gameInterface.getOpponentMatrix() != null,
                            "commandHandler(random)");

                } catch (Exception e) {
                    check(false, "commandHandler(random): " + e);

                } catch (Throwable e) {
                    throw new RuntimeException(e);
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
                getConsoleOutput(() ->gameInterface.save(filename));
                getConsoleOutput(() ->gameInterface.randomPlay());

                char[][] playerBefore1 = copy(gameInterface.getPlayerMatrix());
                char[][] opponentBefore1 = copy(gameInterface.getOpponentMatrix());

                getConsoleOutput(() ->gameInterface.loadFrom(filename));

                check(playerBefore!=null &&
                                !sameMatrix(playerBefore, playerBefore1)
                                && !sameMatrix(opponentBefore, opponentBefore1)
                                && sameMatrix(playerBefore, gameInterface.getPlayerMatrix())
                                && sameMatrix(opponentBefore, gameInterface.getOpponentMatrix())
                                , "save() - guarda os tabuleiros");

                getConsoleOutput(() ->gameInterface.loadFrom(filename));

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

                    Window window = new Window("Batalha Naval - Jogo novo", 850, 50);
                    window.show(image);

                    check(newGameInterface.getPlayerMatrix() != null && !sameMatrix(newGameInterface.getPlayerMatrix(), game.getPlayerMatrix()),
                            "Jogo novo difere do anterior");

                    check(image != null && !equals(image, image2),
                            "Imagem do novo jogo difere do anterior");

                }

            } catch (Exception e) {
                check(false, "createNewGame(): " + e);
            }

            // ------------------------------------------------------------------
            // 11. Teste
            // ------------------------------------------------------------------

            List<String> achados = new ArrayList<>();
            for (Class<?> c : new Class<?>[]{Game.class, GameController.class})
                 for (Method m : c.getDeclaredMethods())
                        if (m.getName().equalsIgnoreCase(NOME)) {
                            IO.println("método "+NOME+" declarado: " + m);
                        }

            String proprio = Tester2.class.getSimpleName() + ".java";

            try (java.util.stream.Stream<Path> ficheiros = Files.walk(Paths.get("."), 8)) {
                    ficheiros.filter(f -> f.toString().endsWith(".java"))
                            .filter(f -> !f.getFileName().toString().equals(proprio))
                            .filter(f -> !f.getFileName().toString().equals("TestFull.java"))
                            .forEach(f -> {
                                try {

                                    List<String> linhas = Files.readAllLines(f, StandardCharsets.UTF_8);
                                    for (int i = 0; i < linhas.size(); i++)
                                        if (linhas.get(i).toLowerCase().contains(NOME.toLowerCase()))
                                            achados.add(f.normalize() + ":" + (i + 1) + "  " + linhas.get(i).trim());

                                } catch (IOException | UncheckedIOException e) {
                                    // ficheiro ilegível ou com outra codificação: ignorar
                                }
                            });
            } catch (IOException | UncheckedIOException e) {
                 achados.add("(não foi possível percorrer as pastas: " + e.getMessage() + ")");
            }

            if (!achados.isEmpty())
                //check(false, "" + achados.getFirst().substring(0, achados.getFirst().indexOf(".java") +5));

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

            Qualidade q = analisarQualidade();

            double total = 0;
                for (int c = 0; c < 4; c++) {
                    double pct = maximo[c] == 0 ? 0 : obtido[c] / maximo[c];
                    total += pct * PESOS[c];
                }

            if (passed >= 18 || !q.classesProibidas.isEmpty()) {
                imprimirQualidade(q, total);
                System.out.printf("\n Qualidade do código : %.0f / 100\n\n", q.pontos);
            }

            if (!q.classesProibidas.isEmpty())
                IO.println("\n--------------------------------------------------------------------\n ATENÇÃO: usa classes não permitidas pelo enunciado (ver acima)\n--------------------------------------------------------------------\n");


            System.out.println("----------------------------");
            System.out.println("            Jogo");
            System.out.println("----------------------------");

            IO.println( game.toString()!=null ? game.toString() : "\n toString não implementado\n");

            IO.println("Fim\n");

    }
}
    
