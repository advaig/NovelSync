
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

public class ReadingStatsTest {
    public static void main(String[] args) {
        List<Novel> novels = List.of(
                new Novel("Novel A", 50, 100),
                new Novel("Novel B", 100, 100),
                new Novel("Novel C", 0, 200)
        );

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;

        try {
            System.setOut(new PrintStream(output));
            ReadingStats.showStats(novels);
        } finally {
            System.setOut(original);
        }

        String result = output.toString();

        if (!result.contains("Total novels: 3")
                || !result.contains("Chapters read: 150")
                || !result.contains("Chapters remaining: 250")
                || !result.contains("Completed novels: 1")
                || !result.contains("Average progress: 50.0%")) {
            throw new AssertionError("Reading statistics incorrect");
        }

        System.out.println("All ReadingStats tests passed!");
    }
}
