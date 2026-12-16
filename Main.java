import java.util.Locale;
import java.util.Random;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        new Game().start();
    }
}

enum Cell {
    EMPTY("  "), BIG_MONSTER("Мб"), SMALL_MONSTER("Мм"), CASTLE("З "), PLAYER("Гг");

    private final String symbol;

    Cell(String symbol) {
        this.symbol = symbol;
    }

    String symbol() {
        return symbol;
    }
}

class Position {
    final int row;
    final int col;

    Position(int row, int col) {
        this.row = row;
        this.col = col;
    }
}

class Board {
    private static final int SIZE = 5;
    private final Cell[][] cells = new Cell[SIZE][SIZE];
    private final Random random;
    private Position player;
    private Position castle;

    Board(Random random) {
        this.random = random;
        generate();
    }

    private void generate() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                int roll = random.nextInt(3) + 1;
                if (roll == 3) {
                    cells[row][col] = Cell.BIG_MONSTER;
                } else if (random.nextInt(2) + 1 == 2) {
                    cells[row][col] = Cell.SMALL_MONSTER;
                } else {
                    cells[row][col] = Cell.EMPTY;
                }
            }
        }

        castle = new Position(0, random.nextInt(SIZE));
        cells[castle.row][castle.col] = Cell.CASTLE;

        player = new Position(SIZE - 1, random.nextInt(SIZE));
        cells[player.row][player.col] = Cell.PLAYER;
    }

    void print() {
        String border = "+ -- + -- + -- + -- + -- +";
        System.out.println(border);
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                System.out.print("| " + cells[row][col].symbol() + " ");
            }
            System.out.println("|\n" + border);
        }
    }

    Position getPlayerPosition() {
        return player;
    }

    Cell getCell(int row, int col) {
        return cells[row][col];
    }

    boolean isInside(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    void movePlayer(int row, int col) {
        cells[player.row][player.col] = Cell.EMPTY;
        cells[row][col] = Cell.PLAYER;
        player = new Position(row, col);
    }
}

class Question {
    final String text;
    final String answer;

    Question(String text, String answer) {
        this.text = text;
        this.answer = answer;
    }
}

class QuestionBank {
    private static final String PASSED = "Ты прошел испытание. Можешь идти дальше.";
    private static final String FAILED = "Ответ неверный. Монстр разозлился и ударил тебя.";

    static Question create(int level, boolean bigMonster, Random random) {
        int type = random.nextInt(5);
        if (type == 0) {
            int limit = level == 1 ? 100 : level == 2 ? 1000 : 10000;
            int a = random.nextInt(limit);
            int b = random.nextInt(limit);
            String operator = bigMonster ? "*" : "+";
            long result = bigMonster ? (long) a * b : (long) a + b;
            return new Question("Реши пример: " + a + " " + operator + " " + b, Long.toString(result));
        }

        String[][] big = {
            {"(A AND B) истинно. B истинно. Что ещё обязательно истинно?", "a",
             "Без рук, без ног, а рисовать умеет. Что это?", "карандаш",
             "Продолжи ряд: 1s 2s 2p 3s ... (цифра и маленькая буква)", "3p",
             "Найди лишнее: Карандаш, Треугольник, Циркуль, Ручка, Ластик, Квадрат", "квадрат"},
            {"C AND D истинно. Какие два утверждения обязательно истинны? (через запятую)", "c,d",
             "Что путешествует по всему миру, оставаясь в углу?", "марка",
             "Продолжи ряд: 1, 12, 133, ...", "1464",
             "Найди лишнее: Яблоко, помидор, гранат, лимон, свекла", "свекла"},
            {"G AND N истинно. N ложно. Какое утверждение истинно?", "g",
             "Кто ходит на рассвете на четырёх ногах, днём на двух, а на закате на трёх?", "человек",
             "Продолжи ряд: Machine Code -> Asm -> C -> Java -> ...", "python",
             "Найди лишнее: Водород, Гелий, Углерод, Азот, Железо", "железо"}
        };
        String[][] small = {
            {"A AND B AND C истинно. Какие утверждения, кроме B, истинны? (через запятую)", "a,c",
             "Мы сели в Х, сейчас стоим и ждём. Что это за обобщённая категория?", "транспорт",
             "Продолжи ряд: 1 2 1 3 1 2 1 4 1 2 ...", "1",
             "Найди лишнее: Жёлтый, Бордовый, Бирюзовый, Фиолетовый, Красный, Чёрный", "черный"},
            {"D ложно, но верно утверждение D OR C. Что истинно?", "c",
             "Что бывает два раза в слове «мгновение», три раза в «тысячелетие», но ни разу в «минуте»?", "е",
             "Продолжи ряд: 1, 2, 6, 24, ...", "120",
             "Найди лишнее: Вода, Земля, Огонь, Ветер, Энергия", "энергия"},
            {"NOT(D) истинно. Что можно точно сказать о D?", "d",
             "У него нет тела и разума, он не дышит, но говорит и решает задачи. Кто это?", "нейросеть",
             "Продолжи ряд: 1 3 7 11 13 17 31 33 37 71 73 77 ...", "111",
             "Найди лишнее: Песок, Оникс, Железо, Кремний, Гранит", "железо"}
        };

        String[] data = (bigMonster ? big : small)[level - 1];
        int index = 1 + (type - 1) * 2;
        String title;
        switch (type) {
            case 1:
                title = "Логика";
                break;
            case 2:
                title = "Загадка";
                break;
            case 3:
                title = "Продолжи ряд";
                break;
            default:
                title = "Найди лишнее";
        }
        return new Question("Задание " + (bigMonster ? "большого" : "малого")
                + " монстра — " + title + ":\n" + data[index - 1], data[index]);
    }

    static String passedMessage() {
        return PASSED;
    }

    static String failedMessage() {
        return FAILED;
    }
}

class Game {
    private final Scanner scanner = new Scanner(System.in);
    private final Random random = new Random();
    private int lives = 3;

    void start() {
        int level = readLevel();
        Board board = new Board(random);
        boolean won = false;

        while (lives > 0 && !won) {
            board.print();
            System.out.println("Жизни: " + lives);
            System.out.println("Ход: W — вверх, A — влево, S — вниз, D — вправо.");
            System.out.println("Чтобы выйти, введите Q.");

            String command = scanner.nextLine().trim().toLowerCase(Locale.ROOT);
            if (command.equals("q")) {
                System.out.println("Игра завершена.");
                return;
            }

            Position current = board.getPlayerPosition();
            int targetRow = current.row;
            int targetCol = current.col;
            switch (command) {
                case "w":
                    targetRow--;
                    break;
                case "a":
                    targetCol--;
                    break;
                case "s":
                    targetRow++;
                    break;
                case "d":
                    targetCol++;
                    break;
                default:
                    System.out.println("Неправильный ход. Используйте W, A, S или D.");
                    continue;
            }

            if (!board.isInside(targetRow, targetCol)) {
                System.out.println("За пределы карты ходить нельзя.");
                continue;
            }

            Cell target = board.getCell(targetRow, targetCol);
            if (target == Cell.CASTLE) {
                won = true;
            } else if (target == Cell.EMPTY) {
                board.movePlayer(targetRow, targetCol);
            } else {
                boolean bigMonster = target == Cell.BIG_MONSTER;
                Question question = QuestionBank.create(level, bigMonster, random);
                System.out.println(question.text);
                String answer = scanner.nextLine().trim().toLowerCase(Locale.ROOT);
                if (answer.equals(question.answer)) {
                    System.out.println(QuestionBank.passedMessage());
                    board.movePlayer(targetRow, targetCol);
                } else {
                    System.out.println(QuestionBank.failedMessage());
                    lives--;
                }
            }
        }

        if (won) {
            System.out.println(":D Вы прошли игру! Поздравляю! Попробуйте пройти на более высокой сложности!");
        } else {
            System.out.println(":( Вы проиграли. Попробуйте ещё раз или смените сложность.");
        }
    }

    private int readLevel() {
        while (true) {
            System.out.println("Выберите сложность игры от 1 до 3:");
            String input = scanner.nextLine().trim();
            try {
                int level = Integer.parseInt(input);
                if (level >= 1 && level <= 3) {
                    return level;
                }
            } catch (NumberFormatException ignored) {
                // Повторно запросить ввод, если это не целое число.
            }
            System.out.println("Неправильно выбрана сложность. Введите число от 1 до 3.");
        }
    }
}
