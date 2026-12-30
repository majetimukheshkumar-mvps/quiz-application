import java.util.*;

public class QuizApplication {
    record Question(int id, String text, List<String> options, int answer) {}
    record Result(String name, int score) {}

    static class Quiz {
        private final Map<Integer, Question> bank = new LinkedHashMap<>();
        private final Set<String> attempted = new HashSet<>();
        private final List<Result> results = new ArrayList<>();

        boolean add(int id, String text, int answer, String... options) {
            return bank.putIfAbsent(id, new Question(id, text, List.of(options), answer)) == null;
        }

        void attempt(Scanner in) {
            String name = ask(in, "Name: ");
            if (name.isEmpty()) { System.out.println("Rejected: name is empty"); return; }
            if (attempted.contains(name.toLowerCase())) {
                System.out.println("Rejected: quiz already attempted");
                return;
            }
            List<Question> paper = new ArrayList<>(bank.values());
            Collections.shuffle(paper, new Random(7)); // fixed seed: repeatable test runs
            int score = 0;
            for (Question q : paper) {
                System.out.println("\n" + q.text());
                for (int i = 0; i < q.options().size(); i++)
                    System.out.println("  " + (i + 1) + ". " + q.options().get(i));
                if (readOption(in, q.options().size()) == q.answer()) {
                    score++;
                    System.out.println("Correct");
                } else {
                    System.out.println("Wrong. Answer: " + q.options().get(q.answer() - 1));
                }
            }
            attempted.add(name.toLowerCase());
            results.add(new Result(name, score));
            System.out.println("\n" + name + " scored " + score + "/" + paper.size());
        }

        private int readOption(Scanner in, int max) {
            while (true) {
                if (!in.hasNextLine()) throw new IllegalStateException("Input ended");
                String s = ask(in, "Your answer: ");
                try {
                    int n = Integer.parseInt(s);
                    if (n >= 1 && n <= max) return n;
                } catch (NumberFormatException ignored) { }
                System.out.println("Enter a number from 1 to " + max);
            }
        }

        void leaderboard() {
            if (results.isEmpty()) { System.out.println("No attempts yet"); return; }
            results.stream()
                    .sorted(Comparator.comparingInt(Result::score).reversed()
                            .thenComparing(Result::name))
                    .forEach(r -> System.out.println("  " + r.name() + " : " + r.score()));
        }
    }

    static String ask(Scanner in, String prompt) {
        System.out.print(prompt);
        String s = in.hasNextLine() ? in.nextLine().trim() : "";
        System.out.println(s); // echo so piped test runs are readable
        return s;
    }

    public static void main(String[] args) {
        Quiz quiz = new Quiz();
        quiz.add(1, "Which collection does not allow duplicates?", 2, "ArrayList", "HashSet", "LinkedList");
        quiz.add(2, "Which interface stores key-value pairs?", 3, "List", "Set", "Map");
        quiz.add(3, "Which collection keeps insertion order?", 1, "ArrayList", "HashSet", "PriorityQueue");
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.println("\n1.Take quiz  2.Leaderboard  3.Exit");
            if (!in.hasNextLine()) return;
            switch (ask(in, "Choice: ")) {
                case "1" -> quiz.attempt(in);
                case "2" -> quiz.leaderboard();
                case "3" -> { return; }
                default -> System.out.println("Invalid choice");
            }
        }
    }
}
